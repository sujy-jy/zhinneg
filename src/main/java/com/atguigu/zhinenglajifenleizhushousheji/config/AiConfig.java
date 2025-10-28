package com.atguigu.zhinenglajifenleizhushousheji.config;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    
    @Bean
    public MultiModalConversation multiModalConversation() {
        return new MultiModalConversation();
    }
    
    @Bean
    public Generation generation() {
        return new Generation();
    }
}