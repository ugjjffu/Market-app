package com.example.plantmarket.Entities;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.io.Serializable;

@Data
public class User implements Serializable {
    private String id;
    private String userAccount;
    private String password;
    private String phoneNumber;
    private String identityCard;
    private String mailbox;
    private String gender;
    private String location;
    private String isDanger;
    private String createAt;
    private String updateAt;
    private String salt;
    private String Alia;
    private String AvatorSrc;
    public User(){

    }

    public User(JSONObject user){
        this.id=user.getString("id");
        this.userAccount=user.getString("user_account");
        this.phoneNumber=user.getString("phone_number");
        this.identityCard=user.getString("identity_card");
        this.mailbox=user.getString("mailbox");
        this.gender=user.getString("gender");
        this.location=user.getString("location");
        this.isDanger=user.getString("is_danger");
        this.createAt=user.getString("create_at");
        this.updateAt=user.getString("update_at");
        this.Alia=user.getString("alia");
        this.AvatorSrc=user.getString("avator_src");
    }
}
