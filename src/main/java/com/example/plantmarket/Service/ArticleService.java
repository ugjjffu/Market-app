package com.example.plantmarket.Service;

import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.Tag;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface ArticleService {
    public Article insertArticle(String id,String imageId,String title,String text,String userId);
    public ArticleDTO getArticleById(String articleKey,String username,String articleId) throws IOException;

    public void updatePageViewBatch(Map<String, Integer> pageViewMap) throws SQLException;
    public void updateLikeBatch(Map<String, Integer> pageViewMap) throws SQLException;

}
