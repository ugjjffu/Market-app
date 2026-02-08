package com.example.plantmarket.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.LikeRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LikeRecordMapper extends BaseMapper<LikeRecord> {
}
