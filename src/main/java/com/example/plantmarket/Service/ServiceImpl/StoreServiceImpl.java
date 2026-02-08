package com.example.plantmarket.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.DTO.StoreDTO;
import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.Store;
import com.example.plantmarket.Entities.Tag;
import com.example.plantmarket.Mapper.ArticleMapper;
import com.example.plantmarket.Mapper.StoreMapper;
import com.example.plantmarket.Service.ArticleService;
import com.example.plantmarket.Service.StoreService;
import com.example.plantmarket.Utils.LuaUtils;
import com.example.plantmarket.Utils.RedisUtils;
//import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements StoreService {
    @Autowired
    ESserviceImpl eSservice;
    @Autowired
    RedisTemplate redisTemplate;
    @Autowired
    LuaUtils luaUtils;
    @Autowired
    RedisUtils redisUtils;
//    @Autowired
//    RedissonClient redissonClient;


    public static final String PRODUCT_COUNTER_PREFIX="PRODUCT_COUNTER_PREFIX";
    public static final String USER_STORES_PREFIX="USER_STORES_PREFIX";
    public static final String STORES_LOCK_PREFIX="STORES_LOCK_PREFIX";
    @Override
    public Store insertStore(String id, String imageId, String storeName, String briefIntroduction, String merchantAccount) {
        Store store=new Store();
        store.setId(id);
        store.setImageId(imageId);
        store.setStoreTitle(storeName);
        store.setStoreBriefIntroduction(briefIntroduction);
        store.setMerchantAccount(merchantAccount);
        this.baseMapper.insertOrUpdate(store);
        return store;
    }
    @Override
    public StoreDTO getStoreById(String storeKey, String userAccount, String storeId) throws IOException {
        //先去redis里查store
        StoreDTO store =(StoreDTO) redisTemplate.opsForValue().get(storeKey);
        //查到直接返回
        if(store==null){
            //查不到查es,然后加锁锁用户id,更新缓存
            store = eSservice.getStoreById(storeId);
            redisTemplate.opsForValue().set(storeKey,store);
        };
        //更新es Tag
        //获取文章同时也要计数
        Tag[] tags=store.getTags();
        Long num = luaUtils.addProductCounter(PRODUCT_COUNTER_PREFIX + ":PRODUCT:" + userAccount, Integer.valueOf(tags.length));
        eSservice.insertUserPortrait(userAccount,tags,num);
        //这一段放到文章编辑里
//        //改完es加一个一秒分布式锁,保证最终一致
//        redisUtils.setNx(DISTRIBUTED_LOCK_PREFIX+articleId,"",1, TimeUnit.SECONDS);
        return store;
    }
    @Override
    public List<StoreDTO> getStoresByUserId(String userAccount) throws IOException {
        //redisson拿锁 写完用户再写加锁保证最终一致
        List<StoreDTO> storeDTOSByRedis = (List<StoreDTO>) redisUtils.get(USER_STORES_PREFIX + userAccount);
        List<StoreDTO> storeDTOSByEs = eSservice.getStoresByUserId(userAccount);
        return storeDTOSByEs;
    }
}
