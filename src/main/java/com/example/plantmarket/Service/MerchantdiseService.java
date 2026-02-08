package com.example.plantmarket.Service;

import com.example.plantmarket.DTO.StoreDTO;
import com.example.plantmarket.Entities.Merchantdise;
import com.example.plantmarket.Entities.Store;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public interface MerchantdiseService {
    Merchantdise insertMerchantdise(String id, String imageId,String merchandiseName,String briefIntroduction,String storeId,String quantity,String price);
    StoreDTO getMerchantdiseById(String storeKey, String userAccount, String storeId) throws IOException;

    Boolean decrQuantity(String merchandiseId, Long quantity) throws Exception;

    public void updateBatch(Map<String, Integer> pageViewMap)throws SQLException;
}
