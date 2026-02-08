package com.example.plantmarket.Entities;

import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.io.Serializable;
@Data
public class Store implements Serializable {
    String id;
    String MerchantAccount;
    String StoreBriefIntroduction;
    String StoreTitle;
    @Field("createdAt")
    String CreatedAt;
    String ImageId;
    public Store(){

    }
    public Store(Store store){
        this.id=store.getId();
        this.MerchantAccount=store.getMerchantAccount();
        this.StoreBriefIntroduction=store.getStoreBriefIntroduction();
        this.StoreTitle=store.getStoreTitle();
        this.CreatedAt=store.getCreatedAt();
        this.ImageId=store.getImageId();
    }
}
