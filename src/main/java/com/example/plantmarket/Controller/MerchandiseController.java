package com.example.plantmarket.Controller;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.CreateResponse;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.sql.SqlInjectionUtils;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.DTO.MerchantdiseDTO;
import com.example.plantmarket.DTO.StoreDTO;
import com.example.plantmarket.Entities.Merchantdise;
import com.example.plantmarket.Entities.Store;
import com.example.plantmarket.Entities.Tag;
import com.example.plantmarket.Service.ServiceImpl.ESserviceImpl;
import com.example.plantmarket.Service.ServiceImpl.MerchantdiseServiceImpl;
import com.example.plantmarket.Utils.RabbitMqUtils;
import com.example.plantmarket.Utils.RedisUtils;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import com.example.plantmarket.Utils.keywordExtractionUtils.KeyWordExtractionUtils;
import com.example.plantmarket.blacklist.BlackList;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.Resource;
import jakarta.json.Json;
import jakarta.servlet.http.HttpServletRequest;
import org.jcodings.util.Hash;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.http.HttpRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/merchandise")
@CrossOrigin(origins = "*")
public class MerchandiseController {
    @Autowired
    RedisUtils redisUtils;

    @Autowired
    ESserviceImpl eSservice;
    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;
    @Autowired
    ElasticsearchClient elasticsearchClient;
    @Autowired
    MerchantdiseServiceImpl merchantdiseService;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    RabbitMqUtils rabbitMqUtils;

    @Resource(name = "merchandisePageViewCache")
    Cache<String,Integer> cache;

    public static final String MERCHANDISE_PREFIX="GET_MERCHANDISE";
    public static final String UPDATE_ES_PREFIX="UPDATE_ES_PREFIX";
//    @Autowired
//    RedissonClient redissonClient;
    public static final String MERCHANDISE_REDIS_CACHE_PREFIX="MERCHANDISE_REDIS_CACHE_PREFIX";

    @RequestMapping("/search/myMerchandises")
    @PostMapping
    @BlackList
    public R getMerchandisesByUserId(HttpServletRequest request) throws IOException {
        JSONObject params = (JSONObject) request.getAttribute("params");
        String storeId = params.getString("storeId");

        List<MerchantdiseDTO> merchantdises = eSservice.getMerchandisesByStoreId(storeId);
        R r = R.success("a");
        r.add("merchantdises",merchantdises);
//        r.add("Stores",stores);
        return r;
    }

    @PostMapping("/insertMerchandises")
    public R insertMerchandise(HttpServletRequest request) throws IOException {
        JSONObject params = (JSONObject) request.getAttribute("params");
        String id =String.valueOf(snowflakeIdWorker.nextId());
        String imageId = params.getString("imageId");
        String merchantdiseName = params.getString("merchantdiseName");
        String briefIntroduction = params.getString("briefIntroduction");
        String quantity=params.getString("quantity");
        String  storeId= params.getString("storeId");
        String  price= params.getString("price");
        String merchantAccount = redisUtils.get(request.getHeader("Authorization"));
        Merchantdise merchantdise = merchantdiseService.insertMerchantdise(id, imageId, merchantdiseName, briefIntroduction, storeId,quantity,price);
//        eSservice.insertMerchandise(merchantdise);
        //es存储
        return R.success("a");
    }

    @PostMapping("/search/merchandise")
    public R searchMerchandises(HttpServletRequest request) throws IOException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String inputText=params.getString("inputText");
        //搜索文档
        List<MerchantdiseDTO> merchantdiseDTOS = eSservice.searchMerchandise(inputText, 1);
        R<String> r = R.success("查询文章成功");
        r.add("merchandise",merchantdiseDTOS);
        return r;

    }
    @PostMapping("/getMerchandiseById")
    public R searchMerchandise(HttpServletRequest request) throws IOException, InterruptedException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String merchandiseId=params.getString("merchandiseId");
        R r=null;
        int count=0;
//        //补:redis自旋获取锁,保证ES修改后一秒没人拿，
//        while(!redisUtils.tryAcquire(UPDATE_ES_PREFIX+merchandiseId,10)){
//            Thread.sleep(200);
//            count++;
//            if(count==3) return R.error("服务器繁忙,稍后再试");
//        }
        MerchantdiseDTO merchantdiseDTO =(MerchantdiseDTO) redisUtils.get(MERCHANDISE_REDIS_CACHE_PREFIX + merchandiseId);
        if(merchantdiseDTO==null){
            merchantdiseDTO=eSservice.getMerchandiseById(merchandiseId);
            redisUtils.set(MERCHANDISE_REDIS_CACHE_PREFIX + merchandiseId,merchantdiseDTO,30*60);
        }
        Integer c = cache.getIfPresent(merchandiseId)==null?0:cache.getIfPresent(merchandiseId);
        cache.put(merchandiseId,c+1);
        r=R.success("查询成功");
        r.add("MERCHANDISE",merchantdiseDTO);
        //锁释放
//        redisUtils.unlock(UPDATE_ES_PREFIX+merchandiseId);
        return r;
    }
    @PostMapping("/purchase")
    public R purchaseMerchandise(HttpServletRequest request) throws IOException, InterruptedException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String merchandiseId=params.getString("merchandiseId");
        String amount=params.getString("amount");
        String userAccount = redisUtils.get(request.getHeader("Authorization"));
//        boolean check = SqlInjectionUtils.check(merchandiseId);
//        check=check | SqlInjectionUtils.check(userAccount);
//        if(check==true) return R.error("sql injection detected");
        //消息放rabbitmq里,为了异步和持久化和限流削峰
        Map<String,Object> map=new HashMap<>();
        map.put("merchandiseId",merchandiseId);
        map.put("userAccount",userAccount);
        map.put("amount",amount);
        String orderId=String.valueOf(snowflakeIdWorker.nextId());
        map.put("orderId",orderId);
        //给库存系统mq扣减
        rabbitMqUtils.send("stock","stock-queue-1",map);
        //库存mq通知订单创建
        //前端主动查是否订单创建
//        rabbitMqUtils.send("order","merchandise.order",map);
        R<String> r = R.success("购买成功");
        r.add("orderId",orderId);
        return r;
    }
}
