package com.atguigu.zhinenglajifenleizhushousheji.component;

import com.alibaba.dashscope.audio.asr.recognition.RecognitionParam;
import com.alibaba.dashscope.audio.asr.recognition.RecognitionResult;
import com.alibaba.dashscope.audio.asr.recognition.Recognition;
import com.alibaba.dashscope.audio.asr.recognition.timestamp.Sentence;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.common.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 语音识别组件
 * 使用阿里云DashScope语音识别API
 */
@Component
public class SpeechRecognitionComponent {
    
    private static final Logger log = LoggerFactory.getLogger(SpeechRecognitionComponent.class);
    
    @Value("${aliyun.dashscope.api-key}")
    private String apiKey;
    
    private Recognition recognition;
    
    @PostConstruct
    public void init() {
        // 初始化Recognition实例
        recognition = new Recognition();
        // 设置API Key到系统属性中
        System.setProperty("DASHSCOPE_API_KEY", apiKey);
    }
    
    /**
     * 语音识别方法
     *
     * @param audioData 音频数据字节数组
     * @param format 音频格式 (wav, pcm等)
     * @param sampleRate 音频采样率
     * @return 识别结果文本
     */
    public String recognizeSpeech(byte[] audioData, String format, int sampleRate) {
        try {
            log.info("开始调用DashScope语音识别API");
            
            // 将音频数据写入临时文件
            String tempFilePath = saveAudioToTempFile(audioData);
            
            // 构建语音识别参数
            RecognitionParam param = RecognitionParam.builder()
                    .model("paraformer-realtime-v1")
                    .format(format)
                    .sampleRate(sampleRate)
                    .build();
            
            // 调用语音识别API
            String result = recognition.call(param, new File(tempFilePath));
            
            // 删除临时文件
            deleteTempFile(tempFilePath);
            
            if (result != null) {
                log.info("语音识别成功: {}", result);
                return result;
            } else {
                log.warn("语音识别结果为空");
                return null;
            }
        } catch (ApiException e) {
            log.error("语音识别API错误: {}", e.getMessage(), e);
            Status status = e.getStatus();
            // 检查Status对象中的错误代码
            if (status != null && "NO_VALID_AUDIO_ERROR".equals(status.getCode())) {
                log.warn("音频文件无效或不包含可识别的语音内容，请检查音频文件格式和内容");
                return null;
            }
            // 检查异常消息中是否包含NO_VALID_AUDIO_ERROR
            else if (e.getMessage() != null && e.getMessage().contains("NO_VALID_AUDIO_ERROR")) {
                log.warn("音频文件无效或不包含可识别的语音内容，请检查音频文件格式和内容");
                return null;
            } else {
                throw new RuntimeException("语音识别API错误: " + e.getMessage(), e);
            }
        } catch (Exception e) {
            log.error("语音识别过程中发生未知错误", e);
            throw new RuntimeException("语音识别过程中发生未知错误: " + e.getMessage(), e);
        }
    }
    
    /**
     * 将音频数据保存到临时文件
     *
     * @param audioData 音频数据
     * @return 临时文件路径
     * @throws IOException 文件操作异常
     */
    private String saveAudioToTempFile(byte[] audioData) throws IOException {
        // 创建临时文件
        File tempFile = File.createTempFile("speech_", ".wav");
        String tempFilePath = tempFile.getAbsolutePath();
        
        // 将音频数据写入临时文件
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(audioData);
        }
        
        return tempFilePath;
    }
    
    /**
     * 删除临时文件
     *
     * @param tempFilePath 临时文件路径
     */
    private void deleteTempFile(String tempFilePath) {
        try {
            Files.deleteIfExists(Paths.get(tempFilePath));
        } catch (Exception e) {
            log.warn("删除临时文件失败: {}", tempFilePath, e);
        }
    }
}