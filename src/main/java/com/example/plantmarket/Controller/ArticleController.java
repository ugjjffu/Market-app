package com.example.plantmarket.Controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.Entities.*;
import com.example.plantmarket.Service.ServiceImpl.ArticleServiceImpl;
import com.example.plantmarket.Service.ServiceImpl.CommentServiceImpl;
import com.example.plantmarket.Service.ServiceImpl.ESserviceImpl;
import com.example.plantmarket.Service.ServiceImpl.UserServiceImpl;
import com.example.plantmarket.Utils.RedisUtils;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.*;
import org.springframework.web.bind.annotation.*;
import redis.clients.jedis.Tuple;

import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;


@RestController
@RequestMapping("/article")
@CrossOrigin("*")
public class ArticleController {
    public static final String PRODUCT_COUNTER_PREFIX="PRODUCT_COUNTER_PREFIX:";
    @Autowired
    ArticleServiceImpl articleService;

    @Autowired
    RedisUtils redisUtils;

    @Autowired
    UserServiceImpl userService;

    @Autowired
    RedisTemplate redisTemplate;
    @Autowired
    ESserviceImpl eSservice;

    @Resource(name="articlePageViewCache")
    Cache<String,Integer> cache;

    @Autowired
    CommentServiceImpl commentService;

    public static final String FIREST_LEVEL_COMMENT_PREFIX="FIREST_LEVEL_IN_ARTICLE:";

    public static final String SECOND_LEVEL_COMMENT_PREFIX="SECOND_LEVEL_IN_ARTICLE:";

    public static final String COMMENT_CONTENT_JSON_PREFIX="COMMENT_CONTENT_PREFIX:";

    public static final String SECOND_LEVEL_COMMENT_ZSET_LOCK_PREFIX="SECOND_LEVEL_COMMENT_ZSET_LOCK_PREFIX:";

    @PostMapping("/getArticles")
    public R getArticles(HttpServletRequest request) throws Exception {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String inputText=params.getString("inputText");
        //搜索文档
        List<ArticleDTO> articleDTOS = eSservice.searchArticles(inputText, 1);
        System.out.println("文本是"+articleDTOS.get(0).getArticleText());
        R<String> r = R.success("查询文章成功");
        r.add("article",articleDTOS);
        return r;
    }
    @PostMapping("/search/article")
    public R searchArticles(HttpServletRequest request) throws IOException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String inputText=params.getString("inputText");
        //搜索文档
        List<ArticleDTO> articleDTOS = eSservice.searchArticles(inputText, 1);
        R<String> r = R.success("查询文章成功");
        r.add("article",articleDTOS);
        return r;
    }
    @PostMapping("/getArticleById")
    public R getArticleById(HttpServletRequest request) throws IOException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String articleId=params.getString("articleId");
        String commentType=params.getString("type");
        //redis获取userAccount确定用户身份
        String userAccount=(String) redisTemplate.opsForValue().get(request.getHeader("Authorization"));
        System.out.println("用户accoutn是"+userAccount);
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
        String articleKey="ARTICLE:"+userAccount+articleId;
        ArticleDTO article = articleService.getArticleById(articleKey, userAccount, articleId);

        User user = eSservice.getUserByUserAccountSafe(userAccount);
        if(user.getId().equals("null")) user=userService.getUserByUserAccount(userAccount);
        article.setUser(user);
        System.out.println("查询文章时查到了user"+article.getUser().getGender());
        Integer c = cache.getIfPresent(articleId)==null?0:cache.getIfPresent(articleId);
        cache.put(articleId,c+1);
        //redis对文章计数,并且去es里给对应 num+tag的范围记录tag
        List<FirstLevelReview> finalReviews = getCommentsByMysql(articleId,commentType,0,40);
        R<String> r = R.success("成功查询");
        r.add("ARTICLE",article);
        r.add("IS_LIKE",true);
        r.add("COMMENT_LIST",finalReviews);
        System.out.println("评论"+JSONObject.toJSONString(finalReviews));
        return r;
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
        for(Comment c:commentsByRootId){
            FirstLevelReview firstLevelReview = new FirstLevelReview();
            System.out.println("评论是"+JSONObject.toJSONString(c));
            firstLevelReview.setFirstLevelReview(JSONObject.toJSONString(c));
            finalReviews.add(firstLevelReview);
        }
        return finalReviews;
    }
    public List<FirstLevelReview> getComments(String articleId,String commentType,Integer start,Integer end){
        List<CommentContentJsonInCache> res=new ArrayList<>();
        Set<String> firstLevelCommentIds=new HashSet<>();
        HashMap<String,FirstLevelReview> firstLevelResultMap=new HashMap<>();
        if(!redisTemplate.expire(FIREST_LEVEL_COMMENT_PREFIX+articleId,24, TimeUnit.HOURS)) {
            //如果缓存过期
            List<Comment> commentsByRootId = commentService.getCommentsByRootId(commentType, articleId);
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
            redisTemplate.opsForZSet().addIfAbsent(FIREST_LEVEL_COMMENT_PREFIX+articleId,commentSet,0);
            redisTemplate.expire("FIREST_LEVEL_COMMENT_PREFIX+articleId",3,TimeUnit.HOURS);
        }
        firstLevelCommentIds = redisTemplate.opsForZSet().range(FIREST_LEVEL_COMMENT_PREFIX + articleId, start, end);
        //处理一级content
        ArrayList<String> commentIdsList;
        if(firstLevelCommentIds.size()!=0) {
            commentIdsList = new ArrayList<String>(firstLevelCommentIds);
        }else{
            commentIdsList = new ArrayList<String>();
        }
        List<String> contentInCacheKeys=new ArrayList<>();
        for(int i=0;i<commentIdsList.size();i++){
            contentInCacheKeys.add(COMMENT_CONTENT_JSON_PREFIX+commentIdsList.get((i)));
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
        //对于每个一级,要查询10个二级
        for(String id:firstLevelCommentIds){
            //批量查二级,如果二级zset不存在,那么写二级zset
            //如果二级zset没过期
            Set<String> secondLevelCommentIds=new HashSet<>();
            if(!redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX+id,3,TimeUnit.HOURS)){
                List<Comment> secondLevelComment = commentService.getCommentsByParentid("2", id);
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
            secondLevelCommentIds = redisTemplate.opsForZSet().range(SECOND_LEVEL_COMMENT_PREFIX + id, 0, 9);
            List<String>secondLevelCommentIdsList = new ArrayList<String>();
            for(String s:secondLevelCommentIds){
                secondLevelCommentIdsList.add(s);
            }
            //批量查二级content,重复上述操作
            List<String> secondLevelCommentJsonList = redisTemplate.opsForValue().multiGet(secondLevelCommentIds);
            List<String> secondLevelExpiredList=new ArrayList<>();
            for(int i=0;i<secondLevelCommentJsonList.size();i++){
                if(secondLevelCommentJsonList.get(i)==null){
                    //如果content不存在,那么id加入到map里
                    String secondLevelCommentId=secondLevelCommentIdsList.get(i);
                    secondLevelExpiredList.add(secondLevelCommentId);
                }
            }
            //批量查询expired的二级content
            List<Comment> secondLevelCommentsByIds = commentService.getCommentsByIds("2", secondLevelExpiredList);
            Map<String,String> secondLevelExpiredMap=new HashMap<>();
            for(Comment comment:secondLevelCommentsByIds){
                //处理二级comment,得到expired的二级content
                CommentContentJsonInCache commentContentJsonInCache=new CommentContentJsonInCache();
                commentContentJsonInCache.setContent(comment.getContentCencered());
                commentContentJsonInCache.setUserAvatorSrc(comment.getUserAvatorSrc());
                commentContentJsonInCache.setUserName(comment.getUserName());
                commentContentJsonInCache.setCreatedTime(comment.getCreatedTime());
                commentContentJsonInCache.setLikeCount(comment.getLikeCount());
                commentContentJsonInCache.setId(comment.getId());
                FirstLevelReview firstLevelReview = firstLevelResultMap.get(comment.getParentId());
                String secondLevelCommentJson = JSON.toJSONString(commentContentJsonInCache);
                List<String> subCommentList = firstLevelReview.getSubCommentList()!=null?firstLevelReview.getSubCommentList():new ArrayList<String>();
                subCommentList.add(secondLevelCommentJson);
                firstLevelReview.setSubCommentList(subCommentList);
                secondLevelExpiredMap.put(COMMENT_CONTENT_JSON_PREFIX+comment.getId(),JSONObject.toJSONString(commentContentJsonInCache));
            }
            //批量缓存二级content
            redisUtils.multiSetWithExpiry(secondLevelExpiredMap,3,TimeUnit.HOURS);
        }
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
}
