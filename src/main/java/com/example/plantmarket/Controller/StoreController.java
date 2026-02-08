package com.example.plantmarket.Controller;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.CreateResponse;
import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.DTO.StoreDTO;
import com.example.plantmarket.Entities.Store;
import com.example.plantmarket.Entities.Tag;
import com.example.plantmarket.Service.ServiceImpl.ESserviceImpl;
import com.example.plantmarket.Service.ServiceImpl.StoreServiceImpl;
import com.example.plantmarket.Utils.RedisUtils;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import com.example.plantmarket.Utils.keywordExtractionUtils.KeyWordExtractionUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/store")
@CrossOrigin("*")
public class StoreController {
    @Autowired
    RedisUtils redisUtils;
    @Autowired
    StoreServiceImpl storeService;
    @Autowired
    ElasticsearchClient elasticsearchClient;

    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;
    @Autowired
    ESserviceImpl eSservice;
    @PostMapping("/search/myStores")
    public R getStores(HttpServletRequest request) throws IOException {
        String token = request.getHeader("Authorization");
        String userAccount =(String) redisUtils.get(token);
//        List<Store> stores = storeService.getStoreById();
        List<StoreDTO> storesByUserId=storeService.getStoresByUserId(userAccount);
        R r = R.success("a");
        r.add("stores",storesByUserId);
//        r.add("Stores",stores);
        return r;
    }

    @PostMapping("/insertStores")
    public R insertStores(HttpServletRequest request) throws IOException {
        JSONObject params = (JSONObject) request.getAttribute("params");
        String id =String.valueOf(snowflakeIdWorker.nextId());
        String imageId = params.getString("imageId");
        String storeName = params.getString("storeName");
        String briefIntroduction = params.getString("briefIntroduction");
        String merchantAccount = redisUtils.get(request.getHeader("Authorization"));
        //String id, String imageId, String storeName, String briefIntroduction, String merchantAccount
        Store store = storeService.insertStore(id, imageId, storeName, briefIntroduction, merchantAccount);
        //提取关键词开始
        List<String> keywords = KeyWordExtractionUtils.textRank(storeName, storeName.length()/2>5?5:storeName.length()/2);
        keywords.addAll(KeyWordExtractionUtils.textRank(briefIntroduction, briefIntroduction.length() / 5));
        List<Tag> tagList = keywords.stream()
                .map(name -> new Tag(name))
                .collect(Collectors.toList());
        Tag[] tags = tagList.toArray(new Tag[tagList.size()]);
        //提取关键词结束
        StoreDTO storeDTO = new StoreDTO(store, tags);
        //es插入,暂时用同步双写,待升级为异步双写或canal
        CreateResponse createResponse = elasticsearchClient.create(c -> c
                .index("stores") // 索引名字
                .id(String.valueOf(id)) // id
                .document(storeDTO) // 实体类
        );
        //es存储
        return R.success("a");
    }
    @PostMapping("/search/store")
    public R searchStores(HttpServletRequest request) throws IOException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String inputText=params.getString("inputText");
        //搜索文档
        List<StoreDTO> storeDTOS = eSservice.searchStore(inputText, 1);
        R<String> r = R.success("查询店铺成功");
        r.add("store",storeDTOS);
        return r;
    }
}
