package com.example.plantmarket.Service.ServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.Entities.MdeductionRecord;
import com.example.plantmarket.Entities.Merchantdise;
import com.example.plantmarket.Mapper.MdeductionRecordMapper;
import com.example.plantmarket.Mapper.MerchantdiseMapper;
import com.example.plantmarket.Service.MdeductionRecordService;
import com.example.plantmarket.Service.MerchantdiseService;
import com.example.plantmarket.Utils.RabbitMqUtils;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class MdeductionRecordServiceImpl extends ServiceImpl<MdeductionRecordMapper, MdeductionRecord> implements MdeductionRecordService {
    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;
    @Autowired
    MerchantdiseServiceImpl merchantdiseService;
    @Autowired
    RabbitMqUtils rabbitMqUtils;
    @Override
    @Transactional
    public String insertMdeductionRecordAndDecr(String merchandiseId,String userAccount,Long amount) throws Exception {
        String id =String.valueOf(snowflakeIdWorker.nextId());
        MdeductionRecord mdeductionRecord = new MdeductionRecord();
        mdeductionRecord.setId(id);
        mdeductionRecord.setMerchandiseId(merchandiseId);
        mdeductionRecord.setUserAccount(userAccount);
        mdeductionRecord.setStatus("0"); //0未回滚,1回滚
        this.baseMapper.insert(mdeductionRecord);
        merchantdiseService.decrQuantity(merchandiseId,amount);
        String orderId = String.valueOf(snowflakeIdWorker.nextId());
        Map map=new HashMap<String,String>();
        map.put("merchandiseId",merchandiseId);
        map.put("userAccount",userAccount);
        map.put("amount",amount);
        map.put("orderId",orderId);
        rabbitMqUtils.send("order","merchandise.order",map);
        return id;
    }
    public Boolean deleteMdeductionRecord(String id) {
        this.baseMapper.deleteById(id);
        return true;
    }
}
