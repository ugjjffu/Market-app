package com.example.plantmarket.Service.ServiceImpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.plantmarket.Entities.LikeRecord;
import com.example.plantmarket.Entities.Merchantdise;
import com.example.plantmarket.Mapper.LikeRecordMapper;
import com.example.plantmarket.Mapper.MerchantdiseMapper;
import com.example.plantmarket.Service.LikeRecordService;
import com.example.plantmarket.Service.MerchantdiseService;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

@Service
public class LikeRecordServiceImpl  extends ServiceImpl<LikeRecordMapper, LikeRecord> implements LikeRecordService {
    @Override
    public void insertlikeRecordByBatch(List<String> list) throws SQLException {
        System.out.println(list.size());
        // 获取数据库连接
        Connection conn = null;
        try {
            conn = DriverManager.getConnection("jdbc:mysql://192.168.93.128:3307/plantMarket", "root", "123456");
            conn.setAutoCommit(false); // 关闭自动提交

            // 准备批量更新的SQL语句
            String sql = "INSERT INTO like_record (id,user_account,business_type,business_id) values (?,?,?,?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (String json : list) {
                    JSONObject jsonObject =(JSONObject) JSON.parse(json);
                    // 设置SQL语句的参数
                    ps.setLong(1, Long.valueOf(jsonObject.getString("id")));
                    ps.setString(2, jsonObject.getString("UserAccount"));
                    ps.setString(3, jsonObject.getString("BusinessType"));
                    ps.setLong(4, Long.valueOf(jsonObject.getString("BusinessId")));
                    ps.addBatch(); // 添加到批处理
                    // 每添加一定数量的更新操作后执行批处理
                }
                ps.executeBatch();
                // 最后提交所有更新
                conn.commit();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                conn.rollback(); // 如果出现异常，回滚事务
            }
            throw e;
        }catch (Exception e){
            e.printStackTrace();
        } finally {
            // 关闭数据库连接
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
