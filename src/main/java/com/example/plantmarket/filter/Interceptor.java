package com.example.plantmarket.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.XinHttpServletRequestWrapper;
import com.example.plantmarket.Utils.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.http.HttpRequest;
import org.apache.http.impl.client.RequestWrapper;
//import org.bouncycastle.util.io.TeeInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import java.io.*;
import java.util.Base64;


@Component
public class Interceptor implements HandlerInterceptor {
    @Autowired
    RedisUtils redisUtils;
    private static final String AES_KEY = "1111111111111111";
    private static final String AES_CBC_VI = "1111111111111111";

    //post inteceptor,is mainly used to validate signature and decrypt pay_load
    //it will check timestamp to prevent program from replay attack
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        System.out.println("主要拦截器执行");
//        response.setHeader("Access-Control-Allow-Headers", "*");
        //放过预检请求
        if(request.getMethod().toUpperCase().equals("OPTIONS")){
//            System.out.println("检测到option返回");
            return true;
        }
        String encryptedSign=request.getHeader("isEncrypted");
        if(encryptedSign!=null&&encryptedSign.equals("no")){
            String originalRequestBody = readRequestBody(request);
            JSONObject jsonObject= JSON.parseObject(originalRequestBody);
            JSONObject decryptedJsonObject=JSON.parseObject(jsonObject.getString("encryptionFields"));
            request.setAttribute("params",decryptedJsonObject);
            return  true;
        }
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            // 读取原始请求体
            String originalRequestBody = readRequestBody(request);
            JSONObject jsonObject= JSON.parseObject(originalRequestBody);;
//            System.out.println("jsonGetStr"+jsonObject.getString("encryptionFields"));
////        //RSA解密报文 废除,效率低
//          String decryptedJson = SegementedRsaUtils.decryptByPrivateKey(jsonObject.getString("encryptionFields"), RsaUtil.PRIVATE_KEY);
            String decryptedJson = AESUtils.Decrypt(jsonObject.getString("encryptionFields"),AES_KEY,AES_CBC_VI);
            System.out.println("de"+decryptedJson);
            JSONObject decryptedJsonObject=JSON.parseObject(decryptedJson);
            request.setAttribute("params",decryptedJsonObject);
//            System.out.println("requestUrl是"+request.getRequestURL());
            //解密signature
            String signature = request.getHeader("signature");

//            System.out.println("后端接收到的签名是"+signature);
            String origin = decryptedJson;
//            System.out.println("原始"+decryptedJson);
            //公钥验签(解密)
            Base64.Decoder decoder = Base64.getDecoder();
            RsaUtil.verify(origin.getBytes(),decoder.decode(signature),decoder.decode(RsaUtil.PUBLIC_KEY),"RSA2");
            // 如果签名有效，继续执行请求处理
            //时间戳检验
            String timestamp = decryptedJsonObject.getString("timestamp");
            // 检查 timestamp 参数是否为空
            if (timestamp == null || timestamp.isEmpty()) {
//                System.out.println("timestamp为空");
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Timestamp parameter is missing.");
                return false;
            }
            long requestTimestamp = Long.parseLong(timestamp);
            long currentTimeMillis = System.currentTimeMillis()/1000;
            long timeDifferenceMillis = currentTimeMillis - requestTimestamp;
            // 判断时间差是否大于 30 秒
            if (timeDifferenceMillis > 30) {
//                System.out.println("超时");
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "The timestamp is too old. The request must be within a 60-second window.");
            }
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 请求处理完成后的操作（如果有）
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求完成后的清理操作（如果有）
    }
    private void responseTokenError(HttpServletResponse response, String message) throws IOException {
        // 设置状态码为 401
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // 设置内容类型为 JSON（或其他适当的格式）
        response.setContentType("application/json");
        // 发送错误消息
        response.getWriter().write("{\"error\": \"" + message + "\"}");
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
//    public String readRequestBody(HttpServletRequest request) throws IOException {
//        StringBuilder sb = new StringBuilder();
//        ByteArrayOutputStream output = new ByteArrayOutputStream();
//        XinHttpServletRequestWrapper servletRequestWrapper = new XinHttpServletRequestWrapper(request);
//        try (InputStream inputStream = servletRequestWrapper.getInputStream();
//             TeeInputStream teeInputStream = new TeeInputStream(inputStream, output);
//             BufferedReader reader = new BufferedReader(new InputStreamReader(teeInputStream))) {
//        String line;
//        while ((line = reader.readLine()) != null) {
//            sb.append(line).append("\n");
//        }
//    }

    // 将读取的数据转换为字符串
//    return sb.toString();
//}
}
