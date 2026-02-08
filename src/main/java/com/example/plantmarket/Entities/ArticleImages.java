package com.example.plantmarket.Entities;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class ArticleImages {
    private Long id;
    private Long imageId;
    private String imageUrl;
    private Timestamp createdAt;
    private String imagePath;
    private Long articleId;
}
