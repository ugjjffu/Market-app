package com.example.plantmarket.DTO;

import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.Store;
import com.example.plantmarket.Entities.Tag;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
@Data
public class StoreDTO extends Store {
    @Field("tags")
    private Tag[] Tags;
    String ImageUrl;
    public StoreDTO(){

    }
    public StoreDTO(Store store, Tag[] tags){
        super(store);
        this.ImageUrl=System.getenv("host");
        String imageId= String.valueOf(getImageId());
        this.ImageUrl="http://"+(this.ImageUrl==null?"localhost:9000/":this.ImageUrl)+store.getImageId()+".jpg";
        System.out.println("imageUrl为"+this.ImageUrl);
        this.Tags=tags;
    }
}
