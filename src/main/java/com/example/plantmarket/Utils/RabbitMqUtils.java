package com.example.plantmarket.Utils;

import com.alibaba.fastjson.JSONObject;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RabbitMqUtils {
    @Autowired
    RabbitTemplate rabbitTemplate;
    public void send(String exchange, String routingKey, Map map) {
        JSONObject jsonObject=new JSONObject(map);
        String message = jsonObject.toJSONString();
        Message build = MessageBuilder.withBody(message.getBytes()).build();
        rabbitTemplate.convertAndSend(exchange,routingKey,build);
        return ;
    }
}
