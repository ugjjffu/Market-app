package com.example.plantmarket.Service;

import com.example.plantmarket.DTO.StoreDTO;
import com.example.plantmarket.Entities.Article;
import com.example.plantmarket.Entities.Store;

import java.io.IOException;
import java.util.List;

public interface StoreService {
    Store insertStore(String id, String imageId, String storeTitle, String briefIntroduction, String merchantAccount);
    StoreDTO getStoreById(String storeKey, String userAccount, String storeId) throws IOException;
    List<StoreDTO> getStoresByUserId(String userAccount) throws IOException;
}
