package com.example.plantmarket.Entities;

import lombok.Data;

import java.io.Serializable;

@Data
public class Tag implements Serializable {
    private String name;
    public Tag(){}
    public Tag(String name) {
        this.name = name;
    }
}
