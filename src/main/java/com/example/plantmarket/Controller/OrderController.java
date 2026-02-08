package com.example.plantmarket.Controller;

import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Common.R;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
@CrossOrigin(origins = "*")
public class OrderController {
    @RequestMapping("/isOrderCreated")
    @PostMapping
    public R isOrderCreated(HttpServletRequest request, HttpServletResponse response) {
        JSONObject params = (JSONObject) request.getAttribute("params");
        String storeId = params.getString("orderId");

        response.setStatus(404);
        return R.success("a");
    }
}
