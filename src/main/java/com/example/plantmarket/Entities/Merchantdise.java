package com.example.plantmarket.Entities;

import com.alibaba.fastjson.JSONObject;
import jakarta.persistence.Table;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

//import javax.persistence.Column;
import java.io.Serializable;

@Data
@Table(name="merchantdise")
public class Merchantdise implements Serializable {
    String id;
    String StoreId;
    String BriefIntroduction;
    String MerchandiseName;
    String Quantity;

    String Price;
    @Field("createdAt")
    String CreatedAt;
    String ImageId;
    String IsHot;
    String PageView;

    String LikeCount;
    public Merchantdise(){

    }
    public Merchantdise(Merchantdise merchantdise){
        this.id=merchantdise.getId();
        this.StoreId=merchantdise.getStoreId();
        this.BriefIntroduction=merchantdise.getBriefIntroduction();
        this.MerchandiseName=merchantdise.getMerchandiseName();
        this.CreatedAt=merchantdise.getCreatedAt();
        this.ImageId=merchantdise.getImageId();
        this.Quantity=merchantdise.getQuantity();
        this.Price=merchantdise.getPrice();
        this.IsHot=merchantdise.getIsHot();
        this.PageView=merchantdise.getPageView();
        this.LikeCount=merchantdise.getLikeCount();
    }
    public Merchantdise(JSONObject merchantdise){
        this.id=merchantdise.getString("id");
        this.StoreId=merchantdise.getString("store_id");
        this.BriefIntroduction=merchantdise.getString("brief_introduction");
        this.MerchandiseName=merchantdise.getString("merchandise_name");
        this.CreatedAt=merchantdise.getString("create_at");
        this.ImageId=merchantdise.getString("image_id");
        this.Quantity=merchantdise.getString("quantity");
        this.Price=merchantdise.getString("price");
        this.IsHot=merchantdise.getString("is_hot");
        this.PageView=merchantdise.getString("page_view");
        this.LikeCount=merchantdise.getString("like_count");
    }
}
