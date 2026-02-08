package com.example.plantmarket.Service.ServiceImpl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.*;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.util.ObjectBuilder;
import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.DTO.MerchantdiseDTO;
import com.example.plantmarket.DTO.StoreDTO;
import com.example.plantmarket.Entities.*;
import com.example.plantmarket.Utils.LuaUtils;
import com.example.plantmarket.Utils.keywordExtractionUtils.KeyWordExtractionUtils;
import org.elasticsearch.action.bulk.BulkRequestBuilder;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
@Service
public class ESserviceImpl {
    @Autowired
    ElasticsearchClient elasticsearchClient;
    @Autowired
    LuaUtils luaUtils;
    public List<MerchantdiseDTO> searchMerchandise(String inputText, double minScore) throws IOException {
        List<MerchantdiseDTO> res = new ArrayList<>();;
        try {
            SearchResponse<MerchantdiseDTO> response = elasticsearchClient.search(s -> s
                            .index("merchandises")
                            .query(q -> q
                                    .multiMatch(t -> t
                                            .query(inputText)
                                            .fields("merchandiseName", "briefIntroduction")
                                    )
                            ),
                    MerchantdiseDTO.class
            );
            List<Hit<MerchantdiseDTO>> hits = response.hits().hits();
            // 根据得分降序排序
            List<Hit<MerchantdiseDTO>> sortedHits = hits.stream()
                    .sorted(Comparator.comparingDouble(Hit<MerchantdiseDTO>::score).reversed())
                    .collect(Collectors.toList());

            // 获取得分前 k 的文档
            int k = 5; // 假设我们想要前 5 个最高分的文档
            List<Hit<MerchantdiseDTO>> topKHits = sortedHits.stream()
                    .limit(k)
                    .collect(Collectors.toList());

            // 打印得分和文档
            for (Hit<MerchantdiseDTO> hit : topKHits) {
                double score = hit.score();
                MerchantdiseDTO source = hit.source();
                res.add(source);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return res;
    }
    public List<StoreDTO> searchStore(String inputText, double minScore) throws IOException {
        List<StoreDTO> res = new ArrayList<>();;
        try {
            SearchResponse<StoreDTO> response = elasticsearchClient.search(s -> s
                            .index("stores")
                            .query(q -> q
                                    .multiMatch(t -> t
                                            .query(inputText)
                                            .fields("storeTitle", "storeBriefIntroduction")
                                    )
                            ),
                    StoreDTO.class
            );
            List<Hit<StoreDTO>> hits = response.hits().hits();
            // 根据得分降序排序
            List<Hit<StoreDTO>> sortedHits = hits.stream()
                    .sorted(Comparator.comparingDouble(Hit<StoreDTO>::score).reversed())
                    .collect(Collectors.toList());

            // 获取得分前 k 的文档
            int k = 5; // 假设我们想要前 5 个最高分的文档
            List<Hit<StoreDTO>> topKHits = sortedHits.stream()
                    .limit(k)
                    .collect(Collectors.toList());

            // 打印得分和文档
            for (Hit<StoreDTO> hit : topKHits) {
                double score = hit.score();
                StoreDTO source = hit.source();
                res.add(source);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return res;
    }

    public List<ArticleDTO> searchArticles(String inputText, double minScore) throws IOException {
//        SearchRequest searchRequest = new SearchRequest("articles"); // 替换为你的索引名称
//        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
//                .query(QueryBuilders.multiMatchQuery(inputText, "articleTitle", "articleContent"))
//                // 其他查询条件，例如分页、排序等
//                ;
//
//        searchRequest.source(searchSourceBuilder);

        List<ArticleDTO> res = new ArrayList<>();;
        try {
            SearchResponse<ArticleDTO> response = elasticsearchClient.search(s -> s
                            .index("articles")
                            .query(q -> q
                                    .multiMatch(t -> t
                                            .query(inputText)
                                            .fields("articleTitle", "articleText")
                                    )
                            ),
                    ArticleDTO.class
            );
            List<Hit<ArticleDTO>> hits = response.hits().hits();
            // 根据得分降序排序
            List<Hit<ArticleDTO>> sortedHits = hits.stream()
                    .sorted(Comparator.comparingDouble(Hit<ArticleDTO>::score).reversed())
                    .collect(Collectors.toList());

            // 获取得分前 k 的文档
            int k = 5; // 假设我们想要前 5 个最高分的文档
            List<Hit<ArticleDTO>> topKHits = sortedHits.stream()
                    .limit(k)
                    .collect(Collectors.toList());

            // 打印得分和文档
            for (Hit<ArticleDTO> hit : topKHits) {
                double score = hit.score();
                ArticleDTO source = hit.source();
                res.add(source);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return res;
    }
    public List<MerchantdiseDTO> getMerchandisesByStoreId(String storeId) throws IOException {
        SearchResponse<MerchantdiseDTO> merchandises = elasticsearchClient.search(s -> s
                        .index("merchandises")
                        .query(q -> q
                                .match(t->t
                                        .query(storeId)
                                        .field("storeId")
                                )
                        ),
                MerchantdiseDTO.class
        );
        List<MerchantdiseDTO> merchantdiseDTOS=new ArrayList<>();
        for (Hit<MerchantdiseDTO> hit : merchandises.hits().hits()) {
            double score = hit.score();
            MerchantdiseDTO source = hit.source();
            merchantdiseDTOS.add(source);
        }
        return merchantdiseDTOS;
    }
    public List<StoreDTO> searchStores(String inputText, double minScore) throws IOException {
        List<StoreDTO> res = new ArrayList<>();;
        try {
            SearchResponse<StoreDTO> response = elasticsearchClient.search(s -> s
                            .index("stores")
                            .query(q -> q
                                    .multiMatch(t -> t
                                            .query(inputText)
                                            .fields("storeTitle", "storeBriefIntroduction")
                                    )
                            ),
                    StoreDTO.class
            );
            List<Hit<StoreDTO>> hits = response.hits().hits();
            // 根据得分降序排序
            List<Hit<StoreDTO>> sortedHits = hits.stream()
                    .sorted(Comparator.comparingDouble(Hit<StoreDTO>::score).reversed())
                    .collect(Collectors.toList());

            // 获取得分前 k 的文档
            int k = 5; // 假设我们想要前 5 个最高分的文档
            List<Hit<StoreDTO>> topKHits = sortedHits.stream()
                    .limit(k)
                    .collect(Collectors.toList());

            // 打印得分和文档
            for (Hit<StoreDTO> hit : topKHits) {
                double score = hit.score();
                StoreDTO source = hit.source();
                res.add(source);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return res;
    }
    public List<StoreDTO> getStoresByUserId(String userAccount) throws IOException {
        SearchResponse<StoreDTO> stores = elasticsearchClient.search(s -> s
                        .index("stores")
                        .query(q -> q
                                .match(t->t
                                        .query(userAccount)
                                        .field("merchantAccount")
                                )
                        ),
                StoreDTO.class
        );
        List<StoreDTO> storeDTOS=new ArrayList<>();
        for (Hit<StoreDTO> hit : stores.hits().hits()) {
            double score = hit.score();
            StoreDTO source = hit.source();
            storeDTOS.add(source);
        }
        return storeDTOS;
    }
    public ArticleDTO getArticleById(String id) throws IOException {
        SearchResponse<ArticleDTO> articles = elasticsearchClient.search(s -> s
                        .index("articles")
                        .query(q -> q
                                .match(t->t
                                        .query(id)
                                        .field("id")
                                )
                        ),
                ArticleDTO.class
        );
        return articles.hits().hits().get(0).source();
    }
    public Set<LikeRecord> getLikeRecordByUserAccount(String userAccount) throws IOException {
        SearchResponse<LikeRecord> likeReocrd = elasticsearchClient.search(s -> s
                        .index("articles")
                        .query(q -> q
                                .match(t->t
                                        .query(userAccount)
                                        .field("userAccount")
                                )
                        )
//                        .sort(SortOptions.of(d->d.field(FieldSort.of(h->h.field("createAt")))))
                        // 设置从0开始，获取前500条数据
                        .from(0)
                        .size(500)
                ,
                LikeRecord.class
        );
        Set<LikeRecord> likeRecords=new HashSet<>();
        List<Hit<LikeRecord>> hits = likeReocrd.hits().hits();
        // 根据得分降序排序
        List<Hit<LikeRecord>> sortedHits = hits.stream()
                .sorted(Comparator.comparingDouble(Hit<LikeRecord>::score).reversed())
                .collect(Collectors.toList());

        // 获取得分前 k 的文档
        int k = 5; // 假设我们想要前 5 个最高分的文档
        List<Hit<LikeRecord>> topKHits = sortedHits.stream()
                .limit(k)
                .collect(Collectors.toList());

        // 打印得分和文档
        for (Hit<LikeRecord> hit : topKHits) {
            double score = hit.score();
            LikeRecord source = hit.source();
            likeRecords.add(source);
        }
        return likeRecords;
    }
    public MerchantdiseDTO getMerchandiseById(String id) throws IOException {
        SearchResponse<MerchantdiseDTO> merchandise = elasticsearchClient.search(s -> s
                        .index("merchandises")
                        .query(q -> q
                                .match(t->t
                                        .query(id)
                                        .field("id")
                                )
                        ),
                MerchantdiseDTO.class
        );
        return merchandise.hits().hits().get(0).source();
    }
    public User getUserByUserAccount(String userAccount) throws IOException {
        SearchResponse<User> res = elasticsearchClient.search(s -> s
                        .index("user")
                        .query(q -> q
                                .match(t->t
                                        .query(userAccount)
                                        .field("userAccount")
                                )
                        ),
                User.class
        );
        return res.hits().hits().get(0).source();
    }
    public User getUserByUserAccountSafe(String userAccount) throws IOException {
        SearchResponse<User> res = elasticsearchClient.search(s -> s
                        .index("user")
                        .query(q -> q
                                .match(t->t
                                        .query(userAccount)
                                        .field("userAccount")
                                )
                        ),
                User.class
        );
        User user;
        if(res.hits().hits().size()!=0) {
            user = res.hits().hits().get(0).source();
        }else{
            user=new User();
            user.setId("null");
        }
        user.setPassword(null);
        user.setIdentityCard(null);
        user.setLocation(null);
        user.setSalt(null);
        user.setIsDanger(null);
        user.setMailbox(null);
        return user;
    }
    public StoreDTO getStoreById(String id) throws IOException {
        SearchResponse<StoreDTO> stores = elasticsearchClient.search(s -> s
                        .index("articles")
                        .query(q -> q
                                .match(t->t
                                        .query(id)
                                        .field("id")
                                )
                        ),
                StoreDTO.class
        );
        return stores.hits().hits().get(0).source();
    }
    public ArticleDTO insertUserPortrait(String userAccount, Tag[] tags,Long num) throws IOException {
        Integer length=tags.length;
        BulkRequest.Builder br = new BulkRequest.Builder();
        int count=0;
        for(Tag tag:tags){
            UserPortrait userPortrait=new UserPortrait();
            userPortrait.setId(userAccount+":"+(num+count++)%1000);
            userPortrait.setUserAccount(userAccount);
            userPortrait.setTag(tag);
            br.operations(op -> op
                    .index(idx -> idx
                            .index("user_portraits")
                            .id(userPortrait.getId())
                            .document(userPortrait)
                    )
            );
        }
        BulkResponse result = elasticsearchClient.bulk(br.build());
        return new ArticleDTO();
    }

//    public Map getTopTenTags(String userAccount) throws IOException {
//        elasticsearchClient.search(s -> s
//                        .index("user_portraits")
//                        .query(q -> q
//                                .match(t->t
//                                        .query(id)
//                                        .field("id")
//                                )
//                        ),
//                ArticleDTO.class
//        );
//    }
    //返回一个有多个tag,空格分隔的string
    public String getTopTenTags(String userAccount) throws IOException {
        co.elastic.clients.elasticsearch.core.SearchRequest searchRequest=new co.elastic.clients.elasticsearch.core.SearchRequest.Builder().index("user_portraits").build();
//        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
//                .query(QueryBuilders.matchQuery("userAccount", userAccount)) // 过滤特定用户ID的文档
//                .aggregation(AggregationBuilders.terms("top_tags") // 创建terms聚合
//                        .field("tag.name") // 聚合字段
//                        .order(BucketOrder.count(true)) // 按计数排序
//                        .size(20) // 返回前20个结果
//                );
////        searchRequest.source(searchSourceBuilder);
        // 执行搜索请求并获取响应
        SearchResponse<UserPortrait> search = elasticsearchClient.search(s -> s
                        .index("user_portraits")
                        .query(q -> q
                                .match(t -> t
                                        .query(userAccount)
                                        .field("userAccount"))
                        )
                        .aggregations("top_tags", a -> a
                                .terms(h -> h.field("tag.name")
                                        .size(10)))
                ,
                UserPortrait.class
        );
        // 获取聚合结果
//        Map<String, Aggregate> aggregations = search.aggregations();
//        Aggregate aggregate = aggregations.get("top_tags");
//        // 返回聚合结果
//        // 创建一个Map来存储每个标签及其计数
//        Buckets<DoubleTermsBucket> buckets = aggregate.dterms().buckets();
        List<StringTermsBucket> top_tags = search.aggregations()
                .get("top_tags")
                .sterms().buckets().array();
        StringBuilder stringBuilder=new StringBuilder();
        for(StringTermsBucket bucket : top_tags){
            stringBuilder.append(bucket.key()._toJsonString());
        }
        return stringBuilder.toString();
    }
    public boolean insertMerchandise(Merchantdise merchantdise) throws IOException {
        //提取关键词开始
        String id=merchantdise.getId();
        Tag[] tags = extractTagsForMerchandise(merchantdise);
        //提取关键词结束
        MerchantdiseDTO mercahntdiseDTO = new MerchantdiseDTO(merchantdise,tags);
        CreateResponse createResponse = elasticsearchClient.create(c -> c
                .index("merchandises") // 索引名字
                .id(String.valueOf(id)) // id
                .document(mercahntdiseDTO) // 实体类
        );
//        elasticsearchClient.update(c->c
//                .index("merchandises") // 索引名字
//                .id(String.valueOf(id)) // id
//                        .doc(mercahntdiseDTO)
//                ,MerchantdiseDTO.class
//        );
        return true;
    }

    public boolean insertArticle(Article article) throws IOException {
        //提取关键词开始
        String id=article.getId();
        Tag[] tags = extractTagsForArticle(article);
        //提取关键词结束
        ArticleDTO articleDTO = new ArticleDTO(article, tags);
        CreateResponse createResponse = elasticsearchClient.create(c -> c
                .index("articles") // 索引名字
                .id(String.valueOf(id)) // id
                .document(articleDTO) // 实体类
        );
        System.out.println("文章成功插入es");
        return true;
    }
    public boolean updateComment(Comment comment) throws IOException {
        String id=comment.getId();
        UpdateResponse createResponse = elasticsearchClient.update(c -> c
                        .index("comment") // 索引名字
                        .id(String.valueOf(id)) // id
                        .doc(comment) // 实体类
                , Comment.class
        );
        return true;
    }
    public boolean insertComment(Comment comment) throws IOException {
        //提取关键词开始
        String id=comment.getId();
        //提取关键词结束
        CreateResponse createResponse = elasticsearchClient.create(c -> c
                .index("comment") // 索引名字
                .id(String.valueOf(id)) // id
                .document(comment) // 实体类
        );
        System.out.println("comment成功插入es");
        return true;
    }
    public boolean insertLikeRecord(LikeRecord likeRecord) throws IOException {
        //提取关键词开始
        String id=likeRecord.getId();
        //提取关键词结束
        CreateResponse createResponse = elasticsearchClient.create(c -> c
                .index("like_record") // 索引名字
                .id(String.valueOf(id)) // id
                .document(likeRecord) // 实体类
        );
        System.out.println("文章成功插入es");
        return true;
    }
    public boolean insertUser(User user) throws IOException {
        //提取关键词开始
        String id= String.valueOf(user.getId());
        //提取关键词结束
        CreateResponse createResponse = elasticsearchClient.create(c -> c
                .index("user") // 索引名字
                .id(String.valueOf(id)) // id
                .document(user) // 实体类
        );
        System.out.println("用户成功插入es");
        return true;
    }
    public boolean updateMerchandise(Merchantdise merchantdise,int flag) throws IOException {
        String id=merchantdise.getId();
        //1 代表生成tag,0不生成tag
        if(flag==1) {
            Tag[] tags = extractTagsForMerchandise(merchantdise);
            MerchantdiseDTO merchantdiseDTO = new MerchantdiseDTO(merchantdise, tags);
            UpdateResponse createResponse = elasticsearchClient.update(c -> c
                            .index("merchandises") // 索引名字
                            .id(String.valueOf(id)) // id
                            .doc(merchantdiseDTO) // 实体类
                    , MerchantdiseDTO.class
            );
        }else{
            UpdateResponse createResponse = elasticsearchClient.update(c -> c
                            .index("merchandises") // 索引名字
                            .id(String.valueOf(id)) // id
                            .doc( merchantdise) // 实体类
                    , Merchantdise.class
            );
        }
        return true;
    }
    public boolean updateUser(User user) throws IOException {
        String id=user.getId();
        user.setPassword(null);
        user.setSalt(null);
            UpdateResponse createResponse = elasticsearchClient.update(c -> c
                            .index("user") // 索引名字
                            .id(String.valueOf(id)) // id
                            .doc(user) // 实体类
                    , User.class
            );
        return true;
    }
    public boolean updateArticle(Article aricle,int flag) throws IOException {
        String id=aricle.getId();
        //1 代表生成tag,0不生成tag
        if(flag==1) {
            System.out.println("文章插入同步到es");
            Tag[] tags = extractTagsForArticle(aricle);
            ArticleDTO articleDTO = new ArticleDTO(aricle, tags);
            UpdateResponse createResponse = elasticsearchClient.update(c -> c
                            .index("articles") // 索引名字
                            .id(String.valueOf(id)) // id
                            .doc(articleDTO) // 实体类
                    , MerchantdiseDTO.class
            );
        }else{
            System.out.println("文章访问同步到es");
            ArticleDTO articleDTO = new ArticleDTO(aricle, null);
            UpdateResponse createResponse = elasticsearchClient.update(c -> c
                            .index("articles") // 索引名字
                            .id(String.valueOf(id)) // id
                            .doc(articleDTO) // 实体类
                    , MerchantdiseDTO.class
            );
        }
        return true;
    }
    public Tag[] extractTagsForMerchandise(Merchantdise merchantdise){
        String merchantdiseName=merchantdise.getMerchandiseName();
        String briefIntroduction=merchantdise.getBriefIntroduction();
        String id=merchantdise.getId();
        List<String> keywords = KeyWordExtractionUtils.textRank(merchantdiseName, merchantdiseName.length()/2>5?5:merchantdiseName.length()/2);
        keywords.addAll(KeyWordExtractionUtils.textRank(briefIntroduction, briefIntroduction.length() / 5));
        List<Tag> tagList = keywords.stream()
                .map(name -> new Tag(name))
                .collect(Collectors.toList());
        Tag[] tags = tagList.toArray(new Tag[tagList.size()]);
        return tags;
    }
    public Tag[] extractTagsForArticle(Article article){
        String merchantdiseName=article.getArticleTitle();
        String briefIntroduction=article.getArticleText();
        String id=article.getId();
        List<String> keywords = KeyWordExtractionUtils.textRank(merchantdiseName, merchantdiseName.length()/2>5?5:merchantdiseName.length()/2);
        keywords.addAll(KeyWordExtractionUtils.textRank(briefIntroduction, briefIntroduction.length() / 5));
        List<Tag> tagList = keywords.stream()
                .map(name -> new Tag(name))
                .collect(Collectors.toList());
        Tag[] tags = tagList.toArray(new Tag[tagList.size()]);
        return tags;
    }
}
