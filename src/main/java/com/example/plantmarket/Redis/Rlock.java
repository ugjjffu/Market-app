package com.example.plantmarket.Redis;

import lombok.Data;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Data
public class Rlock {
    long time;
    ScheduledFuture<?> scheduledFuture;
}
