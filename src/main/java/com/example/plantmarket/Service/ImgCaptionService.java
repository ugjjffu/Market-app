package com.example.plantmarket.Service;

import com.example.plantmarket.Common.R;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface ImgCaptionService {
    public R generateImgCaption(String userId,String imgPath);
    public R fetchImgCaptionByUserId(String userId,Integer number);
    public Map storeImage(String base64Image, String path);
}
