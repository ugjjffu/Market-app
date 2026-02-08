package com.example.plantmarket.Entities;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class Comment {
    String id;
    String RootId;
    String ParentId;
    String ContentText;
    String ContentCencered;
    String ImgIds;
    String ImgUrls;
    String CommentType;
    String RiskFlag;
    String ReplyUsername;

    String UserName;

    String UserAvatorSrc;

    String LikeCount;

    String createdTime;
    public Comment(){

    }

    public Comment(JSONObject comment){
        this.id=comment.getString("id");
        this.RootId= comment.getString("root_id");
        this.ParentId= comment.getString("parent_id");
        this.ContentText=comment.getString("content_text");
        this.ImgIds=comment.getString("img_ids");
        this.ImgUrls=comment.getString("img+url");
        this.CommentType=comment.getString("comment_type");
        this.RiskFlag=comment.getString("risk_flag");
        this.ReplyUsername=comment.getString("reply_username");
        this.UserName=comment.getString("user_name");
        this.UserAvatorSrc=comment.getString("user_avator_src");
        this.LikeCount=comment.getString("like_count");
        this.createdTime=comment.getString("created_time");
    }
}
