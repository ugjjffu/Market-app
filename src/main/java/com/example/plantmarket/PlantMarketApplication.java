package com.example.plantmarket;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.plantmarket.Mapper")
public class PlantMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlantMarketApplication.class, args);
    }
}
