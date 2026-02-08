package com.example.plantmarket.Service.ServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.Entities.ArticleImages;
import com.example.plantmarket.Entities.User;
import com.example.plantmarket.Mapper.ImageMapper;
import com.example.plantmarket.Mapper.UserMapper;
import com.example.plantmarket.Service.ImageService;
import com.example.plantmarket.Service.UserService;
import com.example.plantmarket.Utils.ImageUtil;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ImageServiceImpl  extends ServiceImpl<ImageMapper, ArticleImages> implements ImageService {
    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;
    @Override
    public Map   storeImage(String base64Image, String path) {
        ArticleImages articleImage=new ArticleImages();
        long id = snowflakeIdWorker.nextId();
        long imageId=snowflakeIdWorker.nextId();
        articleImage.setId(id);
        articleImage.setImageId(imageId);
        articleImage.setImagePath(path);
        String imageRepoIp = System.getProperty("imageRepoIp", "localhost:9000/");
        articleImage.setImageUrl(imageRepoIp+imageId+".jpg");
//        articleImage.setImageUrl("localhost:9000/"+);
        this.baseMapper.insertOrUpdate(articleImage);
        ImageUtil.generateImage(base64Image,path,imageId);
        Map<String,String> map=new HashMap<String,String>();
        map.put("id",String.valueOf(id));
        map.put("imageId",String.valueOf(imageId));
        return map;
    }
}
