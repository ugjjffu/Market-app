package com.example.plantmarket.Service.ServiceImpl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.CreateResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.Tag;
import com.example.plantmarket.Mapper.ArticleMapper;
import com.example.plantmarket.Service.ArticleService;
import com.example.plantmarket.Utils.LuaUtils;
import com.example.plantmarket.Utils.RedisUtils;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import com.example.plantmarket.Utils.keywordExtractionUtils.KeyWordExtractionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    private static final Logger logger=LoggerFactory.getLogger(ArticleServiceImpl.class);
    @Autowired
    SnowflakeIdWorker idWorker;

    @Autowired
    RedisTemplate redisTemplate;
    @Autowired
    RedisUtils redisUtils;
    @Autowired
    ESserviceImpl eSservice;
    @Autowired
    ElasticsearchClient elasticsearchClient;
    @Autowired
    LuaUtils luaUtils;
    public static final String PRODUCT_COUNTER_PREFIX="PRODUCT_COUNTER_PREFIX:";
    public static final String DISTRIBUTED_LOCK_PREFIX="DISTRIBUTED_LOCK_PREFIX";
    @Override
    public Article insertArticle(String id,String imageId, String title, String text,String userId) {
        Article article=new Article();
        try{
            article.setId(id);
            article.setImageId(imageId);
            article.setArticleText(text);
            article.setArticleTitle(title);
            article.setUserId(userId);
            article.setAuthor(userId);
            this.baseMapper.insertOrUpdate(article);
//            //提取关键词开始
//            List<String> keywords = KeyWordExtractionUtils.textRank(title, title.length()/2>5?5:title.length()/2);
//            keywords.addAll(KeyWordExtractionUtils.textRank(text, text.length() / 25));
//            List<Tag> tagList = keywords.stream()
//                    .map(name -> new Tag(name))
//                    .collect(Collectors.toList());
//            Tag[] tags = tagList.toArray(new Tag[tagList.size()]);
//            //提取关键词结束
//            ArticleDTO articleDto=new ArticleDTO(article,tags);
//            //es插入,暂时用同步双写,待升级为异步双写或canal
//            CreateResponse createResponse = elasticsearchClient.create(c -> c
//                    .index("articles") // 索引名字
//                    .id(String.valueOf(id)) // id
//                    .document(articleDto) // 实体类
//            );
        }catch (Exception e){
            //记录日志
            logger.error("插入文章错误:"+e);
        }
        return article;
    }

    @Override
    public ArticleDTO getArticleById(String articleKey,String userAccount,String articleId) throws IOException {
        //先去redis里查article
        ArticleDTO article =(ArticleDTO) redisTemplate.opsForValue().get(articleKey);
        //查到直接返回
        if(article==null){
            System.out.println("article为空");
            //查不到查es,然后加锁锁用户id,更新缓存
            article = eSservice.getArticleById(articleId);
            redisUtils.set(articleKey,article,20*60);
        };
        //更新es Tag
        //获取文章同时也要计数
        Tag[] tags=article.getTags();
        Long num = luaUtils.addProductCounter(PRODUCT_COUNTER_PREFIX + ":PRODUCT:" + userAccount, Integer.valueOf(tags.length));
        eSservice.insertUserPortrait(userAccount,tags,num);
        //这一段放到文章编辑里
//        //改完es加一个一秒分布式锁,保证最终一致
//        redisUtils.setNx(DISTRIBUTED_LOCK_PREFIX+articleId,"",1, TimeUnit.SECONDS);
        return article;
    }
    @Override
    public void updatePageViewBatch(Map<String, Integer> pageViewMap) throws SQLException {
        // 获取数据库连接
        Connection conn = null;
        try {
            conn = DriverManager.getConnection("jdbc:mysql://192.168.93.128:3307/plantMarket", "root", "123456");
            conn.setAutoCommit(false); // 关闭自动提交

            // 准备批量更新的SQL语句
            String sql = "UPDATE article SET page_view = page_view + ? WHERE id = ?";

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

    @Override
    public void updateLikeBatch(Map<String, Integer> map) throws SQLException {
        // 获取数据库连接
        Connection conn = null;
        try {
            conn = DriverManager.getConnection("jdbc:mysql://192.168.93.128:3307/plantMarket", "root", "123456");
            conn.setAutoCommit(false); // 关闭自动提交

            // 准备批量更新的SQL语句
            String sql = "UPDATE article SET like_count = like_count + ? WHERE id = ?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Map.Entry<String, Integer> entry : map.entrySet()) {
                    // 设置SQL语句的参数
                    ps.setInt(1, entry.getValue());
                    ps.setString(2, entry.getKey());
                    System.out.println("用户id是"+entry.getKey());
                    ps.addBatch(); // 添加到批处理

                    // 每添加一定数量的更新操作后执行批处理
                }
                ps.executeBatch();
                // 最后提交所有更新
                redisTemplate.delete("articleLikeCountHash");
                conn.commit();
            }
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // 如果出现异常，回滚事务
            }
            e.printStackTrace();
            throw e;
        } catch (Exception e){
            e.printStackTrace();
        }
        finally {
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
