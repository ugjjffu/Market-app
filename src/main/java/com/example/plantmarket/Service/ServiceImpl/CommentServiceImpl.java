package com.example.plantmarket.Service.ServiceImpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.Comment;
import com.example.plantmarket.Entities.CommentContentJsonInCache;
import com.example.plantmarket.Entities.FirstLevelReview;
import com.example.plantmarket.Mapper.ArticleMapper;
import com.example.plantmarket.Mapper.CommentMapper;
import com.example.plantmarket.Service.ArticleService;
import com.example.plantmarket.Service.CommentService;
import com.example.plantmarket.Utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.lang.reflect.Array;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.example.plantmarket.Controller.ArticleController.*;

@Service
public class CommentServiceImpl  extends ServiceImpl<CommentMapper, Comment> implements CommentService {
    @Autowired
    RedisTemplate redisTemplate;


    @Autowired
    RedisUtils redisUtils;
    public void send(String id,String content,String type,String rootId,String parentId,String imgIds,String avatorSrc,String alia){
        Comment comment=new Comment();
        comment.setId(id);
        comment.setCommentType(type);
        comment.setContentText(content);
        comment.setContentCencered(content);
        comment.setRootId(rootId);
        comment.setParentId(parentId);
        comment.setImgIds(imgIds);
        comment.setUserAvatorSrc(avatorSrc);
        comment.setUserName(alia);
        this.baseMapper.insertOrUpdate(comment);
    }

    public List<Comment> getCommentsByRootId(String commentType, String rootId){
        //批量查一级20条; 根据
        QueryWrapper<Comment> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("comment_type",Integer.parseInt(commentType));
        queryWrapper.eq("root_id",Long.parseLong(rootId));
        List<Comment> comments = this.baseMapper.selectList(queryWrapper);
        return comments;
    }

    public List<Comment> getCommentsByParentid(String commentType, String parentId){
        QueryWrapper<Comment> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("comment_type",commentType);
        queryWrapper.eq("parent_id",parentId);
        List<Comment> comments = this.baseMapper.selectList(queryWrapper);
        return comments;
    }

    public List<Comment> getCommentsByIds(String contentType,List<String> contentExpired){
        if(contentExpired.size()==0) return new ArrayList<Comment>();
        return this.baseMapper.selectBatchIds(contentExpired);
    }

    public HashMap<String,FirstLevelReview> getSecondLevelCommentByfirstLevelCommentIds(Set<String> firstLevelCommentIds,HashMap<String,FirstLevelReview> firstLevelResultMap,Integer selectNumber){
        //对于每个一级,要查询10个二级
        for(String id:firstLevelCommentIds){
            //批量查二级,如果二级zset不存在,那么写二级zset
            //如果二级zset没过期
            Set<String> secondLevelCommentIds=new HashSet<>();
            if(!redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX+id,3, TimeUnit.HOURS)){
                List<Comment> secondLevelComment = getCommentsByParentid("2", id);
                if(secondLevelComment.size()==0) continue;
                Set<ZSetOperations.TypedTuple> set=new HashSet<>();
                for(Comment comment:secondLevelComment){
                    set.add(new DefaultTypedTuple<>(comment.getId(), Double.valueOf(comment.getLikeCount())));
                }
                //加锁重建
                if(redisUtils.acquire(SECOND_LEVEL_COMMENT_ZSET_LOCK_PREFIX+id,20)) {
                    redisTemplate.opsForZSet().add(SECOND_LEVEL_COMMENT_PREFIX + id, set);
                    redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX + id, 3, TimeUnit.HOURS);
                    redisUtils.unlock(SECOND_LEVEL_COMMENT_ZSET_LOCK_PREFIX + id);
                }else{
                    //记录日志
                }
            }
            secondLevelCommentIds = redisTemplate.opsForZSet().range(SECOND_LEVEL_COMMENT_PREFIX + id, 0,selectNumber);
            List<String>secondLevelCommentIdsList = new ArrayList<String>();
            Set<String> secondLevelCommentRedisKeys=new HashSet<>();
            for(String s:secondLevelCommentIds){
                secondLevelCommentIdsList.add(s);
                secondLevelCommentRedisKeys.add(COMMENT_CONTENT_JSON_PREFIX+s);
            }
            //批量查二级content,重复上述操作
            List<String> secondLevelCommentJsonList = redisTemplate.opsForValue().multiGet(secondLevelCommentRedisKeys);
            List<String> secondLevelExpiredList=new ArrayList<>();
            for(int i=0;i<secondLevelCommentJsonList.size();i++){
                if(secondLevelCommentJsonList.get(i)==null){
                    //如果content不存在,那么id加入到map里
                    String secondLevelCommentId=secondLevelCommentIdsList.get(i);
                    secondLevelExpiredList.add(secondLevelCommentId);
                }else{
                    FirstLevelReview firstLevelReview = firstLevelResultMap.get(JSONObject.parseObject(secondLevelCommentJsonList.get(i)).getString("parentId"));
                    List<String> subCommentList = firstLevelReview.getSubCommentList()==null?new ArrayList<>():firstLevelReview.getSubCommentList();
                    subCommentList.add(secondLevelCommentJsonList.get(i));
                    firstLevelReview.setSubCommentList(subCommentList);
                }
            }
            //批量查询expired的二级content
            List<Comment> secondLevelCommentsByIds = getCommentsByIds("2", secondLevelExpiredList);
            Map<String,String> secondLevelExpiredMap=new HashMap<>();
            for(Comment comment:secondLevelCommentsByIds){
                //处理二级comment,得到expired的二级content
                CommentContentJsonInCache commentContentJsonInCache=new CommentContentJsonInCache();
                commentContentJsonInCache.setContent(comment.getContentCencered());
                commentContentJsonInCache.setUserAvatorSrc(comment.getUserAvatorSrc());
                commentContentJsonInCache.setUserName(comment.getUserName());
                commentContentJsonInCache.setCreatedTime(comment.getCreatedTime());
                commentContentJsonInCache.setLikeCount(comment.getLikeCount());
                commentContentJsonInCache.setParentId(comment.getParentId());
                commentContentJsonInCache.setId(comment.getId());
                FirstLevelReview firstLevelReview = firstLevelResultMap.get(comment.getParentId());
                String secondLevelCommentJson = JSON.toJSONString(commentContentJsonInCache);
                List<String> subCommentList = firstLevelReview.getSubCommentList()!=null?firstLevelReview.getSubCommentList():new ArrayList<String>();
                subCommentList.add(secondLevelCommentJson);
                firstLevelReview.setSubCommentList(subCommentList);
                secondLevelExpiredMap.put(COMMENT_CONTENT_JSON_PREFIX+comment.getId(), JSONObject.toJSONString(commentContentJsonInCache));
            }
            //批量缓存二级content
            redisUtils.multiSetWithExpiry(secondLevelExpiredMap,3,TimeUnit.HOURS);
        }
        return firstLevelResultMap;
    }

//    public HashMap<String,FirstLevelReview> getSecondLevelCommentByfirstLevelCommentId(Set<String> firstLevelCommentIds,HashMap<String,FirstLevelReview> firstLevelResultMap){
//        //对于每个一级,要查询10个二级
//        for(String id:firstLevelCommentIds){
//            //批量查二级,如果二级zset不存在,那么写二级zset
//            //如果二级zset没过期
//            Set<String> secondLevelCommentIds=new HashSet<>();
//            if(!redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX+id,3, TimeUnit.HOURS)){
//                List<Comment> secondLevelComment = getCommentsByParentid("2", id);
//                if(secondLevelComment.size()==0) continue;
//                Set<ZSetOperations.TypedTuple> set=new HashSet<>();
//                for(Comment comment:secondLevelComment){
//                    set.add(new DefaultTypedTuple<>(comment.getId(), Double.valueOf(comment.getLikeCount())));
//                }
//                //加锁重建
//                if(redisUtils.acquire(SECOND_LEVEL_COMMENT_ZSET_LOCK_PREFIX+id,20)) {
//                    redisTemplate.opsForZSet().add(SECOND_LEVEL_COMMENT_PREFIX + id, set);
//                    redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX + id, 3, TimeUnit.HOURS);
//                    redisUtils.unlock(SECOND_LEVEL_COMMENT_ZSET_LOCK_PREFIX + id);
//                }else{
//                    //记录日志
//                }
//            }
//            secondLevelCommentIds = redisTemplate.opsForZSet().range(SECOND_LEVEL_COMMENT_PREFIX + id, 0, 10);
//            List<String>secondLevelCommentIdsList = new ArrayList<String>();
//            Set<String> secondLevelCommentRedisKeys=new HashSet<>();
//            for(String s:secondLevelCommentIds){
//                secondLevelCommentIdsList.add(s);
//                secondLevelCommentRedisKeys.add(COMMENT_CONTENT_JSON_PREFIX+s);
//            }
//            //批量查二级content,重复上述操作
//            List<String> secondLevelCommentJsonList = redisTemplate.opsForValue().multiGet(secondLevelCommentRedisKeys);
//            List<String> secondLevelExpiredList=new ArrayList<>();
//            for(int i=0;i<secondLevelCommentJsonList.size();i++){
//                if(secondLevelCommentJsonList.get(i)==null){
//                    //如果content不存在,那么id加入到map里
//                    String secondLevelCommentId=secondLevelCommentIdsList.get(i);
//                    secondLevelExpiredList.add(secondLevelCommentId);
//                }else{
//
//                }
//            }
//            //批量查询expired的二级content
//            List<Comment> secondLevelCommentsByIds = getCommentsByIds("2", secondLevelExpiredList);
//            Map<String,String> secondLevelExpiredMap=new HashMap<>();
//            for(Comment comment:secondLevelCommentsByIds){
//                //处理二级comment,得到expired的二级content
//                CommentContentJsonInCache commentContentJsonInCache=new CommentContentJsonInCache();
//                commentContentJsonInCache.setContent(comment.getContentCencered());
//                commentContentJsonInCache.setUserAvatorSrc(comment.getUserAvatorSrc());
//                commentContentJsonInCache.setUserName(comment.getUserName());
//                commentContentJsonInCache.setCreatedTime(comment.getCreatedTime());
//                commentContentJsonInCache.setLikeCount(comment.getLikeCount());
//                commentContentJsonInCache.setId(comment.getId());
//                FirstLevelReview firstLevelReview = firstLevelResultMap.get(comment.getParentId());
//                String secondLevelCommentJson = JSON.toJSONString(commentContentJsonInCache);
//                List<String> subCommentList = firstLevelReview!=null?firstLevelReview.getSubCommentList():new ArrayList<String>();
//                subCommentList.add(secondLevelCommentJson);
//                firstLevelReview.setSubCommentList(subCommentList);
//                secondLevelExpiredMap.put(COMMENT_CONTENT_JSON_PREFIX+comment.getId(), JSONObject.toJSONString(commentContentJsonInCache));
//            }
//            //批量缓存二级content
//            redisUtils.multiSetWithExpiry(secondLevelExpiredMap,3,TimeUnit.HOURS);
//        }
//        return firstLevelResultMap;
//    }
}
