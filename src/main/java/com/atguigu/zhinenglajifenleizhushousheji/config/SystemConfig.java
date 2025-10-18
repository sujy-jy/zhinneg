package com.atguigu.zhinenglajifenleizhushousheji.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "garbage")
public class SystemConfig {
    
    private RecognitionConfig recognition = new RecognitionConfig();
    private ScienceConfig science = new ScienceConfig();
    
    @Data
    public static class RecognitionConfig {
        private long imageMaxSize;
    }
    
    @Data
    public static class ScienceConfig {
        private String regionDefault;
        private String dailyPushTime;
    }
}