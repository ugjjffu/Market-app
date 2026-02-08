package com.example.plantmarket.Controller;

import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.R;
import com.example.plantmarket.Entities.User;
import com.example.plantmarket.Service.ServiceImpl.ESserviceImpl;
import com.example.plantmarket.Service.ServiceImpl.UserServiceImpl;
import com.example.plantmarket.Utils.RedisUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    RedisUtils redisUtils;

    @Autowired
    UserServiceImpl userService;

    @Autowired
    ESserviceImpl eSservice;

    public static final String UserCachePrefix="UserCachePrefix";
    @PostMapping("/getUserInfo")
    @ResponseBody
    public R getUserInfo(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String token = request.getHeader("Authorization");
        String userAccount =(String) redisUtils.get(token);
        User user = redisUtils.get(UserCachePrefix+userAccount);
        if(user==null) {
            user = eSservice.getUserByUserAccount(userAccount);
            redisUtils.set(UserCachePrefix+userAccount,user,3600);
        }
        R r=R.success("查询成功");
        r.add("identity_card",user.getIdentityCard()==null?"未填写":user.getIdentityCard());
        r.add("mailbox",user.getMailbox()==null?"xxxxxxxxx@xxx.com":user.getMailbox());
        r.add("gender",user.getGender()==null?"未填写":user.getGender());
        r.add("homeland",user.getLocation()==null?"未知属地":user.getLocation());
        r.add("alia",user.getAlia()==null?"匿名用户":user.getAlia());
        return r;
    }

    @PostMapping("/editUserInfo")
    @ResponseBody
    public R editUserInfo(HttpServletRequest request, HttpServletResponse response) {
        String token = request.getHeader("Authorization");
        String userAccount =(String) redisUtils.get(token);
        JSONObject params = (JSONObject) request.getAttribute("params");
        User user=new User();
        user.setIdentityCard(params.getString("identity_card"));
        user.setMailbox(params.getString("mailbox"));
        user.setGender(params.getString("gender"));
        user.setLocation(params.getString("location"));
        user.setAlia(params.getString("alia"));
        user.setUserAccount(userAccount);
        String host = System.getenv("host")==null?"localhost:9000/":System.getenv("host");
        user.setAvatorSrc("http://"+host+params.getString("imageId")+".jpg");
        System.out.println("身份证"+user.getIdentityCard());
        System.out.println("邮箱"+user.getMailbox());
        System.out.println("性别"+user.getGender());
        System.out.println("籍贯"+user.getLocation());
        userService.editUser(user);
        return R.success("用户信息修改成功");
    }
}
