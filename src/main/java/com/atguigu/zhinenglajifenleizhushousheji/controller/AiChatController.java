package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.AiChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * AI聊天控制器
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class AiChatController {
    
    private static final Logger log = LoggerFactory.getLogger(AiChatController.class);
    
    @Autowired
    private AiChatService aiChatService;
    
    /**
     * 处理用户问题
     * 
     * @param request 包含问题和用户ID的请求体
     * @return AI回答
     */
    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody Map<String, String> request) {
        try {
            String question = request.get("question");
            String userId = request.getOrDefault("userId", "anonymous");
            
            log.info("用户 {} 提问: {}", userId, question);
            
            String answer = aiChatService.getAnswer(question, userId);
            
            log.info("AI回答内容长度: {}", answer != null ? answer.length() : 0);
            
            // 修改返回结构，直接返回answer字段而不是嵌套在data中
            Map<String, Object> response = new HashMap<>();
            response.put("answer", answer);
            response.put("success", true);
            
            log.info("返回给前端的响应: {}", response);
            
            return response;
        } catch (Exception e) {
            log.error("处理用户问题失败", e);
            
            // 修改错误返回结构，保持一致性
            Map<String, Object> response = new HashMap<>();
            response.put("answer", "抱歉，我暂时无法回答您的问题，请稍后重试。");
            response.put("success", false);
            
            return response;
        }
    }
}