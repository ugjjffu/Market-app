package com.example.plantmarket.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.plantmarket.Entities.User;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
