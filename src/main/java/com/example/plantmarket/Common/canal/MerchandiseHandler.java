//package com.example.plantmarket.Common.canal;
//
//import com.example.plantmarket.Entities.Merchantdise;
//import com.example.plantmarket.Entities.User;
//import lombok.AllArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.stereotype.Component;
//import top.javatool.canal.client.annotation.CanalTable;
//import top.javatool.canal.client.handler.EntryHandler;
//
///**
// * @Description
// * @date 2023/1/30
// */
//@CanalTable("merchantdise")
//@Component
//@AllArgsConstructor
//@Slf4j
//public class MerchandiseHandler  implements EntryHandler<Merchantdise> {
//    @Autowired
//    RedisTemplate redisTemplate;
//
//    @Override
//    public void insert(Merchantdise merchandise) {
//        log.info("[新增]"+merchandise.toString());
//        redisTemplate.opsForValue().set("merchandise:"+merchandise.getMerchandiseName(),merchandise);
//        Object o = redisTemplate.opsForValue().get("user:ns0");
//        System.out.println(o);
//    }
//
//    @Override
//    public void update(Merchantdise before, Merchantdise after) {
//        log.info("[更新]"+after.toString());
//        redisTemplate.opsForValue().set("merchandise:"+after.getMerchandiseName(),after);
//        Object o = redisTemplate.opsForValue().get("merchandise:snn7");
//        System.out.println(o);
//    }
//
//    @Override
//    public void delete(Merchantdise merchantdise) {
//        log.info("[删除]"+merchantdise.getMerchandiseName());
//        redisTemplate.delete("user:"+merchantdise.getMerchandiseName());
//    }
//}
//
