package com.example.plantmarket.blacklist;

import com.example.plantmarket.Utils.RedisUtils;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
@Slf4j
public class BlackListHandler {
    @Resource(name="blackListCache")
    Cache<String,CountObject> blackListCache;
    @Resource(name="counterCache")
    Cache<String,CountObject>  counterCache;
    @Autowired
    RedisUtils redisUtils;

    @Around("@annotation(BlackList)")
    public synchronized Object methodExporter(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getTarget().getClass().getName()+"."+joinPoint.getSignature().getName();
        String ip=null;
        Object[] args = joinPoint.getArgs();
        for(Object arg:args){
            if(arg instanceof HttpServletRequest){
                HttpServletRequest request=(HttpServletRequest) arg;
                ip=request.getRemoteAddr();
            }
        }
        String key=method+"-"+ip;
        //本地caffine黑名单缓存找有没有
        CountObject blocked = blackListCache.getIfPresent(key);
        //redis黑名单缓存找找有没有
        if(blocked==null){
            blocked=(CountObject) redisUtils.get(key);
        }
        //有就阻止操作
        if(blocked!=null){
            log.error("",new IllegalAccessException("block by blackList"+blocked.toString()));
            return new ResponseEntity<>("block by blackList", HttpStatus.FORBIDDEN);
        }
        //黑名单没有就计数器加一
        int second = LocalDateTime.now().get(ChronoField.SECOND_OF_DAY);
        CountObject countObject = counterCache.getIfPresent(key);
        try {
            //如果没有计数器缓存,就新建计数器缓存
            if(countObject==null){
                countObject=new CountObject(method,ip,second,1);
            }else {
                //如果拿到的方法:ip 对应的计数器缓存不在同一秒内,那么新建一个
                if (Math.abs(countObject.getSecond() - second) >= 1) {
                    countObject = new CountObject(method, ip, second, 1);
                } else {
                    Integer count = countObject.incr();
                    if (count == 5) {
                        blackListCache.put(countObject.getKey(), countObject);
                        redisUtils.set(countObject.getKey(), countObject, 60 * 60);
                        throw new IllegalAccessException("Block by blackList");
                    }
                }
            }
        }catch (Exception e){
            System.out.println(e);
        }finally {
            counterCache.put(countObject.getKey(), countObject);
        }
        return joinPoint.proceed();
    }
}
