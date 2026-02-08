package com.example.plantmarket.Controller;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.LikeRecord;
import com.example.plantmarket.Service.ServiceImpl.ESserviceImpl;
import com.example.plantmarket.Utils.RedisUtils;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import jakarta.servlet.http.HttpServletRequest;
import org.elasticsearch.index.mapper.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/like")
@CrossOrigin("*")
public class LikeController {
    @Autowired
    RedisTemplate redisTemplate;
    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;

    @Autowired
    ESserviceImpl eSservice;

    @PostMapping
    public R like(HttpServletRequest request) throws IOException {
        try {
            JSONObject params = (JSONObject) request.getAttribute("params");
            String articleId = params.getString("articleId");
            String merchandiseId = params.getString("merchandiseId");
            String userAccount = (String) redisTemplate.opsForValue().get(request.getHeader("Authorization"));
            int c = params.getString("type").equals("like") ? 1 : -1;
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", String.valueOf(snowflakeIdWorker.nextId()));
            jsonObject.put("BusinessId", articleId);
            jsonObject.put("UserAccount", userAccount);
            jsonObject.put("TimeStamp",System.currentTimeMillis());
            //查询用户是否点赞,如果redis没有点赞列表,那么缓存Zset放userAccount:{ID1,ID2..50个}
            Boolean isRecordExists = redisTemplate.hasKey("LIKE_RECORD:" + userAccount);
            Boolean isLike=false;
            if(isRecordExists){
                Double score = redisTemplate.opsForZSet().score("LIKE_RECORD:" + userAccount, articleId);
                if(score!=null){
                    isLike=true;
                }
            }else{
                //es查询放到redis里,zset的score是create_timestamp,只拿最多500个
                Set<LikeRecord> likeRecordByUserAccount = eSservice.getLikeRecordByUserAccount(userAccount);
                for (LikeRecord likeRecord : likeRecordByUserAccount) {
                    // 赋予每个成员相同的分数，这里以 0.0 为例
                    Double score = 0.0;

                    // 执行 ZADD 操作
                    redisTemplate.opsForZSet().add("LIKE_RECORD:" + userAccount, likeRecord, score);
                }
                redisTemplate.expire("LIKE_RECORD:" + userAccount, Duration.ofSeconds(1800));
            }
            if (articleId != null) {
                Long articleLikeCountHash = redisTemplate.opsForHash().increment("articleLikeCountHash", articleId, c);
                System.out.println("Hash返回结果是" + articleLikeCountHash);
                jsonObject.put("BusinessType", "1");
                redisTemplate.opsForSet().add("articleLikeRecordList",jsonObject.toJSONString());
            } else {
                redisTemplate.opsForHash().increment("merchandiseLikeCountHash", merchandiseId, c);
                jsonObject.put("BusinessType", "2");
                redisTemplate.opsForSet().add("merchandiseLikeRecordList",jsonObject.toJSONString());
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return R.success("点赞成功");
        //1.点赞计数
        //1.1写redis hash
        //1.2 30秒批处理批量写入,写完才删除(感觉mq不行,消息不能这么大)
        //2.点赞记录暂时放缓存,30秒批处理放数据库,删缓存
    }
}
