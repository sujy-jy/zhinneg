package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.component.SpeechRecognitionComponent;
import com.atguigu.zhinenglajifenleizhushousheji.service.GarbageRecognitionService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 语音识别控制器
 */
@RestController
@RequestMapping("/api/speech")
@CrossOrigin
public class SpeechRecognitionController {
    
    private static final Logger log = LoggerFactory.getLogger(SpeechRecognitionController.class);
    
    @Autowired
    private SpeechRecognitionComponent speechRecognitionComponent;
    
    @Autowired
    private GarbageRecognitionService garbageRecognitionService;
    
    @Value("${aliyun.dashscope.speech.format:wav}")
    private String defaultFormat;
    
    @Value("${aliyun.dashscope.speech.sample-rate:16000}")
    private int defaultSampleRate;
    
    /**
     * 上传音频文件进行语音识别和垃圾分类查询
     *
     * @param audioFile 音频文件
     * @param userId    用户ID
     * @return 识别结果和垃圾分类信息
     */
    @PostMapping("/recognize")
    public GarbageRecognitionVO recognizeSpeech(@RequestParam("audioFile") MultipartFile audioFile,
                                                @RequestParam(value = "userId", defaultValue = "anonymous") String userId) {
        log.info("收到语音识别请求，用户ID: {}", userId);
        try {
            // 将音频文件转换为字节数组
            byte[] audioData = audioFile.getBytes();
            
            // 调用语音识别组件进行语音识别
            String recognizedText = speechRecognitionComponent.recognizeSpeech(audioData, defaultFormat, defaultSampleRate);
            
            if (recognizedText == null || recognizedText.isEmpty()) {
                log.warn("语音识别失败或结果为空");
                GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
                errorResult.setSuccess(false);
                errorResult.setErrorMsg("语音识别失败或未识别到有效内容");
                return errorResult;
            }
            
            log.info("语音识别结果: {}", recognizedText);
            
            // 从识别结果中提取垃圾名称
            String garbageName = extractGarbageName(recognizedText);
            
            if (garbageName == null || garbageName.isEmpty()) {
                log.warn("未能从语音识别结果中提取垃圾名称: {}", recognizedText);
                GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
                errorResult.setSuccess(false);
                errorResult.setErrorMsg("未能识别出有效的垃圾名称，请重新描述");
                return errorResult;
            }
            
            log.info("提取到的垃圾名称: {}", garbageName);
            
            // 调用垃圾识别服务获取垃圾分类信息
            GarbageRecognitionVO result = garbageRecognitionService.getGarbageInfoByName(garbageName, userId);
            
            log.info("语音识别请求处理完成，结果: {}", result.getSuccess() ? "成功" : "失败");
            if (!result.getSuccess()) {
                log.error("垃圾信息查询失败: {}", result.getErrorMsg());
            }
            
            return result;
        } catch (IOException e) {
            log.error("音频文件处理失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("音频文件处理失败: " + e.getMessage());
            return errorResult;
        } catch (RuntimeException e) {
            log.error("语音识别运行时错误", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg(e.getMessage());
            return errorResult;
        } catch (Exception e) {
            log.error("语音识别失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("语音识别失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 从语音识别结果中提取垃圾名称
     *
     * @param recognizedText 语音识别结果文本
     * @return 垃圾名称
     */
    private String extractGarbageName(String recognizedText) {
        // 简单实现：通过关键词提取垃圾名称
        // 实际应用中可能需要更复杂的自然语言处理
        
        // 移除常见的开头语句
        recognizedText = recognizedText.replaceAll("^(请问|我想问|我要问|请告诉我|告诉我|请问一下|我想知道|我要知道)\\s*", "");
        
        // 移除常见的结尾语句
        recognizedText = recognizedText.replaceAll("\\s*(是|是什么|是什么垃圾|属于什么垃圾|怎么分类|怎么处理|的垃圾|的分类|的处理方法)$", "");
        
        // 如果文本中包含"的"，提取"的"之后的内容
        int deIndex = recognizedText.indexOf("的");
        if (deIndex > 0 && deIndex < recognizedText.length() - 1) {
            recognizedText = recognizedText.substring(0, deIndex);
        }
        
        // 清理空白字符
        recognizedText = recognizedText.trim();
        
        return recognizedText.isEmpty() ? null : recognizedText;
    }
}