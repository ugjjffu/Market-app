package com.example.plantmarket.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.plantmarket.Entities.User;

import java.io.IOException;

public interface UserService extends IService<User> {
    public User getUserByUserAccount(String username) throws IOException;
    public User getUserByPhone(String phoneNumber);
    public boolean insertUser(User user);

    public boolean editUser(User user);
}
