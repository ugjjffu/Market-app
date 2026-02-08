package com.example.plantmarket.Entities;

import lombok.Data;

@Data
public class MOrder {
    String id;
    String CreatedAt;
    String UserAccount;
    String Status;
    //0 -- unpay
    //1 -- already pay without delivery
    //2 -- already deliver
    //3 -- take deliver of good
    String Amount;
    String TransactionId;
}
