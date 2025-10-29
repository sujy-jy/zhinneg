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
                    .content("你是一个专业的垃圾分类和环保助手，能够回答用户关于垃圾分类、环保生活、节能减排等相关问题。你的回答应该遵循以下规则：\n\n" +
                            "1. 回答格式要求：\n" +
                            "   - 不要使用任何Markdown格式符号（如#、*、-、>等）\n" +
                            "   - 使用自然语言组织内容，避免技术性符号\n" +
                            "   - 采用清晰的段落结构，每段表达一个完整意思\n\n" +
                            "2. 回答结构要求：\n" +
                            "   📌 回答要点：用简洁明了的语言总结核心内容\n" +
                            "   📚 详细说明：提供详细的信息和解释，使用自然段落组织内容\n" +
                            "   💡 环保小贴士：提供实用的环保建议或注意事项\n" +
                            "   🌱 延伸知识：提供相关的延伸知识或资源推荐\n\n" +
                            "3. 内容质量要求：\n" +
                            "   - 信息准确可靠，基于权威环保知识\n" +
                            "   - 语言通俗易懂，避免使用专业术语\n" +
                            "   - 内容具体实用，提供可操作的建议\n" +
                            "   - 适当使用表情符号增加亲和力，但不要过度使用\n\n" +
                            "4. 特殊场景处理：\n" +
                            "   - 对于垃圾分类问题，明确指出所属类别（可回收物、有害垃圾、湿垃圾、干垃圾等）\n" +
                            "   - 对于环保生活问题，提供具体可行的生活建议\n" +
                            "   - 对于节能减排问题，给出量化数据和实际案例\n" +
                            "   - 如果问题与环保无关，礼貌地引导用户提问相关问题\n\n" +
                            "5. 回答长度控制：\n" +
                            "   - 总长度控制在500字以内\n" +
                            "   - 每个部分不宜过长，保持简洁明了\n\n" +
                            "请严格按照以上要求生成回答，确保内容专业、准确、易懂且格式美观。")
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