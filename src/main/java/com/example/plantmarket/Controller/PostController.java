package com.example.plantmarket.Controller;


import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.CreateResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baidu.aip.contentcensor.AipContentCensor;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.DTO.ArticleDTO;
import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.Tag;
import com.example.plantmarket.Service.ImageService;
import com.example.plantmarket.Service.ServiceImpl.ArticleServiceImpl;
import com.example.plantmarket.Service.ServiceImpl.ImageServiceImpl;
import com.example.plantmarket.Utils.ImageUtil;
import com.example.plantmarket.Utils.JsonUtil;
import com.example.plantmarket.Utils.RedisUtils;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import com.example.plantmarket.Utils.keywordExtractionUtils.KeyWordExtractionUtils;
import com.google.common.primitives.Bytes;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.ibatis.annotations.Param;
//import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/post")
@CrossOrigin(origins = "*")
public class PostController {
    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;
    @Autowired
    ElasticsearchClient elasticsearchClient;
    @Autowired
    AipContentCensor aipContentCensor;
    @Autowired
    ImageServiceImpl imageService;
    @Autowired
    ArticleServiceImpl articleService;
    @Autowired
    RedisUtils redisUtils;

    @PostMapping
    public R handlePostRequest(HttpServletRequest request) {
        try {
            JSONObject params = (JSONObject) request.getAttribute("params");
            String imageId = params.getString("imageId");
            System.out.println("imageId是" + imageId);
            String title = params.getString("title");
            String text = params.getString("text");
            System.out.println("title" + title);
//            System.out.println(ImageUtil.generateImage("http://localhost:9000/"+imageId+".jpg"));
            String userAccount = redisUtils.get(request.getHeader("Authorization"));
            System.out.println("userId是"+userAccount);
            // 处理文本数据
            String id =String.valueOf(snowflakeIdWorker.nextId());
            Article article = articleService.insertArticle(id, imageId, title, text, userAccount);
        }catch (Exception e){
            return R.error("错误"+e);
        }
        // 处理完请求后，返回响应信息
        return R.success("发帖成功");
    }
    @PostMapping(value = "/uploadImage")
    @ResponseBody
    public R uploadImage(HttpServletRequest request) throws IOException {
        String originalRequestBody = readRequestBody(request);
        JSONObject jsonObject= JSON.parseObject(originalRequestBody);
        String image = jsonObject.getString("image");
        System.out.println("原始图像是"+image);
        image=image.substring(23).replaceAll("\\+","%2B").replaceAll("\r\n","");
        System.out.println("新图像是"+image);
        String encode = URLEncoder.encode(image, "utf-8").replaceAll("\\+","%2B").replaceAll("\r\n","");
        // 参数为本地图片文件二进制数组
        byte[] file = encode.getBytes();
        //百度ai审核
//        org.json.JSONObject response = aipContentCensor.imageCensorUserDefined(file, null);
//        System.out.println(response.toString());
//        ImageUtil.generateImage(jsonObject.getString("image"),"D:\\imageRepo\\");
        Map<String,String> map = imageService.storeImage(jsonObject.getString("image"), "D:\\imageRepo\\");
        String id = map.get("id");
//        R<String> res = R.success(String.valueOf(id));
        String imageId = map.get("imageId");
        System.out.println("id是"+id+" "+"imageId是"+imageId);
        R<String> r = R.success("插入图片成功");
        r.add("id",id);
        r.add("imageId",imageId);
        String host = System.getenv("host");
        String imageUrl=host==null?"http://localhost:9000/":host+imageId+".jpg";
        r.add("imageUrl",imageUrl);
        return r;
    }
    private String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }
}
