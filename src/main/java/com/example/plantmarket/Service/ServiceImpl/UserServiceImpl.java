package com.example.plantmarket.Service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.Entities.User;
import com.example.plantmarket.Mapper.UserMapper;
import com.example.plantmarket.Service.UserService;
import com.example.plantmarket.Utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User > implements UserService{
//    @Autowired
//    ESserviceImpl eSservice;
//    @Autowired
//    RedisUtils redisUtils;

    public static final String UserCachePrefix="UserCachePrefix";
    public User getUserByUserAccount(String userAccount) throws IOException {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUserAccount, userAccount); // 假设我们要通过用户名查询
        // 使用 getOne 查询用户，如果不存在将返回 null
        return this.getOne(queryWrapper);
    }

    @Override
    public User getUserByPhone(String phoneNumber) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhoneNumber, phoneNumber); // 假设我们要通过用户名查询
        // 使用 getOne 查询用户，如果不存在将返回 null
        return this.getOne(queryWrapper);
    }
    @Override
    public boolean insertUser(User user) {
        // 调用mapper的insert方法，插入user实体
        return this.baseMapper.insert(user) > 0;
    }

    @Override
    public boolean editUser(User user){
        try {
            UpdateWrapper<User> updateWrapper = new UpdateWrapper<User>();
            updateWrapper.eq("user_account",user.getUserAccount());
            int update = this.baseMapper.update(user, updateWrapper);
            System.out.println("更新结果"+update);
        }catch (Exception exception){
            exception.printStackTrace();
            return false;
        }
        return true;
    }
}
