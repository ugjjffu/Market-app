package com.example.plantmarket.Service.ServiceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.Entities.MOrder;
import com.example.plantmarket.Mapper.OrderMapper;
import com.example.plantmarket.Service.OrderService;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, MOrder> implements OrderService {
    @Override
    public MOrder insertOrder(String id, String amount, String userAccount, String transactionId) {
        MOrder MOrder =new MOrder();
        MOrder.setId(id);
        MOrder.setAmount(amount);
        MOrder.setUserAccount(userAccount);
        MOrder.setTransactionId(transactionId);
        this.baseMapper.insert(MOrder);
        return MOrder;
    }
}
