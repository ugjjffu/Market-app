package com.example.plantmarket.Rabbitmq;

//暂时放在这,以后迁移到其他节点

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.example.plantmarket.Service.ServiceImpl.MdeductionRecordServiceImpl;
import com.example.plantmarket.Service.ServiceImpl.MerchantdiseServiceImpl;
import com.example.plantmarket.Service.ServiceImpl.OrderServiceImpl;
import com.example.plantmarket.Utils.SnowflakeIdWorker;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Component
public class RabbitMqListener {
    //Listen for a message on a queue called order

    @Autowired
    OrderServiceImpl orderService;
    @Autowired
    SnowflakeIdWorker snowflakeIdWorker;

    @Autowired
    MdeductionRecordServiceImpl mdeductionRecordService;

    @Autowired
    MerchantdiseServiceImpl merchantdiseService;

    @RabbitHandler
    @RabbitListener(queues = "order",ackMode = "MANUAL")
    public void receiveMessage(List<Message> messages, Channel channel) throws IOException {
        for(Message message:messages) {
            try {
                JSONObject jsonObject = JSON.parseObject(new String(message.getBody(), StandardCharsets.UTF_8));
                String merchandiseId = jsonObject.getString("merchandiseId");
                String userAccount = jsonObject.getString("userAccount");
                String amount = jsonObject.getString("amount");
                String orderId = jsonObject.getString("orderId");
                System.out.println("amount是" + amount);
                System.out.println("userAccount是" + userAccount);
                System.out.println("merchandiseId是" + merchandiseId);
                long deliveryTag = message.getMessageProperties().getDeliveryTag();
                //插入订单
                orderService.insertOrder(orderId, amount, userAccount, String.valueOf(snowflakeIdWorker.nextId()));
            }catch (Exception e){
                System.out.println(e);
            }
        }
        for(Message message:messages){
            System.out.println("ack一次");
            channel.basicAck(message.getMessageProperties().getDeliveryTag(),true);
        }
        //canal同步

        //插入订单商品中间表


    }

    //到时候布置到库存节点上
    @RabbitHandler
    @RabbitListener(queues = "stock-queue-1",ackMode = "MANUAL")
    public void handleStockDecr(List<Message> messages, Channel channel) throws IOException {
        for(Message message:messages) {
            try {
                JSONObject jsonObject = JSON.parseObject(new String(message.getBody(), StandardCharsets.UTF_8));
                String merchandiseId = jsonObject.getString("merchandiseId");
                String userAccount = jsonObject.getString("userAccount");
                String amount = jsonObject.getString("amount");
                String orderId = jsonObject.getString("orderId");
                System.out.println("amount是" + amount);
                System.out.println("userAccount是" + userAccount);
                System.out.println("merchandiseId是" + merchandiseId);
                //插本地消息表
                //扣库存,插入扣库存记录,发mq创建订单(这两个放到一个库里,一个事务完成)
                String id = mdeductionRecordService.insertMdeductionRecordAndDecr(merchandiseId, userAccount,Long.valueOf(amount));
                //删本地消息表
            }catch (Exception e){
                System.out.println(e);
            }
        }
        for(Message message:messages){
            System.out.println("ack一次");
            channel.basicAck(message.getMessageProperties().getDeliveryTag(),true);
        }
        //暂时不需要canal同步,只用于对账,可以考虑canal同步备份集群
        //插入订单商品中间表
    }
}
