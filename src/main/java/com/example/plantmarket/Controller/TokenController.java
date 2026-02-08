package com.example.plantmarket.Controller;

import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.Utils.JWTUtils;
import com.example.plantmarket.Utils.RedisUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/token")
@CrossOrigin(origins = "*")
public class TokenController {
    @Autowired
    RedisUtils redisUtils;
    @PostMapping("/refreshToken")
    @ResponseBody
    public R refreshToken(HttpServletRequest request, HttpServletResponse response) {
        System.out.println("refreshToken执行");
        JSONObject params =(JSONObject) request.getAttribute("params");
        String refreshToken=(String)params.get("Authorization");
        String username=(String)params.get("username");
        if(refreshToken==null||username==null||redisUtils.get(refreshToken)==null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return R.errorWithCode("token过期",401);
        }
        HashMap<String,String> hashMap=new HashMap();
        hashMap.put("username",username);
        String accessToken = JWTUtils.getToken(hashMap, "access");
        redisUtils.setNx(accessToken,username,3, TimeUnit.HOURS);
        R<String> r = R.success("刷新成功");
        r.add("ACCESS_TOKEN",accessToken);
        return r;
    }
}
