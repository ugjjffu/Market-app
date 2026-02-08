package com.example.plantmarket.Utils;

import com.google.cloud.vision.v1.*;
import com.google.gson.Gson;
import com.google.protobuf.ByteString;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ImgCaptionUtils {
    public  String apiKey="sk-AMxMxauWn9zsrBq6zJthCEdvMypdWqc59AzxqnJJlBH4Pzmz";

    private static final String API_URL = "https://api.moonshot.cn/v1"; // 替换为实际 API 地址
    private static final String API_KEY = "your-api-key"; // 替换为你的 API Key
    public static String getImageDescription(String imageUrl) throws IOException {
        // 初始化 Google Cloud Vision API 客户端
        try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
            // 读取图片文件
            ByteString imageBytes = ByteString.readFrom(new FileInputStream(imageUrl));

            // 创建图片对象
            Image image = Image.newBuilder().setContent(imageBytes).build();

            // 设置图片注释请求参数
            AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                    .addFeatures(Feature.newBuilder().setType(Feature.Type.LABEL_DETECTION))
                    .setImage(image)
                    .build();

            // 发送请求并获取响应
            BatchAnnotateImagesResponse response = vision.batchAnnotateImages(Collections.singletonList(request));
            List<AnnotateImageResponse> responses = response.getResponsesList();

            // 解析响应结果
            StringBuilder description = new StringBuilder();
            for (AnnotateImageResponse res : responses) {
                if (res.hasError()) {
                    System.out.println("Error: " + res.getError().getMessage());
                    return null;
                }

                for (EntityAnnotation annotation : res.getLabelAnnotationsList()) {
                    description.append(annotation.getDescription()).append(",");
                }
            }
            return description.toString();
        }
    }

    public static void main(String[] args) {
        String imageUrl = "D:\\personalWebsite\\my-next-ts-app\\public\\bz\\1.jpg"; // 替换为你的图片路径

        try {
            String description = getImageDescription(imageUrl);
            System.out.println("Image Description: " + description);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static String fetchCaption(String[] args) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(API_URL);

            // 设置请求头
            httpPost.addHeader("Content-Type", "application/json");
            httpPost.addHeader("Authorization", "Bearer " + API_KEY);

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "moonshot-v1-8k");
            requestBody.put("messages", new Object[]{new Object[]{ "role", "user", "content", "这个图片的描述是什么" }});
            String jsonBody = new Gson().toJson(requestBody);

            // 设置请求体
            StringEntity entity = new StringEntity(jsonBody);
            httpPost.setEntity(entity);

            // 执行请求
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String responseBody = EntityUtils.toString(response.getEntity());
                System.out.println("Response from Kimi API: " + responseBody);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}

