package com.example.plantmarket.Utils;

import com.example.plantmarket.Entities.Article;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonToObjectUtils {
    public static final Article JsonToAriticle(String json) throws JsonProcessingException {
        ObjectMapper objectMapper=new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        Article article = objectMapper.readValue(json, Article.class);
        return article;
    }
}
