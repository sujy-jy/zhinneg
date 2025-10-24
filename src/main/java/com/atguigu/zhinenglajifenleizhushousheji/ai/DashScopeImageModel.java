package com.atguigu.zhinenglajifenleizhushousheji.ai;

import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.atguigu.zhinenglajifenleizhushousheji.exception.BusinessException;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;

/**
 * DashScope AI模型实现类
 * 用于垃圾图像识别
 */
@Service
public class DashScopeImageModel implements AiModel {
    
    private static final Logger log = LoggerFactory.getLogger(DashScopeImageModel.class);
    
    @Value("${dashscope.api.key}")
    private String apiKey;
    
    private MultiModalConversation multiModalConversation;
    private ObjectMapper objectMapper;
    
    @PostConstruct
    public void init() {
        multiModalConversation = new MultiModalConversation();
        objectMapper = new ObjectMapper();
    }
    
    /**
     * 识别垃圾图像
     *
     * @param imageBase64 图像Base64编码
     * @return 识别结果列表
     */
    public List<GarbageRecognitionVO.RecognitionResult> recognize(String imageBase64) {
        try {
            log.info("开始调用DashScope图像识别API");
            
            // 构建多模态消息
            MultiModalMessage message = MultiModalMessage.builder()
                    .role(Role.USER.getValue())
                    .content(Arrays.asList(
                            Collections.singletonMap("image", "data:image/jpeg;base64," + imageBase64),
                            Collections.singletonMap("text", "你是一个垃圾分类专家。请识别图片中的垃圾物品，并按照以下JSON格式返回结果：\n" +
                                    "[\n" +
                                    "  {\n" +
                                    "    \"name\": \"物品名称\",\n" +
                                    "    \"category\": \"分类（可回收垃圾/有害垃圾/厨余垃圾/其他垃圾）\",\n" +
                                    "    \"confidence\": 0.95,\n" +
                                    "    \"suggestion\": \"处理建议\",\n" +
                                    "    \"carbonReductionCoefficient\": 0.05,\n" +
                                    "    \"unit\": \"个\"\n" +
                                    "  }\n" +
                                    "]\n" +
                                    "特别注意：\n" +
                                    "1. 干净的纸张（如纸团、报纸等）属于可回收垃圾。\n" +
                                    "2. 香蕉皮等果皮属于瓜果皮，应归类为厨余垃圾。\n" +
                                    "3. 请严格按照上述格式返回，只返回JSON数组，不要包含其他文字。")
                    ))
                    .build();
            
            MultiModalConversationResult result = multiModalConversation.call(
                    MultiModalConversationParam.builder()
                            .model("qwen-vl-plus")
                            .messages(Collections.singletonList(message))
                            .apiKey(apiKey)
                            .build()
            );
            
            log.info("DashScope API调用成功");
            
            // 解析结果
            return parseRecognitionResult(result);
        } catch (Exception e) {
            log.error("调用DashScope图像识别API失败", e);
            throw new BusinessException("图像识别失败: " + e.getMessage());
        }
    }
    
    /**
     * 解析识别结果
     *
     * @param result API返回结果
     * @return 识别结果列表
     */
    private List<GarbageRecognitionVO.RecognitionResult> parseRecognitionResult(MultiModalConversationResult result) {
        try {
            log.info("开始解析识别结果");
            
            List<GarbageRecognitionVO.RecognitionResult> results = new ArrayList<>();
            
            // 获取输出内容
            var output = result.getOutput().getChoices();
            if (output != null && !output.isEmpty()) {
                Object content = output.get(0).getMessage().getContent();
                log.info("API返回内容: {}", content);
                
                // 将内容转换为字符串
                String contentStr = content.toString();
                
                // 尝试提取JSON内容
                String jsonContent = extractJsonContent(contentStr);
                if (jsonContent != null && !jsonContent.isEmpty()) {
                    try {
                        // 解析JSON数组
                        JsonNode jsonArray = objectMapper.readTree(jsonContent);
                        if (jsonArray.isArray()) {
                            for (JsonNode items : jsonArray) {
                                GarbageRecognitionVO.RecognitionResult resultItem = new GarbageRecognitionVO.RecognitionResult();
                                resultItem.setName(items.has("name") ? items.get("name").asText() : "未知");
                                resultItem.setCategory(items.has("category") ? items.get("category").asText() : "其他垃圾");
                                resultItem.setConfidence(items.has("confidence") ? items.get("confidence").asDouble() : 0.0);
                                resultItem.setSuggestion(items.has("suggestion") ? items.get("suggestion").asText() : "无建议");
                                resultItem.setCarbonReductionCoefficient(items.has("carbonReductionCoefficient") ? items.get("carbonReductionCoefficient").asDouble() : null);
                                resultItem.setUnit(items.has("unit") ? items.get("unit").asText() : null);
                                
                                // 标准化垃圾名称
                                normalizeGarbageName(resultItem);
                                
                                results.add(resultItem);
                            }
                        }
                    } catch (Exception parseException) {
                        // 如果解析JSON失败，记录详细错误信息
                        log.warn("解析API返回的JSON内容失败: {}", parseException.getMessage());
                        log.warn("原始内容: {}", contentStr);
                        log.warn("提取的JSON内容: {}", jsonContent);
                        
                        // 尝试另一种解析方式
                        try {
                            results = parseAlternativeFormat(contentStr);
                        } catch (Exception altException) {
                            log.warn("备用解析方式也失败了: {}", altException.getMessage());
                        }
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
    
    /**
     * 标准化垃圾名称
     *
     * @param resultItem 识别结果项
     */
    private void normalizeGarbageName(GarbageRecognitionVO.RecognitionResult resultItem) {
        String name = resultItem.getName();
        switch (name) {
            case "香蕉皮":
            case "苹果皮":
            case "橙子皮":
            case "橘子皮":
            case "柠檬皮":
            case "柚子皮":
            case "西瓜皮":
            case "哈密瓜皮":
                resultItem.setName("瓜果皮");
                resultItem.setCategory("厨余垃圾");
                resultItem.setSuggestion("请投放至厨余垃圾桶。");
                break;
            default:
                // 其他垃圾名称保持不变
                break;
        }
    }
    
    /**
     * 解析替代格式
     *
     * @param content API返回内容
     * @return 识别结果列表
     */
    private List<GarbageRecognitionVO.RecognitionResult> parseAlternativeFormat(String content) throws JsonProcessingException {
        List<GarbageRecognitionVO.RecognitionResult> results = new ArrayList<>();
        
        try {
            // 尝试提取被包装的JSON内容
            String jsonContent = content;
            
            // 查找 ```json 和 ``` 之间的内容
            int startIndex = content.indexOf("```json");
            if (startIndex != -1) {
                startIndex += 7; // 跳过 ```json
                int endIndex = content.indexOf("```", startIndex);
                if (endIndex != -1) {
                    jsonContent = content.substring(startIndex, endIndex).trim();
                }
            }
            
            // 如果还是找不到，尝试查找 [ 和 ] 之间的内容
            if (!jsonContent.contains("[") || !jsonContent.contains("]")) {
                startIndex = content.indexOf('[');
                int endIndex = content.lastIndexOf(']');
                if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                    jsonContent = content.substring(startIndex, endIndex + 1);
                }
            }
            
            // 解析JSON数组
            JsonNode jsonArray = objectMapper.readTree(jsonContent);
            if (jsonArray.isArray()) {
                for (JsonNode items : jsonArray) {
                    GarbageRecognitionVO.RecognitionResult resultItem = new GarbageRecognitionVO.RecognitionResult();
                    resultItem.setName(items.has("name") ? items.get("name").asText() : "未知");
                    resultItem.setCategory(items.has("category") ? items.get("category").asText() : "其他垃圾");
                    resultItem.setConfidence(items.has("confidence") ? items.get("confidence").asDouble() : 0.0);
                    resultItem.setSuggestion(items.has("suggestion") ? items.get("suggestion").asText() : "无建议");
                    resultItem.setCarbonReductionCoefficient(items.has("carbonReductionCoefficient") ? items.get("carbonReductionCoefficient").asDouble() : null);
                    resultItem.setUnit(items.has("unit") ? items.get("unit").asText() : null);
                    
                    // 标准化垃圾名称
                    normalizeGarbageName(resultItem);
                    
                    results.add(resultItem);
                }
            }
        } catch (JsonProcessingException e) {
            log.warn("解析替代格式失败: {}", e.getMessage());
            throw e;
        }
        
        return results;
    }
    
    /**
     * 从API响应中提取JSON内容
     *
     * @param content API响应内容
     * @return 提取的JSON字符串
     */
    private String extractJsonContent(String content) {
        try {
            // 查找 ```json 和 ``` 之间的内容
            int startIndex = content.indexOf("```json");
            if (startIndex != -1) {
                startIndex += 7; // 跳过 ```json
                int endIndex = content.indexOf("```", startIndex);
                if (endIndex != -1) {
                    return content.substring(startIndex, endIndex).trim();
                }
            }
            
            // 查找第一个[和最后一个]之间的内容
            startIndex = content.indexOf('[');
            int endIndex = content.lastIndexOf(']');
            
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                return content.substring(startIndex, endIndex + 1);
            }
            
            // 如果没找到数组，尝试查找第一个{和最后一个}之间的内容
            startIndex = content.indexOf('{');
            endIndex = content.lastIndexOf('}');
            
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                return content.substring(startIndex, endIndex + 1);
            }
            
            return content;
        } catch (Exception e) {
            log.warn("提取JSON内容时发生异常: {}", e.getMessage());
            return content;
        }
    }
}