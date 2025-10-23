package com.atguigu.zhinenglajifenleizhushousheji.ai;

import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.utils.JsonUtils;
import com.atguigu.zhinenglajifenleizhushousheji.config.AiProperties;
import com.atguigu.zhinenglajifenleizhushousheji.exception.BusinessException;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 阿里云百炼平台图像识别模型实现
 */
@Component
public class DashScopeImageModel implements AiModel {
    
    private static final Logger log = LoggerFactory.getLogger(DashScopeImageModel.class);
    
    @Autowired
    private AiProperties aiProperties;
    
    private MultiModalConversation multiModalConversation;
    
    // 初始化DashScope客户端
    public void init() {
        try {
            this.multiModalConversation = new MultiModalConversation();
            log.info("DashScope图像客户端初始化成功");
        } catch (Exception e) {
            log.error("DashScope图像客户端初始化失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 识别图像中的垃圾物品
     * @param imageBase64 Base64编码的图像数据
     * @return 识别结果列表
     */
    public List<GarbageRecognitionVO.RecognitionResult> recognize(String imageBase64) {
        // 确保客户端已初始化
        if (multiModalConversation == null) {
            init();
        }
        
        if (multiModalConversation == null) {
            log.error("阿里云百炼图像识别服务未正确初始化");
            throw new BusinessException("阿里云百炼图像识别服务未正确初始化");
        }
        
        if (aiProperties.getApiKey() == null || aiProperties.getApiKey().isEmpty()) {
            log.error("未配置阿里云百炼API Key");
            throw new BusinessException("未配置阿里云百炼API Key");
        }
        
        log.info("开始调用阿里云百炼图像识别API，API Key: {}", aiProperties.getApiKey() != null ? "已配置" : "未配置");
        try {
            // 构造提示词，要求AI识别图像中的垃圾并分类
            String prompt = "请识别这张图片中的垃圾物品，并按照以下JSON格式返回结果：\n" +
                    "[{\"name\": \"物品名称\", \"category\": \"分类（可回收垃圾/有害垃圾/厨余垃圾/其他垃圾）\", \"confidence\": 置信度, \"suggestion\": \"处理建议\"}]\n" +
                    "请识别所有可见的垃圾物品，置信度是0-1之间的数值。只返回JSON结果，不要包含其他文字。\n\n" +
                    "以下是一些常见垃圾的分类参考：\n" +
                    "可回收垃圾：塑料瓶、玻璃瓶、易拉罐、废纸箱、旧衣服、泡沫塑料、金属制品、报纸、金属罐头盒、纸团等\n" +
                    "有害垃圾：废旧电池、废灯管、过期药品、废油漆、温度计、废胶片、手机电池、节能灯等\n" +
                    "厨余垃圾：剩菜剩饭、瓜果皮、茶叶渣、鱼骨、落叶、菜叶、蛋壳、骨头、咖啡渣等\n" +
                    "其他垃圾：烟蒂、纸巾、陶瓷碎片、塑料袋、破旧鞋子、猫砂、榴莲壳、坚果壳、大骨头等（注意：干净的纸张/纸团属于可回收垃圾）\n\n" +
                    "请根据物品的实际特征进行准确分类，如果不确定分类，请给出较低的置信度。";

            log.debug("构造的提示词: {}", prompt);
            
            // 构造内容列表
            List<Map<String, Object>> contentList = new ArrayList<>();
            
            // 添加图像内容
            Map<String, Object> imageContent = new HashMap<>();
            imageContent.put("image", "data:image/jpeg;base64," + imageBase64);
            contentList.add(imageContent);
            
            log.debug("图像内容大小: {}", imageBase64.length());
            
            // 添加文本内容
            Map<String, Object> textContent = new HashMap<>();
            textContent.put("text", prompt);
            contentList.add(textContent);
            
            // 创建多模态消息列表
            List<MultiModalMessage> messages = new ArrayList<>();
            MultiModalMessage message = MultiModalMessage.builder()
                    .role(Role.USER.getValue())
                    .content(contentList)
                    .build();
            messages.add(message);
            
            log.info("构造请求参数完成，准备调用API");
            
            // 配置参数
            MultiModalConversationParam param = MultiModalConversationParam.builder()
                    .model("qwen-vl-plus") // 使用阿里云百炼的qwen-vl-plus模型
                    .messages(messages)
                    .apiKey(aiProperties.getApiKey())
                    .build();
            
            log.info("调用阿里云百炼图像识别API，模型: qwen-vl-plus");
            
            // 调用阿里云百炼图像识别API
            MultiModalConversationResult result = multiModalConversation.call(param);
            
            log.info("阿里云百炼API调用成功，开始解析结果");
            
            // 解析响应结果
            return parseRecognitionResults(result);
        } catch (ApiException e) {
            log.error("调用阿里云百炼图像识别API失败", e);
            throw new BusinessException("图像识别服务调用失败: " + e.getMessage());
        } catch (NoApiKeyException e) {
            log.error("未配置阿里云百炼API Key", e);
            throw new BusinessException("未配置阿里云百炼API Key: " + e.getMessage());
        } catch (Exception e) {
            log.error("图像识别过程中发生错误", e);
            throw new BusinessException("图像识别失败: " + e.getMessage());
        }
    }
    
    /**
     * 解析识别结果
     * @param result API响应结果
     * @return 识别结果列表
     */
    private List<GarbageRecognitionVO.RecognitionResult> parseRecognitionResults(MultiModalConversationResult result) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String text = JsonUtils.toJson(result);
            JsonNode root = objectMapper.readTree(text);
            log.debug("阿里云百炼API响应: {}", text);
            
            JsonNode output = root.get("output");
            JsonNode choices = output.get("choices");
            
            List<GarbageRecognitionVO.RecognitionResult> results = new ArrayList<>();
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).get("message");
                JsonNode contentArray = message.get("content");
                
                if (contentArray != null && contentArray.isArray() && contentArray.size() > 0) {
                    String content = contentArray.get(0).get("text").asText();
                    log.debug("API返回内容: {}", content);
                    
                    // 处理可能包含在代码块中的JSON
                    String jsonContent = content;
                    if (content.startsWith("```json")) {
                        // 提取代码块中的内容
                        int start = content.indexOf("```json") + 7;
                        int end = content.lastIndexOf("```");
                        if (end > start) {
                            jsonContent = content.substring(start, end).trim();
                        }
                    } else if (content.startsWith("```")) {
                        // 处理其他代码块格式
                        int start = content.indexOf("\n") + 1;
                        int end = content.lastIndexOf("```");
                        if (end > start) {
                            jsonContent = content.substring(start, end).trim();
                        }
                    }
                    
                    // 尝试解析JSON数组
                    try {
                        JsonNode items = objectMapper.readTree(jsonContent);
                        if (items.isArray()) {
                            for (JsonNode item : items) {
                                GarbageRecognitionVO.RecognitionResult resultItem = new GarbageRecognitionVO.RecognitionResult();
                                resultItem.setName(item.has("name") ? item.get("name").asText() : "未知物品");
                                resultItem.setCategory(item.has("category") ? item.get("category").asText() : "未知分类");
                                resultItem.setConfidence(item.has("confidence") ? item.get("confidence").asDouble() : 0.0);
                                resultItem.setSuggestion(item.has("suggestion") ? item.get("suggestion").asText() : "无建议");
                                results.add(resultItem);
                            }
                        } else {
                            // 如果不是数组，尝试解析为单个对象
                            GarbageRecognitionVO.RecognitionResult resultItem = new GarbageRecognitionVO.RecognitionResult();
                            resultItem.setName(items.has("name") ? items.get("name").asText() : "未知物品");
                            resultItem.setCategory(items.has("category") ? items.get("category").asText() : "未知分类");
                            resultItem.setConfidence(items.has("confidence") ? items.get("confidence").asDouble() : 0.0);
                            resultItem.setSuggestion(items.has("suggestion") ? items.get("suggestion").asText() : "无建议");
                            results.add(resultItem);
                        }
                    } catch (Exception parseException) {
                        // 如果解析JSON失败，记录详细错误信息
                        log.warn("解析API返回的JSON内容失败: {}", parseException.getMessage());
                        log.warn("原始内容: {}", content);
                        log.warn("提取的JSON内容: {}", jsonContent);
                    }
                }
            } else {
                log.warn("API响应中没有找到choices字段或为空");
            }
            
            log.info("解析后的识别结果数量: {}", results.size());
            for (int i = 0; i < results.size(); i++) {
                GarbageRecognitionVO.RecognitionResult r = results.get(i);
                log.info("结果{}: 名称={}, 分类={}, 置信度={}, 建议={}", 
                         i+1, r.getName(), r.getCategory(), r.getConfidence(), r.getSuggestion());
            }
            
            return results;
        } catch (Exception e) {
            log.error("解析识别结果失败", e);
            throw new BusinessException("解析识别结果失败: " + e.getMessage());
        }
    }
}