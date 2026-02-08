package com.example.plantmarket.Service.ServiceImpl;


import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.DTO.StoreDTO;
import com.example.plantmarket.Entities.Merchantdise;
import com.example.plantmarket.Entities.Tag;
import com.example.plantmarket.Mapper.MerchantdiseMapper;
import com.example.plantmarket.Service.MerchantdiseService;
import com.example.plantmarket.Utils.LuaUtils;
import com.example.plantmarket.Utils.RedisUtils;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

@Service
public class MerchantdiseServiceImpl extends ServiceImpl<MerchantdiseMapper, Merchantdise> implements MerchantdiseService {
    @Autowired
    ESserviceImpl eSservice;
    @Autowired
    RedisTemplate redisTemplate;
    @Autowired
    LuaUtils luaUtils;
    @Autowired
    RedisUtils redisUtils;
    public static final String PRODUCT_COUNTER_PREFIX="PRODUCT_COUNTER_PREFIX";
    @Override
    public Merchantdise insertMerchantdise(String id, String imageId,String merchandiseName,String briefIntroduction,String storeId,String quantity,String price) {
        Merchantdise merchantdise=new Merchantdise();
        merchantdise.setId(id);
        merchantdise.setImageId(imageId);
        merchantdise.setStoreId(storeId);
        merchantdise.setBriefIntroduction(briefIntroduction);
        merchantdise.setMerchandiseName(merchandiseName);
        merchantdise.setQuantity(quantity);
        merchantdise.setPrice(price);
        this.baseMapper.insertOrUpdate(merchantdise);
        return merchantdise;
    }
    @Override
    public StoreDTO getMerchantdiseById(String storeKey, String userAccount, String storeId) throws IOException {
        //先去redis里查store
        StoreDTO store =(StoreDTO) redisTemplate.opsForValue().get(storeKey);
        //查到直接返回
        if(store==null){
            //查不到查es,然后加锁锁用户id,更新缓存
            store = eSservice.getStoreById(storeId);
            redisTemplate.opsForValue().set(storeKey,store);
//            while(redisUtils.tryAcquire("prefix")){
//
//            }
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
    @Transactional
    public Boolean decrQuantity(String merchandiseId, Long quantity) throws Exception {
        UpdateWrapper updateWrapper=new UpdateWrapper<>();
        updateWrapper.setSql("quantity = quantity - {0}", quantity);
        updateWrapper.gt("quantity",quantity);
        updateWrapper.eq("id",merchandiseId);
        int update = this.baseMapper.update(updateWrapper);
        if(update<0){
            //更新完超卖抛异常就回滚
            throw new Exception("库存不足");
        }
        return true;
    }
    @Override
    public void updateBatch(Map<String, Integer> pageViewMap) throws SQLException {
        // 获取数据库连接
        Connection conn = null;
        try {
            conn = DriverManager.getConnection("jdbc:mysql://192.168.93.128:3307/plantMarket", "root", "123456");
            conn.setAutoCommit(false); // 关闭自动提交

            // 准备批量更新的SQL语句
            String sql = "UPDATE merchantdise SET page_view = page_view + ? WHERE id = ?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Map.Entry<String, Integer> entry : pageViewMap.entrySet()) {
                    // 设置SQL语句的参数
                    ps.setInt(1, entry.getValue());
                    ps.setString(2, entry.getKey());

                    ps.addBatch(); // 添加到批处理

                    // 每添加一定数量的更新操作后执行批处理
                }
                ps.executeBatch();
                // 最后提交所有更新
                conn.commit();
            }
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // 如果出现异常，回滚事务
            }
            throw e;
        } finally {
            // 关闭数据库连接
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

