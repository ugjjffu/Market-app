package com.example.plantmarket.Service;

import com.example.plantmarket.Entities.MdeductionRecord;

public interface MdeductionRecordService {
    public String insertMdeductionRecordAndDecr(String merchandiseId,String userAccount,Long amount) throws Exception;  //返回id

    public Boolean deleteMdeductionRecord(String id);
}
