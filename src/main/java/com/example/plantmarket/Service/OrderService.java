package com.example.plantmarket.Service;

import com.example.plantmarket.Entities.MOrder;

public interface OrderService{
    MOrder insertOrder(String id, String amount, String userAccount, String transactionId);
}
