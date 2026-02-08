package com.example.plantmarket.Entities;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class LikeRecord {
    LikeRecord(){

    }
    public LikeRecord(JSONObject likeRecord){
        this.id=likeRecord.getString("id");
        this.UserAccount=likeRecord.getString("user_account");
        this.BusinessType=likeRecord.getString("business_type");
        this.BusinessId=likeRecord.getString("business_id");
        this.CreateAt=likeRecord.getString("create_at");
    }
    String id;
    String UserAccount;
    String BusinessType;
    String BusinessId;
    String CreateAt;
}
