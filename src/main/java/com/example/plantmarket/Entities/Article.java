package com.example.plantmarket.Entities;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.io.Serializable;

@Data
public class Article implements Serializable {
    public Article(){}
    public Article(Article article){
        id=article.id;
        ArticleText=article.ArticleText;
        ArticleTitle=article.ArticleTitle;
        UserId=article.getUserId();
        CreatedAt=article.getCreatedAt();
        ImageId=article.getImageId();
        this.IsHot=article.getIsHot();
        this.PageView=article.getPageView();
        this.LikeCount=article.getLikeCount();
        Author=article.getAuthor();
    }

    public Article(JSONObject article){
        this.id=article.getString("id");
        this.ArticleText = article.getString("article_text");
        this.ArticleTitle=article.getString("article_title");
        this.UserId=article.getString("user_id");
        this.CreatedAt=article.getString("created_at");
        this.ImageId=article.getString("image_id");
        this.IsHot=article.getString("is_hot");
        this.PageView=article.getString("page_view");
        this.LikeCount=article.getString("like_count");
        this.Author=article.getString("author");
    }

    String id;
    String ArticleText;
    String ArticleTitle;
    String UserId;

    String Author;
    @Field("createdAt")
    String CreatedAt;
    String ImageId;

    String IsHot;

    String PageView;

    String LikeCount;
}
