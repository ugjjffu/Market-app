package com.example.plantmarket.Config;

import com.example.plantmarket.Redis.Rlock;
import com.example.plantmarket.blacklist.CountObject;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Configuration
public class CaffineConfig {
    @Bean(name="counterCache")
    public Cache<String, CountObject> counterCache(){
        return Caffeine.newBuilder()
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .initialCapacity(100)
                .maximumSize(10000)
                .build();
    }
    @Bean(name="blackListCache")
    public Cache<String, CountObject> blackListCache(){
        return Caffeine.newBuilder()
                .expireAfterWrite(60, TimeUnit.MINUTES)
                .initialCapacity(100)
                .maximumSize(1000)
                .build();
    }

    @Bean(name="cancelRenewRedisLockFeatureCache")
    public Cache<String, Rlock> cancelRenewRedisLockFeatureCache(){
        return Caffeine.newBuilder()
                .expireAfterWrite(1, TimeUnit.DAYS)
                .initialCapacity(100)
                .maximumSize(50000)
                .build();
    }

    @Bean(name="merchandisePageViewCache")
    public Cache<String,Integer> merchandisePageViewCache(){
        return Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .initialCapacity(100)
                .maximumSize(300000)
                .build();
    }
    @Bean(name="articlePageViewCache")
    public Cache<String,Integer> articlePageViewCache(){
        return Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .initialCapacity(100)
                .maximumSize(300000)
                .build();
    }
}
