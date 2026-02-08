package com.example.plantmarket.Entities;

import lombok.Data;

@Data
public class MdeductionRecord {
    public MdeductionRecord(){

    }
//    public MdecutionRecord(JSONObject likeRecord){
//        this.id=likeRecord.getString("id");
//        this.UserAccount=likeRecord.getString("user_account");
//        this.BusinessType=likeRecord.getString("business_type");
//        this.BusinessId=likeRecord.getString("business_id");
//        this.CreateAt=likeRecord.getString("create_at");
//    }
    String id;
    String MerchandiseId;
    String UserAccount;
    String Status;
    String CreatedAt;
    String UpdateAt;
}
