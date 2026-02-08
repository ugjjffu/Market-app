package com.example.plantmarket.Controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.Entities.Comment;
import com.example.plantmarket.Entities.CommentContentJsonInCache;
import com.example.plantmarket.Entities.FirstLevelReview;
import com.example.plantmarket.Service.CommentService;
import com.example.plantmarket.Service.ServiceImpl.CommentServiceImpl;
import com.example.plantmarket.Utils.RedisUtils;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.example.plantmarket.Controller.ArticleController.*;

@RestController
@RequestMapping("/comment")
@CrossOrigin("*")
public class CommentController {
    @Autowired
    CommentServiceImpl commentService;

    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;

    @Autowired
    RedisUtils redisUtils;

    @Autowired
    RedisTemplate redisTemplate;

    @RequestMapping("/send")
    public R send(HttpServletRequest request) throws IOException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String content=params.getString("content");
        String type=params.getString("type");
        String rootId=params.getString("rootId");
        String userName=params.getString("userName");
        String parentId=params.getString("parentId");
        String imgIds=params.getString("imgIds");
        String id =String.valueOf(snowflakeIdWorker.nextId());
        String userInfo=params.getString("userInfo");
        System.out.println(content+"content");
        //前端localStorage里带着userInfo过来
        JSONObject jsonObject = JSON.parseObject(userInfo);
        String avatorSrc = jsonObject.getString("avatorSrc");
        String alia = jsonObject.getString("alia");
        //这里之后改为mq,防止过高tps打崩db
        commentService.send(id,content,type,rootId,parentId,imgIds,avatorSrc,alia);
        return R.success("发送评论成功");
    }

    @RequestMapping("/getCommentById")
    public R Comment(HttpServletRequest request) throws IOException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String articleId=params.getString("articleId");
        String commentType=params.getString("type");
        Integer startNumberOfPage=Integer.valueOf(params.getString("startNumberOfPage"));
        System.out.println("startNumberOfPage是"+startNumberOfPage);
        List<FirstLevelReview> comments = getComments(articleId, commentType, startNumberOfPage * 10, (startNumberOfPage + 4) * 10);
        R<String> r = R.success("查询成功");
        r.add("COMMENT_LIST",comments);
        return r;
    }
    public List<FirstLevelReview> getComments(String articleId, String commentType, Integer start, Integer end){
        List<CommentContentJsonInCache> res=new ArrayList<>();
        Set<String> firstLevelCommentIds=new HashSet<>();
        HashMap<String,FirstLevelReview> firstLevelResultMap=new HashMap<>();
        if(!redisTemplate.expire(FIREST_LEVEL_COMMENT_PREFIX+articleId,24, TimeUnit.HOURS)) {
            //如果缓存过期
            List<Comment> commentsByRootId=commentsByRootId = commentService.getCommentsByRootId(commentType, articleId);
            //查询所有一级
            //try to get a updateCacheSign in redis,if can not fetch it,put a put it into mq,stored it in zset,else
            Set<ZSetOperations.TypedTuple> commentSet = new HashSet<>();
            Iterator<Comment> iterator = commentsByRootId.iterator();
            while (iterator.hasNext()) {
                Comment comment = iterator.next();
                CommentContentJsonInCache commentContentJsonInCache = new CommentContentJsonInCache();
                commentContentJsonInCache.setContent(comment.getContentCencered());
                commentContentJsonInCache.setId(comment.getId());
                commentContentJsonInCache.setUserName(comment.getUserName());
                commentContentJsonInCache.setUserAvatorSrc(comment.getUserAvatorSrc());
                commentContentJsonInCache.setLikeCount(comment.getLikeCount());
                res.add(commentContentJsonInCache);
                commentSet.add(new DefaultTypedTuple<>(comment.getId(), Double.valueOf(comment.getLikeCount())));
            }
            //改为检查幂等,放mq,这里暂时这么写,但是这样会db抖动,所以将来改为mq,实现"缓存只会被重建一次"
            redisTemplate.opsForZSet().addIfAbsent(FIREST_LEVEL_COMMENT_PREFIX+articleId,commentSet);
            redisTemplate.expire("FIREST_LEVEL_COMMENT_PREFIX+articleId",3,TimeUnit.HOURS);
        }
        firstLevelCommentIds = redisTemplate.opsForZSet().range(FIREST_LEVEL_COMMENT_PREFIX + articleId, start, end);
        System.out.println("查到的id size为"+firstLevelCommentIds.size());
        //处理一级content
        List<String>commentIdsList = new ArrayList<String>(firstLevelCommentIds);
        List<String> contentInCacheKeys=new ArrayList<>();
        for(String key:commentIdsList){
            contentInCacheKeys.add(COMMENT_CONTENT_JSON_PREFIX+key);
        }
        //批量查content
        List<String> contentJsonList = redisTemplate.opsForValue().multiGet(contentInCacheKeys);
        List<String> contentExpired=new ArrayList<>();
        for(int i=0;i<contentJsonList.size();i++){
            if(contentJsonList.get(i)==null){
                //content不存在就放到map里
                String id = commentIdsList.get(i);
                contentExpired.add(id);
            }else{
                FirstLevelReview firstLevelReview = new FirstLevelReview();
                firstLevelReview.setFirstLevelReview(contentJsonList.get(i));
                firstLevelReview.setCountOfAllSubComment(String.valueOf(redisTemplate.opsForZSet().size(SECOND_LEVEL_COMMENT_PREFIX+commentIdsList.get(i))));
                firstLevelResultMap.put(commentIdsList.get(i),firstLevelReview);
            }
        }
        //批量查询不存在的一级content
        List<Comment> expiredFirstLevelComment = contentExpired.size()!=0?commentService.getCommentsByIds("1", contentExpired):new ArrayList<Comment>();
        Map<String,String> firstLevelExpiredCommentMap=new HashMap<>();
        for(Comment comment:expiredFirstLevelComment){
            //处理查询到的comment变为一个content map
            CommentContentJsonInCache commentContentJsonInCache=new CommentContentJsonInCache();
            commentContentJsonInCache.setContent(comment.getContentText());
            commentContentJsonInCache.setUserAvatorSrc(comment.getUserAvatorSrc());
            commentContentJsonInCache.setUserName(comment.getUserName());
            commentContentJsonInCache.setLikeCount(comment.getLikeCount());
            commentContentJsonInCache.setCreatedTime(comment.getCreatedTime());
            commentContentJsonInCache.setId(comment.getId());
            FirstLevelReview firstLevelReview = new FirstLevelReview();
            firstLevelReview.setFirstLevelReview(JSON.toJSONString(commentContentJsonInCache));
            firstLevelReview.setCountOfAllSubComment(String.valueOf(firstLevelReview.getCountOfAllSubComment()+redisTemplate.opsForZSet().size(SECOND_LEVEL_COMMENT_PREFIX+comment.getId())));
            firstLevelResultMap.put(comment.getId(),firstLevelReview);
            firstLevelExpiredCommentMap.put(COMMENT_CONTENT_JSON_PREFIX+comment.getId(),JSONObject.toJSONString(commentContentJsonInCache));
        }
        //根据content map 批量插入content
        redisUtils.multiSetWithExpiry(firstLevelExpiredCommentMap,3,TimeUnit.HOURS);
        firstLevelResultMap=commentService.getSecondLevelCommentByfirstLevelCommentIds(firstLevelCommentIds,firstLevelResultMap,10);
        //改为有时间的mutipleSet
//            redisTemplate.opsForValue().multiSet(map,10.);
//            redisTemplate.opsForValue().multiSet();
        List<FirstLevelReview> finalReviews=new ArrayList<>();
        for(Map.Entry<String,FirstLevelReview> entry:firstLevelResultMap.entrySet()){
            finalReviews.add(entry.getValue());
            System.out.println("评论"+((FirstLevelReview)entry.getValue()).getFirstLevelReview());
        }
        return finalReviews;
    }
    public List<FirstLevelReview> getCommentsByMysql(String articleId, String commentType, Integer start, Integer end){
        List<CommentContentJsonInCache> res=new ArrayList<>();
        Set<String> firstLevelCommentIds=new HashSet<>();
        HashMap<String,FirstLevelReview> firstLevelResultMap=new HashMap<>();
        List<Comment> commentsByRootId=commentsByRootId = commentService.getCommentsByRootId(commentType, articleId);
        firstLevelResultMap=commentService.getSecondLevelCommentByfirstLevelCommentIds(firstLevelCommentIds,firstLevelResultMap,10);
        //改为有时间的mutipleSet
//            redisTemplate.opsForValue().multiSet(map,10.);
//            redisTemplate.opsForValue().multiSet();
        List<FirstLevelReview> finalReviews=new ArrayList<>();
        for(Map.Entry<String,FirstLevelReview> entry:firstLevelResultMap.entrySet()){
            finalReviews.add(entry.getValue());
            System.out.println("评论"+((FirstLevelReview)entry.getValue()).getFirstLevelReview());
        }
        return finalReviews;
    }
    @RequestMapping("/getSecondLevelCommentByFirstLevelCommentId")
    public R getSecondLevelCommentByFirstLevelCommentId(HttpServletRequest request) throws IOException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String commentId=params.getString("commentId");
        String type=params.getString("commentId");
        HashMap<String,FirstLevelReview> firstLevelResultMap=new HashMap<>();
        firstLevelResultMap.put(commentId,new FirstLevelReview());
        Set<String> set=new HashSet<>();
        set.add(commentId);
        firstLevelResultMap = commentService.getSecondLevelCommentByfirstLevelCommentIds(set,firstLevelResultMap,1000);
        List<FirstLevelReview> finalReviews=new ArrayList<>();
        for(Map.Entry<String,FirstLevelReview> entry:firstLevelResultMap.entrySet()){
            finalReviews.add(entry.getValue());
            System.out.println("查到了评论"+((FirstLevelReview)entry.getValue()).getSubCommentList());
        }
        R<String> r = R.success("查询二级评论成功").add("SECOND_LEVEL_REVIEW", finalReviews.get(0));
        return r;
    }
}
