package com.example.plantmarket.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Utils.JWTUtils;
import com.example.plantmarket.Utils.RedisUtils;
import com.example.plantmarket.Utils.RsaUtil;
import com.example.plantmarket.Utils.ShaUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import java.io.BufferedReader;
import java.io.IOException;

@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Autowired
    RedisUtils redisUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //放过预检请求
        System.out.println("token拦截器执行");
        System.out.println("url为"+request.getRequestURL());
        if(request.getMethod().toUpperCase().equals("OPTIONS")){
            return true;
        }
        //如果不是登录页面,检查token
        String token = request.getHeader("Authorization");
        //检验token是否存在
        if (token == null) {
            responseTokenError(response, "Token is missing");
            return false;
        }
        // 验证 Token
        try {
            JWTUtils.verify(token);
        } catch (Exception e) {
            responseTokenError(response, "Token verification failed.");
            return false;
        }
        if (redisUtils.get(token) == null) {
            responseTokenError(response, "Token is expired.");
            return false;
        }
        System.out.println("通过token检验");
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
}