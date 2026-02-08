package com.example.plantmarket.DTO;

import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.Tag;
import com.example.plantmarket.Entities.User;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.ArrayList;
import java.util.List;

@Data
public class ArticleDTO extends Article {
    @Field("tags")
    private Tag[] Tags;
    String ImageUrl;

    String Like;

    User user;
    public ArticleDTO(){

    }
    public ArticleDTO(Article article, Tag[] tags){
        super(article);
        this.ImageUrl=System.getenv("host");
        String imageId= String.valueOf(getImageId());
        this.ImageUrl="http://"+(this.ImageUrl==null?"localhost:9000/":this.ImageUrl)+article.getImageId()+".jpg";
        this.Tags=tags;
    }
    public ArticleDTO(Article article,Tag[] tags,User user){
        super(article);
        this.ImageUrl=System.getenv("host");
        String imageId= String.valueOf(getImageId());
        this.user=user;
        this.ImageUrl="http://"+(this.ImageUrl==null?"localhost:9000/":this.ImageUrl)+article.getImageId()+".jpg";
        this.Tags=tags;
    }
}
