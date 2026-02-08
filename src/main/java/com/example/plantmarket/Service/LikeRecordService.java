package com.example.plantmarket.Service;

import java.sql.SQLException;
import java.util.List;

public interface LikeRecordService {
    public void insertlikeRecordByBatch(List<String> likeRecordList) throws SQLException;
}
