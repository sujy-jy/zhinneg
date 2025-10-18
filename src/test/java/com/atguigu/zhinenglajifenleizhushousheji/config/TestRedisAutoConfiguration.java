package com.atguigu.zhinenglajifenleizhushousheji.config;

import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

@Configuration
@Import({TestRedisConfig.class}) // 只导入我们的测试配置，不导入RedisAutoConfiguration
public class TestRedisAutoConfiguration {
}