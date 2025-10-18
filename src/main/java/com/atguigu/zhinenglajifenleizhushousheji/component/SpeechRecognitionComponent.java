package com.atguigu.zhinenglajifenleizhushousheji.component;

import com.atguigu.zhinenglajifenleizhushousheji.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Base64;

/**
 * 语音识别组件
 * 集成阿里云百炼语音识别API
 */
@Component
public class SpeechRecognitionComponent {
    
    private static final Logger log = LoggerFactory.getLogger(SpeechRecognitionComponent.class);
    
    @Value("${aliyun.dashscope.api-key}")
    private String apiKey;
    
    /**
     * 语音识别方法
     *
     * @param speechData 语音数据(Base64编码)
     * @return 识别后的文本
     */
    public String recognizeSpeech(String speechData) {
        try {
            // 解码语音数据
            byte[] audioBytes = Base64.getDecoder().decode(speechData);
            
            // 调用阿里云百炼语音识别API
            // 这里需要根据阿里云百炼语音API的具体接口进行实现
            // 参考文档: https://help.aliyun.com/document_detail/412350.html
            
            // 示例返回，实际应调用API获得结果
            log.info("使用阿里云百炼API进行语音识别，API Key: {}", apiKey);
            return "塑料瓶"; // 示例识别结果
        } catch (Exception e) {
            log.error("语音识别失败", e);
            throw new BusinessException("语音识别失败: " + e.getMessage());
        }
    }
}