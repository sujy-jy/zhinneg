package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Service
public class AiChatService {
    
    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);
    
    @Value("${aliyun.dashscope.api-key}")
    private String apiKey;
    
    private Generation generation;
    
    @PostConstruct
    public void init() {
        generation = new Generation();
        // API密钥将在调用时通过参数传递
    }
    
    /**
     * 获取AI回答
     * 
     * @param question 用户问题
     * @param userId 用户ID
     * @return AI回答
     */
    public String getAnswer(String question, String userId) {
        try {
            log.info("开始调用DashScope问答API，问题: {}", question);
            
            // 构建消息上下文
            List<Message> messages = new ArrayList<>();
            
            // 系统提示
            Message systemMessage = Message.builder()
                    .role(Role.SYSTEM.getValue())
                    .content("你是一个专业的垃圾分类和环保助手，能够回答用户关于垃圾分类、环保生活、节能减排等相关问题。请以结构化、清晰美观的方式回答问题，使用以下格式：\n\n" +
                            "## 📌 回答要点\n" +
                            "简明扼要地总结回答的核心内容\n\n" +
                            "## 📚 详细说明\n" +
                            "提供详细的信息和解释，使用项目符号或编号列表来组织内容\n\n" +
                            "## 💡 环保小贴士\n" +
                            "提供相关的环保建议或注意事项\n\n" +
                            "## 🌱 延伸知识\n" +
                            "提供相关的延伸知识或资源推荐\n\n" +
                            "请使用表情符号和清晰的标题来美化回答，使其更加生动有趣。回答应简洁明了，具有实用性。")
                    .build();
            messages.add(systemMessage);
            
            // 用户问题
            Message userMessage = Message.builder()
                    .role(Role.USER.getValue())
                    .content(question)
                    .build();
            messages.add(userMessage);
            
            // 构建生成参数
            GenerationParam param = GenerationParam.builder()
                    .model("qwen-plus")
                    .messages(messages)
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .apiKey(apiKey) // 在参数中直接传递API密钥
                    .build();
            
            // 调用API
            GenerationResult result = generation.call(param);
            
            // 解析结果
            if (result.getOutput() != null && result.getOutput().getChoices() != null
                && !result.getOutput().getChoices().isEmpty()) {
                String answer = result.getOutput().getChoices().get(0).getMessage().getContent();
                log.info("DashScope API调用成功，回答长度: {}", answer.length());
                return answer;
            } else {
                log.warn("DashScope API返回结果为空");
                return "抱歉，我暂时无法回答您的问题，请稍后重试。";
            }
        } catch (ApiException | NoApiKeyException e) {
            log.error("DashScope API调用失败", e);
            return "抱歉，我暂时无法回答您的问题，请稍后重试。";
        } catch (Exception e) {
            log.error("问答过程中发生未知错误", e);
            return "抱歉，我暂时无法回答您的问题，请稍后重试。";
        }
    }
}