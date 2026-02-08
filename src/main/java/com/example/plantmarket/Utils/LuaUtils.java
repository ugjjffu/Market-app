package com.example.plantmarket.Utils;

import org.apache.catalina.Globals;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.ReturnType;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class LuaUtils {
    String SCRIPT= "local key = KEYS[1] " +
            "local num= tonumber(ARGV[1]) "+
            "local value = tonumber(redis.call('GET', key)) or 0 " +
            "if value < 1000 then " +
            "value = value + num " +
            "else " +
            "value = 0 " +
            "end " +
            "redis.call('SET', key, value) " +
            "return value";
    @Autowired
    RedisTemplate redisTemplate;
    public Long addProductCounter(String key,Integer num){
        System.out.println("收到数字是"+num);
//        RedisScript<Object> script = RedisScript.of(SCRIPT);
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(SCRIPT, Long.class);
        List<String> keys=new ArrayList<>();
        keys.add(key);
        List<String> args = new ArrayList<>();
        Object o = redisTemplate.execute(
                script,
                keys,
                num
        );
        Long l=Long.valueOf(String.valueOf(o));
        return l;
    }
}
