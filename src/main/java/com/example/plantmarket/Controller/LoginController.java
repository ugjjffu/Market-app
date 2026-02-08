package com.example.plantmarket.Controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.sql.SqlInjectionUtils;
import com.example.plantmarket.Entities.User;
import com.example.plantmarket.Extension.UserExtension;
import com.example.plantmarket.Service.ServiceImpl.ESserviceImpl;
import com.example.plantmarket.Service.ServiceImpl.UserServiceImpl;
import com.example.plantmarket.Utils.*;
import com.example.plantmarket.Common.R;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/login")
@CrossOrigin(origins = "*")
public class LoginController {
    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;
    @Autowired
    RedisUtils redisUtils;
    @Autowired
    PBKDF2Util pbkdf2Util;
    @Autowired
    UserServiceImpl userService;

    @Autowired
    ESserviceImpl eSservice;

    public static final String UserCachePrefix="UserCachePrefix";

    public static final String REDIS_LOGIN_PREFIX="REDIS_LOGIN_PREFIX";

    private static String PRIVATE_KEY="MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQDd0Db6VlHSLqpGRmT2PgLqg9LRiikifXpTtHdrd+1hJ+3RfgjwZsZ6HrxHoxxHuvDrcdDMQOV4E+Ns/qXQ3nF8WvDM00wZi2HrByS7sI1I3oZFT+DIrFIUesPO67G8/GSrFshrLQmV/Kzr6tOiXTM4GB4jkOL2pdNwZp7jQrkrtW7FWkIT833Vg73M8Q6IMpKJfWgdY3QL3sVoxBu8VuigYybiYUYIgFGhonO5gBeUu4WPoapNMi9A8/HqjLNuBNsKozmAokhg3y5slKL1oVi144L1trYP3Gp7K8R6ujq1bzGNeCdKLq/Wnn1HK97OD3tHcx46UUMg7tGPEuxqyt0XAgMBAAECggEAXLn/UbWmLMxvSEODT2FrDKihCBHO0mlMKxPlXFrdNGFhzNL4X69HR6Pzp6rrVp0yu+pvlAOJKiJ+T4FAxklHfenygl3OkVswSvVIiOHsnkrQLMeQu7M1+PO9SZJEUjHcz50NmahROo9PpqwbXuPBVrDWYJ3gE6YM9w8fWvf4uuktWal9uMPMeTTZnBcOlaAz1ca1hFHxR81yH7tg6QRsTQg4nR6xhUGyuAAaUpKmDBs2HX1SR/X3TbF4XdCeOBKKONaPDWWGSBiXlZtGmLfMRj2RWNH4+TcqGXzLhvAs5gdu1gHooKJOCsU5SRSQ6PJFAMohYi9qdkdm3UDgQZXu0QKBgQDgqelLQKJWctFw1dJluygBwKfA/56M14hAo6hL6JY7rysATjW6N9KumpjloEcMF21wl0D+l1wfwfoqkVQ18E0Uhta9KxyuZSIijOqRSBwBH7O5tlkkZU2irQBsPZIOcAjvi7jzc0urO1c9ApSaSR8P7ATb7t9AOHVmxMhE4vynDwKBgQD8wIZXAHQUb4hBA8i78y+SvNTpcLskbeZteTYU1sIhWL85Ch4fPyRc8LdJZPwnK0CMsuZ2KBywpbfpYukfBnYmL3htYko0Qf9yzmqch/HRVvwW0YqcBIo+48FRMilmBmYEIq/rQkBBn2yzniyO6YIE+THukZfi4SGQDF24j3mpeQKBgC0k11Ugwr4eSkmjHakFh496l/rnIoPol19tw1algPKzSy+/h3pI11PwisKxhzU9y+bw7cV6wq86+jrtgv9nrwVt5t6SOCwu9EH/EO9qjv4G0cWCh70Rgh0rKEeXw66VAqan6903kL/yp6AB0byC7vPzGDLdeAzei3DAIAH/nocvAoGBAJYZn647TrR0J+60WJmFqlLyYV7g28KeoaGRwlRN1awIEEfHgmv8C5RGQBMOLdD1Frh35fV1jNQ7FiU74EXUiIXU2yfan0a5iwKbIyUidrFjfwHuHurYp2EB0ORvbbZxRlReZSrJhW9zRhLFdKDKe7SIaObM/+501IG/Vkksq4vBAoGAKDfUHKFxwfWS53pbjT7sUPj1dqTJaA8AaArmmZIpeJBjsSHv9CqK5ZhRtG3MBeRmzmaTUFrGf7ulXYxTOjsl+xb4XhyLwpwR+zDNlafpEK1Vw0bMAzbNDp1wP/ylFuZk2c4ZSotWXW7ZdU7E4hXPrxfk1zkH2kZZJfDh1DWPqKM=";
    @PostMapping
    @CrossOrigin("https://localhost:13000")
    public R login(HttpServletRequest request) throws Exception {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String userAccount=params.getString("userAccount");
        String password=params.getString("password");
//        //密码解密
//        password=RsaUtil.decryptByPrivateKey(password,RsaUtil.PRIVATE_KEY);
        if(SqlInjectionDetetorUtil.detectSqlInjection(userAccount)||SqlInjectionDetetorUtil.detectSqlInjection(password)){
            return R.error("检测到sql注入,请求被拒绝");
        }
//        System.out.println("登录111111111111111111111");
        User user = userService.getUserByUserAccount(userAccount);
        if(user==null){
            System.out.println("用户未注册");
            return R.error("用户未注册");
        }
//        System.out.println("登录22222222222222222222");
        if(request.getHeader("isEncrypted")!=null&&request.getHeader("isEncrypted").equals("no")){
            if(!password.equals(user.getPassword())){
                return R.error("密码错误111");
            }
        }
        else if(pbkdf2Util.authenticate(password,user.getPassword(),user.getSalt())==false){
            System.out.println("密码错误");
            return R.error("密码错误");
        }
        System.out.println("登录333333333333333333333");
        String userid=user.getId();
        long timestamp=System.currentTimeMillis();
        HashMap map=new HashMap<String,String>();
        map.put("usrAccount",userAccount);
        map.put("timestamp",String.valueOf(timestamp));
        String accessToken = JWTUtils.getToken(map, "access");
        String refreshToken = JWTUtils.getToken(map, "refresh");
        //jwt生成一个token,返回给前端,这个token存redis,用于下次检测,key设置为20分钟,每次操作去redis检查token,顺便续期token时间为20分钟
        redisUtils.setNx(accessToken,userAccount,3, TimeUnit.HOURS);
        redisUtils.setNx(refreshToken,userAccount,3,TimeUnit.DAYS);
        User userInfo = redisUtils.get(UserCachePrefix+userAccount);
        userInfo=userService.getUserByUserAccount(userAccount);
        System.out.println("获取的userInfo是"+userInfo);
        if(userInfo==null) {
//            userInfo = eSservice.getUserByUserAccountSafe(userAccount);
            userInfo=userService.getUserByUserAccount(userAccount);
//            System.out.println("获取的userInfo是"+userInfo);
            redisUtils.set(UserCachePrefix+userAccount,userInfo,3600);
        }
        System.out.println("登录444444444444444444444");
        R r=R.success("登陆成功");
        r.add("ACCESS_TOKEN",accessToken);
        r.add("TOKEN_TIMESTAMP",timestamp);
        r.add("REFRESH_TOKEN",refreshToken);
        r.add("USER_ID",userid);
        r.add("USER_INFO",JSONObject.toJSONString(userInfo));
        return r;
    }
    @PostMapping("/register/send")
    public R send(HttpServletRequest request){
        JSONObject params =(JSONObject) request.getAttribute("params");
        String phoneNumber=params.getString("phoneNumber");
        //生成验证码
        String sixBitRandom = RandomUtil.getSixBitRandom();
        //redis存验证码
        redisUtils.setNx("REGISTER:"+phoneNumber,phoneNumber,5,TimeUnit.MINUTES);
        //阿里云发短信
        //等待阿里云审核...
        return R.success("");
    }
    @PostMapping("/register")
    public R register(HttpServletRequest request) throws NoSuchAlgorithmException, InvalidKeySpecException, IOException {
        JSONObject params =(JSONObject) request.getAttribute("params");
        String phoneNumber=params.getString("phoneNumber");
        String password=params.getString("password");
        String userAccount=params.getString("userAccount");
        String validationCode=params.getString("validationCode");
        //正则匹配sql注入
        if(SqlInjectionDetetorUtil.detectSqlInjection(phoneNumber)||SqlInjectionDetetorUtil.detectSqlInjection(password)||SqlInjectionDetetorUtil.detectSqlInjection(userAccount)){
            System.out.println("检测到sql注入,请求被拒绝");
            return R.error("检测到sql注入,请求被拒绝");
        }
        LambdaQueryWrapper lambdaQueryWrapper=new LambdaQueryWrapper<>();
        //查验证码
        String code = (String) redisUtils.get("REGISTER:" + phoneNumber);
        //用于测试的后台万能码
        code="6666";
        System.out.println("validationCode: "+validationCode+"code: "+code);
        if(code==null){
            System.out.println("验证码过期");
            return R.error("验证码过期,请重新获取");
        }
        if(!validationCode.equals(code)){
            System.out.println("验证码错误");
            return R.error("验证码错误");
        }
        //手机校验,是否注册过 唯一
        if(userService.getUserByPhone(phoneNumber)!=null){
            System.out.println("电话号码注册");
            return R.error("电话号码已被注册");
        }
        //用户名校验,是否注册过 唯一
        if(userService.getUserByUserAccount(userAccount)!=null){
            System.out.println("用户名注册");
            return R.error("该用户名已被注册");
        }
        //插入数据库
        User user=new User();
        //这里先不做分布式处理,默认机器id和数据中心id为1
        user.setId(String.valueOf(snowflakeIdWorker.nextId()));
        user.setUserAccount(userAccount);
        if(!request.getHeader("isEncrypted").equals("no")) {
            String salt= pbkdf2Util.generateSalt();
            String encryptedPassword = pbkdf2Util.getEncryptedPassword(password, salt);
            user.setPassword(encryptedPassword);
            user.setSalt(salt);
        }else{
            user.setPassword(password);
            user.setSalt("null");
        }
        user.setPhoneNumber(phoneNumber);
        userService.insertUser(user);
        return R.success("注册成功");
    }
}
