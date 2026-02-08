package com.example.plantmarket.Utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import jakarta.servlet.http.HttpServletRequest;
import java.io.*;
import java.util.Base64;

public class JsonUtil {
    public static JSONObject getParameters(HttpServletRequest request) throws IOException, IOException {
        BufferedReader streamReader = new BufferedReader(new InputStreamReader(request.getInputStream(), "UTF-8"));
        StringBuilder responseStrBuilder = new StringBuilder();
        String inputStr;
        while ((inputStr = streamReader.readLine()) != null)
            responseStrBuilder.append(inputStr);
        JSONObject jsonObject = JSONObject.parseObject(responseStrBuilder.toString());
        return jsonObject;
    }
    public static boolean convertJsonToImage(String jsonStr, String imagePath) {
        try {
            // 解析JSON字符串
            JSONObject jsonObject = JSON.parseObject(jsonStr);
            // 提取Base64编码的字符串
            String base64Image = jsonObject.getString("base64Data");

            // 去除Base64字符串中的数据URI部分（如果有）
            if (base64Image.startsWith("data:image")) {
                base64Image = base64Image.split(",")[1];
            }

            // 解码Base64字符串
            byte[] imageBytes = Base64.getDecoder().decode(base64Image);

            // 将解码后的字节数据写入文件
            try (OutputStream outputStream = new FileOutputStream(imagePath)) {
                outputStream.write(imageBytes);
                return true; // 转换成功
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false; // 转换失败
    }

}
