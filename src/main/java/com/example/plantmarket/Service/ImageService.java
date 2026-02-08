package com.example.plantmarket.Service;

import com.example.plantmarket.Entities.User;

import java.util.Map;

public interface ImageService {
    public Map storeImage(String base64Image, String path);
}
