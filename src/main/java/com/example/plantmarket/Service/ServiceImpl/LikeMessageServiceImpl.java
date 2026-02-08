package com.example.plantmarket.Service.ServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.Entities.LikeMessage;
import com.example.plantmarket.Entities.LikeRecord;
import com.example.plantmarket.Mapper.LikeMessageMapper;
import com.example.plantmarket.Mapper.LikeRecordMapper;
import com.example.plantmarket.Service.LikeMessageService;
import com.example.plantmarket.Service.LikeRecordService;
import org.springframework.stereotype.Service;

@Service
public class LikeMessageServiceImpl   extends ServiceImpl<LikeMessageMapper, LikeMessage> implements LikeMessageService {
}
