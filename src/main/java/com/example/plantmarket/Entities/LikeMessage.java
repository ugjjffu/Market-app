package com.example.plantmarket.Entities;

import lombok.Data;

@Data
public class LikeMessage {
    String id;
    String RecordId;
    String UserAccount;
    String BusinessType;
    String BusinessId;
    String CreateAt;
}
