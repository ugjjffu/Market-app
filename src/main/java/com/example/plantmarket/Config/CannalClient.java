package com.example.plantmarket.Config;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.otter.canal.client.CanalConnector;
import com.alibaba.otter.canal.client.CanalConnectors;
import com.alibaba.otter.canal.protocol.CanalEntry;
import com.alibaba.otter.canal.protocol.Message;
import com.example.plantmarket.Entities.*;
import com.example.plantmarket.Service.ServiceImpl.CommentServiceImpl;
import com.example.plantmarket.Service.ServiceImpl.ESserviceImpl;
import com.example.plantmarket.Utils.RedisUtils;
import com.google.protobuf.ByteString;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Component
public class CannalClient implements InitializingBean {
    @Autowired
    ESserviceImpl eSservice;

    private final static int BATCH_SIZE = 1000;

    @Autowired
    RedisTemplate redisTemplate;

    @Autowired
    RedisUtils redisUtils;

    public static final String UserCachePrefix="UserCachePrefix";

    public static final String FIREST_LEVEL_COMMENT_PREFIX="FIREST_LEVEL_IN_ARTICLE:";

    public static final String SECOND_LEVEL_COMMENT_PREFIX="SECOND_LEVEL_IN_ARTICLE:";

    public static final String LOCK_PREFIX="LOCK_PREFIX:";

    @Autowired
    CommentServiceImpl commentService;

    @Override
    public void afterPropertiesSet() throws Exception {
        Thread thread=new Thread(()->{
            // 创建链接
            CanalConnector connector = CanalConnectors.newSingleConnector(new InetSocketAddress("192.168.93.128", 11111), "redis", "canal", "canal");
            try {
                //打开连接
                connector.connect();
                System.out.println("连接成功");
                //订阅数据库表,全部表
                connector.subscribe(".*\\..*");
                //回滚到未进行ack的地方，下次fetch的时候，可以从最后一个没有ack的地方开始拿
                connector.rollback();
                while (true) {
                    // 获取指定数量的数据
                    Message message = connector.getWithoutAck(BATCH_SIZE);
                    //获取批量ID
                    long batchId = message.getId();
                    //获取批量的数量
                    int size = message.getEntries().size();
                    //如果没有数据
                    if (batchId == -1 || size == 0) {
                        try {
                            //线程休眠2秒
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    } else {
                        //如果有数据,处理数据
                        List<CanalEntry.Entry> entries = message.getEntries();
                        for(CanalEntry.Entry entry:entries){
                            String tableName = entry.getHeader().getTableName();
                            CanalEntry.EntryType entryType = entry.getEntryType();
                            ByteString storeValue = entry.getStoreValue();
                            System.out.println("storeValue是"+storeValue);
                            if(CanalEntry.EntryType.ROWDATA.equals(entryType)){
                                CanalEntry.RowChange rowChange = CanalEntry.RowChange.parseFrom(storeValue);
                                //获取当前事件类型
                                CanalEntry.EventType eventType = rowChange.getEventType();
                                JSONObject afterData=new JSONObject();
                                JSONObject beforeData=new JSONObject();
                                List<CanalEntry.RowData> rowDatasList = rowChange.getRowDatasList();
                                for(CanalEntry.RowData rowData:rowDatasList){
                                    List<CanalEntry.Column> afterColumnsList = rowData.getAfterColumnsList();
                                    List<CanalEntry.Column> beforeColumnsList = rowData.getBeforeColumnsList();
                                    for(CanalEntry.Column column:afterColumnsList){
                                        afterData.put(column.getName(),column.getValue());
                                    }
                                    for(CanalEntry.Column column:beforeColumnsList){
                                        beforeData.put(column.getName(),column.getValue());
                                    }
                                    int regenerateTagsflag=0;
                                    if(beforeData.getString("page_view")!=null&&beforeData.getString("page_view").equals(afterData.getString("page_view"))){
                                       regenerateTagsflag=1;
                                    }
//                                    if(tableName.equals("merchantdise")){
//                                        Merchantdise merchantdise=new Merchantdise(afterData);
//                                        System.out.println("事件类型是"+eventType.toString());
//                                        if(eventType.toString().equals("UPDATE")){
//                                            //json转object
//                                            //调用es,redis
//                                            eSservice.updateMerchandise(merchantdise,regenerateTagsflag);
//                                            System.out.println(merchantdise);
//                                        }
//                                        if(eventType.toString().equals("INSERT")){
//                                            //json转object
//                                            //调用es,redis
//                                            eSservice.insertMerchandise(merchantdise);
//                                            System.out.println(merchantdise);
//                                        }
//                                    }
                                    if(tableName.equals("article")){
                                        Article article = new Article(afterData);
                                        System.out.println("事件类型是"+eventType.toString());
                                        if(eventType.toString().equals("UPDATE")){
                                            //json转object
                                            //调用es,redis
                                            try {
                                                eSservice.updateArticle(article, regenerateTagsflag);
                                            }catch (Exception e){
                                                System.out.println(e);
                                            }
                                            System.out.println(article);
                                        }
                                        if(eventType.toString().equals("INSERT")){
                                            eSservice.insertArticle(article);
                                            System.out.println(article);
                                        }
                                    }
                                    System.out.println("afterData是"+afterData);
                                }
                                if(tableName.equals("like_record")){
                                    System.out.println("canal监听到likerecord改变");
                                    LikeRecord likeRecord=new LikeRecord(afterData);
                                    System.out.println("事件类型是"+eventType.toString());
                                    if(eventType.toString().equals("INSERT")){
                                        eSservice.insertLikeRecord(likeRecord);
                                        System.out.println(likeRecord);
                                    }
                                }
                                if(tableName.equals("user")){
                                    System.out.println("canal监听到user改变");
                                    System.out.println("id是"+afterData.getString("id"));
                                    User user = new User(afterData);
                                    //UserInfo插入es里
                                    if(eventType.toString().equals("INSERT")){
                                        eSservice.insertUser(user);
                                    }
                                    if(eventType.toString().equals("UPDATE")){
                                        redisTemplate.delete(UserCachePrefix+user.getUserAccount());
                                        eSservice.updateUser(user);
                                    }
                                }
                                if(tableName.equals("comment")){
                                    System.out.println("canal监听到comment改变");
                                    User user = new User(afterData);
                                    Comment comment=new Comment(afterData);
                                    //UserInfo插入es里
                                    if(eventType.toString().equals("INSERT")){
                                        eSservice.insertComment(comment);
                                        if(comment.getCommentType().equals("1")){
                                            //expire判断一级,加一级zset,加一级content
                                            if(!redisTemplate.expire(FIREST_LEVEL_COMMENT_PREFIX+comment.getRootId(),3, TimeUnit.HOURS)){
                                                if(redisUtils.acquire(LOCK_PREFIX+comment.getId(),10)){
                                                    if(!redisTemplate.expire(FIREST_LEVEL_COMMENT_PREFIX+comment.getRootId(),3, TimeUnit.HOURS)){
                                                        List<Comment> commentsByRootId = commentService.getCommentsByRootId("1",comment.getRootId());
                                                        Set<ZSetOperations.TypedTuple> set=new HashSet<>();
                                                        for(Comment firstLevelComment:commentsByRootId){
                                                            set.add(new DefaultTypedTuple<>(firstLevelComment.getId(), Double.valueOf(firstLevelComment.getLikeCount())));
                                                        }
                                                        redisTemplate.opsForZSet().add(FIREST_LEVEL_COMMENT_PREFIX+comment.getRootId(),set);
                                                        redisTemplate.expire(FIREST_LEVEL_COMMENT_PREFIX+comment.getRootId(),3,TimeUnit.HOURS);
                                                    }
                                                }else{
                                                    //log.log(canalxxxerror:参数)
                                                    //不行就记录日志报警并且转人工,带着任务和参数,人工排查问题并且同步
                                                }
                                            }else{
                                                redisTemplate.opsForZSet().add(FIREST_LEVEL_COMMENT_PREFIX+comment.getRootId(),comment.getId(),Double.valueOf(comment.getLikeCount()));
                                            }
                                        }else{
                                            //expire判断二级,加二级zset,加二级content
                                            if(!redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX+comment.getParentId(),3, TimeUnit.HOURS)){
                                                if(redisUtils.acquire(LOCK_PREFIX+comment.getId(),10)){
                                                    if(!redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX+comment.getParentId(),3, TimeUnit.HOURS)){
                                                        System.out.println("parentId是"+comment.getParentId());
                                                        List<Comment> commentsByParentid = commentService.getCommentsByParentid("2",comment.getParentId());
                                                        Set<ZSetOperations.TypedTuple> set=new HashSet<ZSetOperations.TypedTuple>();
                                                        for(Comment secondLevelComment:commentsByParentid){
                                                            set.add(new DefaultTypedTuple<>(secondLevelComment.getId(), Double.valueOf(secondLevelComment.getLikeCount())));
                                                        }
                                                        if(set.size()!=0) {
                                                            redisTemplate.opsForZSet().add(SECOND_LEVEL_COMMENT_PREFIX + comment.getParentId(), set);
                                                            redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX + comment.getParentId(), 3, TimeUnit.HOURS);
                                                        }
                                                    }else{
                                                        //没过期,那么加入zset
                                                        redisTemplate.opsForZSet().add(SECOND_LEVEL_COMMENT_PREFIX + comment.getParentId(), comment.getId(),Double.valueOf(comment.getLikeCount()));
                                                    }
                                                }else{
                                                    //log.log(canalxxxerror:参数)
                                                    //不行就记录日志报警并且转人工,带着任务和参数,人工排查问题并且同步
                                                }
                                                redisUtils.unlock(LOCK_PREFIX+comment.getId());
                                            }else{
                                                redisTemplate.opsForZSet().add(SECOND_LEVEL_COMMENT_PREFIX+comment.getParentId(),comment.getId(),Double.valueOf(comment.getLikeCount()));
                                                redisTemplate.expire(SECOND_LEVEL_COMMENT_PREFIX+comment.getParentId(),3,TimeUnit.HOURS);
                                            }
                                        }
                                        //expire判断一级,加一级zset,加一级content
                                        //expire判断二级,加二级zset,加二级content
                                        //不存在zset则拉取
                                    }
                                    if(eventType.toString().equals("UPDATE")){
//                                        redisTemplate.delete(UserCachePrefix+user.getUserAccount());
                                        eSservice.updateComment(comment);
                                    }
                                }
                            }else{
                                System.out.println("当前操作类型"+entryType);
                            }
                        }
                    }
                    //进行 batch id 的确认。确认之后，小于等于此 batchId 的 Message 都会被确认。
                    connector.ack(batchId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                connector.disconnect();
            }
        });
        thread.start();
    }
}