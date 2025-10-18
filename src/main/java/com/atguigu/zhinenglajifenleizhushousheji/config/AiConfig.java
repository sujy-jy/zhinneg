package com.atguigu.zhinenglajifenleizhushousheji.config;

import com.atguigu.zhinenglajifenleizhushousheji.ai.AiModel;
import com.atguigu.zhinenglajifenleizhushousheji.ai.DashScopeImageModel;
import com.atguigu.zhinenglajifenleizhushousheji.ai.SimpleAiModel;
import com.atguigu.zhinenglajifenleizhushousheji.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    
    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);
    
    @Autowired
    private AiProperties aiProperties;
    
    // 1. 图像识别客户端Bean - 使用阿里云百炼平台
    @Bean
    public AiModel imageModel() {
        String apiKey = aiProperties.getApiKey();
        log.info("图像识别模型配置，API Key状态: {}", (apiKey != null && !apiKey.isEmpty() ? "已配置" : "未配置"));
        
        if (apiKey != null && !apiKey.isEmpty()) {
            return new DashScopeImageModel();
        } else {
            // 默认使用简单模型（占位符）
            log.warn("未配置有效的AI图像识别服务，使用占位符模型");
            return new SimpleAiModel();
        }
    }
    
    // 2. 文本Embedding客户端Bean
    @Bean
    public AiModel embeddingModel() {
        // 在实际应用中，这里应该配置真实的文本嵌入服务
        log.info("文本Embedding模型配置: {}", aiProperties.getEmbedding().getModel());
        return new SimpleAiModel(); // 实际实现需要根据具体服务进行配置
    }
}