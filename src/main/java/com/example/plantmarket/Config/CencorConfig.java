package com.example.plantmarket.Config;
import com.baidu.aip.contentcensor.AipContentCensor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CencorConfig {
    public static final String APP_ID = "97863280";
    public static final String API_KEY = "n6aliM6rU10EYCvwILh6xueg";
    public static final String SECRET_KEY = "CagVsgjKe5CuKZLQiqdAsTbUI9aiIPpS";
    @Bean
    public AipContentCensor aipContentCensor(){
        // 初始化一个AipContentCensor
        AipContentCensor client = new AipContentCensor(APP_ID, API_KEY, SECRET_KEY);
        // 可选：设置网络连接参数
        client.setConnectionTimeoutInMillis(2000);
        client.setSocketTimeoutInMillis(60000);
        return client;
    }
}
