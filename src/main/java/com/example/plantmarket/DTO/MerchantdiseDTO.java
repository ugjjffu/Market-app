package com.example.plantmarket.DTO;


import com.example.plantmarket.Entities.Merchantdise;
import com.example.plantmarket.Entities.Store;
import com.example.plantmarket.Entities.Tag;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
@Data
public class MerchantdiseDTO extends Merchantdise {
    @Field("tags")
    private Tag[] Tags;
    String ImageUrl;
    public MerchantdiseDTO(){

    }
    public MerchantdiseDTO(Merchantdise merchantdise, Tag[] tags){
        super(merchantdise);
        this.ImageUrl=System.getenv("host");
        String imageId= String.valueOf(getImageId());
        this.ImageUrl="http://"+(this.ImageUrl==null?"localhost:9000/":this.ImageUrl)+merchantdise.getImageId()+".jpg";
        System.out.println("imageUrl为"+this.ImageUrl);
        this.Tags=tags;
    }
}
