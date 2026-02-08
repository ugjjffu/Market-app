package com.example.plantmarket.Extension;

import com.example.plantmarket.Entities.User;
import lombok.Data;

@Data
public class UserExtension extends User{
    private String validationCode;
}
