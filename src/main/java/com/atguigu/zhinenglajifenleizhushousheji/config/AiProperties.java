package com.atguigu.zhinenglajifenleizhushousheji.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "aliyun.dashscope")
public class AiProperties {
    
    private String apiKey;
    
    private ImageProperties image = new ImageProperties();
    private EmbeddingProperties embedding = new EmbeddingProperties();
    private SpeechProperties speech = new SpeechProperties();
    
    @Data
    public static class ImageProperties {
        private String model;
        private Double confidenceThreshold;
        private Integer maxResults;
    }
    
    @Data
    public static class EmbeddingProperties {
        private String model;
        private Integer vectorDim;
    }
    
    @Data
    public static class SpeechProperties {
        private BaiduSpeechProperties baidu = new BaiduSpeechProperties();
    }
    
    @Data
    public static class BaiduSpeechProperties {
        private String appId;
        private String apiKey;
        private String secretKey;
    }
}