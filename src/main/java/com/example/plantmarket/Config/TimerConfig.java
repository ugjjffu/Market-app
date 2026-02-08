package com.example.plantmarket.Config;

import com.example.plantmarket.Service.ServiceImpl.ArticleServiceImpl;
import com.example.plantmarket.Service.ServiceImpl.LikeRecordServiceImpl;
import com.example.plantmarket.Service.ServiceImpl.MerchantdiseServiceImpl;
import com.example.plantmarket.Utils.RedisUtils;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.Resource;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;

@Configuration
public class TimerConfig {

    @Resource(name = "merchandisePageViewCache")
    Cache<String,Integer> merchandisePageViewCache;

    @Resource(name = "articlePageViewCache")
    Cache<String,Integer> articlePageViewCache;


    @Autowired
    MerchantdiseServiceImpl merchantdiseService;

    @Autowired
    ArticleServiceImpl articleService;

    @Autowired
    RedisTemplate redisTemplate;

    @Autowired
    RedisUtils redisUtils;

    @Autowired
    LikeRecordServiceImpl likeRecordService;

    @Bean(name = "addMerchandiseViewPageToMySqlTimer")
    public ScheduledExecutorService addMerchandiseViewPageToMySqlTimer(){
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        Runnable task = new Runnable() {
            @Override
            public void run() {
                System.out.println("addMerchandiseViewPageToMySqlTimer定时任务执行");
                ConcurrentMap<@NonNull String, @NonNull Integer> map = merchandisePageViewCache.asMap();
                int size = map.size();
                int i = 0;
                Map<String, Integer> newMap = new ConcurrentHashMap<>();

                for (Map.Entry<String, Integer> entry : map.entrySet()) {
                    // 将遍历到的数据放入新map
                    newMap.put(entry.getKey(), entry.getValue());
                    i++;

                    // 如果数量达到80000，则sleep 10秒
                    if (i == 80000||i==map.size()) {
                        try {
                            merchantdiseService.updateBatch(newMap);
                            TimeUnit.SECONDS.sleep(10);
                            i=0;
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                merchandisePageViewCache.cleanUp();
            }
        };
        // 延迟0秒后开始执行，之后每隔三分钟执行一次
        scheduler.scheduleAtFixedRate(task, 0, 20, TimeUnit.SECONDS);
        return scheduler;
    }

    @Bean(name = "addArticleViewPageToMySqlTimer")
    public ScheduledExecutorService addArticleViewPageToMySqlTimer(){
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        Runnable task = new Runnable() {
            @Override
            public void run() {
                ConcurrentMap<@NonNull String, @NonNull Integer> map = articlePageViewCache.asMap();
                int size = map.size();
                int i = 0;
                Map<String, Integer> newMap = new ConcurrentHashMap<>();
                System.out.println("检测到定时器执行1");
                for (Map.Entry<String, Integer> entry : map.entrySet()) {
                    System.out.println("检测到定时器执行2");
                    // 将遍历到的数据放入新map
                    newMap.put(entry.getKey(), entry.getValue());
                    i++;
                    // 如果数量达到80000，则sleep 10秒
                    if (i == 80000||i==map.size()) {
                        try {
                            articleService.updatePageViewBatch(newMap);
                            TimeUnit.SECONDS.sleep(10);
                            i=0;
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                articlePageViewCache.cleanUp();
            }
        };
        // 延迟0秒后开始执行，之后每隔3分钟执行一次
        scheduler.scheduleAtFixedRate(task, 0, 3, TimeUnit.MINUTES);
        return scheduler;
    }
    @Bean(name = "addArticleLikeToMySqlTimer")
    public ScheduledExecutorService addArticleLikeToMySqlTimer(){
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            //可以考虑改为lua,读写分离维护两个hashmap,同步a时写b,同步b时写a,否则会丢点赞
            Map<String, Integer> map = redisTemplate.opsForHash().entries("articleLikeCountHash");
            int i = 0;
            Runnable task = new Runnable() {
                @Override
                public void run() {
                    try {
                        System.out.println("addArticleLikeToMySqlTimer执行");
                        int size = map.size();
                        int i = 0;
                        System.out.println("map的大小是" + size);
                        Map<String, Integer> newMap = new ConcurrentHashMap<>();
                        for (Map.Entry<String, Integer> entry : map.entrySet()) {
                            // 将遍历到的数据放入新map
                            newMap.put(entry.getKey(), entry.getValue());
                            i++;
                            // 如果数量达到80000，则sleep 3秒
                            if (i == 80000 || i == map.size()) {
                                try {
                                    articleService.updateLikeBatch(newMap);
                                    newMap.clear();
                                    map.clear();
                                    TimeUnit.SECONDS.sleep(3);
                                    i = 0;
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                } catch (SQLException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                        redisTemplate.delete("articleLikeRecordList");
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
            };
            // 延迟0秒后开始执行，之后每隔20秒执行一次
            scheduler.scheduleAtFixedRate(task, 0, 20, TimeUnit.SECONDS);
            return scheduler;
    }

    @Bean(name = "addLikeRecordToMySqlTimer")
    public ScheduledExecutorService addLikeRecordToMySqlTimer(){
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        int i=0;
        Runnable task = new Runnable() {
            @Override
            public void run() {
                try{
                    System.out.println("addLikeRecordToMySqlTimer定时任务执行");
//                redisUtils.tryAcquire("addLikeRecordToMySql",30);
                    Set<String> members = redisTemplate.opsForSet().members("articleLikeRecordList");
                    System.out.println("likeRecordSet有"+members.size()+"个记录");
                    List<String> list=members.stream().toList();
//                    List list = (List) redisTemplate.opsForList().leftPop("articleLikeRecordList",Math.min(Integer.valueOf(String.valueOf(size)), 80000));
//                redisUtils.unlock("addLikeRecordToMySql");
                    int i = 0;
                    while (true) {
                        // 将遍历到的数据放入新map
                        i++;
                        // 如果数量达到80000，则sleep 3秒
                        if (list == null || i == list.size()) {
                            try {
                                likeRecordService.insertlikeRecordByBatch(list);
                                TimeUnit.SECONDS.sleep(3);
                                i = 0;
                            } catch (InterruptedException e) {

                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            } finally {
                                break;
                            }
                        }
                    }
                    redisTemplate.delete("articleLikeRecordList");
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        };
        // 延迟0秒后开始执行，之后每隔15秒执行一次
        scheduler.scheduleAtFixedRate(task, 0, 15, TimeUnit.SECONDS);
        return scheduler;
    }
}
