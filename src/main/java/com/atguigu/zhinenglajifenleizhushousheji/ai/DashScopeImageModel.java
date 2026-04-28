package com.atguigu.zhinenglajifenleizhushousheji.ai;

import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationOutput;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.atguigu.zhinenglajifenleizhushousheji.exception.BusinessException;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import com.atguigu.zhinenglajifenleizhushousheji.config.AiProperties;

import jakarta.annotation.PostConstruct;
import java.util.*;

// DashScope AI模型实现类
// 用于垃圾图像识别，调用阿里云DashScope的多模态模型
@Service
public class DashScopeImageModel implements AiModel {
    
    private static final Logger log = LoggerFactory.getLogger(DashScopeImageModel.class);
    
    @Value("${aliyun.dashscope.api-key}")
    private String apiKey; // DashScope API密钥
    
    @Autowired
    private MultiModalConversation multiModalConversation;
    
    private ObjectMapper objectMapper;
    
    @Autowired
    private AiProperties aiProperties;
    
    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate; // 用于动态配置置信度阈值
    
    @PostConstruct
    public void init() {
        objectMapper = new ObjectMapper();
    }
    
    // 识别垃圾图像
    // 注意：Base64数据大小限制约67MB（对应50MB原始图像）
    public List<GarbageRecognitionVO.RecognitionResult> recognize(String imageBase64) {
        try {
            log.info("开始调用DashScope图像识别API，Base64数据长度: {}", imageBase64.length());
            
            // 检查Base64数据长度，防止过大
            // 这里的计算是因为Base64编码会增加约33%的大小
            if (imageBase64.length() > 50 * 1024 * 1024 * 4 / 3) { // 约67MB，对应50MB原始数据
                throw new BusinessException("图像数据过大，请选择较小的图片");
            }
            
            // 构建多模态消息
            // 这里的提示词是关键，直接影响识别效果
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
                                    "    \"complexProcessingSteps\": [\"步骤1\", \"步骤2\"],\n" +
                                    "    \"specialHandling\": \"特殊处理规范（如果有）\",\n" +
                                    "    \"carbonReductionCoefficient\": 0.05,\n" +
                                    "    \"unit\": \"个\",\n" +
                                    "    \"recyclingValue\": 0.1,\n" +
                                    "    \"environmentalTip\": \"环保提示信息\",\n" +
                                    "    \"degradationTime\": 200\n" +
                                    "  }\n" +
                                    "]\n" +
                                    "特别注意：\n" +
                                    "1. 对于复杂垃圾（如带酱料的外卖盒、沾有油污的塑料盒等），请提供详细的拆解分类步骤。\n" +
                                    "2. 对于特殊垃圾（如宠物粪便、医疗棉签、节能灯等），请提供特殊的处理规范。\n" +
                                    "3. 干净的纸张（如纸团、报纸等）属于可回收垃圾。\n" +
                                    "4. 香蕉皮等果皮属于瓜果皮，应归类为厨余垃圾。\n" +
                                    "5. 所有数值字段（如carbonReductionCoefficient、recyclingValue、degradationTime）必须是纯数字，不要包含单位或其他字符。\n" +
                                    "6. degradationTime表示降解时间，单位为年，请提供近似数值，如2表示2年。\n" +
                                    "7. 请严格按照上述格式返回，只返回JSON数组，不要包含其他文字。")
                    ))
                    .build();
            
            // 调用DashScope API
            // 使用qwen-vl-plus模型，这个模型对图像识别效果较好
            MultiModalConversationResult result = multiModalConversation.call(
                    MultiModalConversationParam.builder()
                            .model("qwen-vl-plus")
                            .messages(Collections.singletonList(message))
                            .apiKey(apiKey)
                            .build()
            );
            
            log.info("DashScope API调用成功");
            
            if (result == null || result.getOutput() == null) {
                throw new BusinessException("API返回结果为空");
            }
            
            return parseRecognitionResults(result);
        } catch (ApiException | UploadFileException | NoApiKeyException e) {
            log.error("DashScope API调用失败", e);
            throw new BusinessException("图像识别失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("图像识别过程中发生未知错误", e);
            throw new BusinessException("图像识别过程中发生未知错误: " + e.getMessage());
        }
    }
    
    // 解析识别结果
    // 这里的解析逻辑比较复杂，因为API返回的内容可能不是标准JSON
    private List<GarbageRecognitionVO.RecognitionResult> parseRecognitionResults(MultiModalConversationResult result) {
        try {
            log.info("开始解析识别结果");
            
            // 获取API返回的原始内容
            List<MultiModalConversationOutput.Choice> choices = result.getOutput().getChoices();
            if (choices == null || choices.isEmpty()) {
                throw new BusinessException("API返回结果中没有选择项");
            }
            
            // 获取第一条选择项的内容
            MultiModalConversationOutput.Choice firstChoice = choices.get(0);
            // 获取内容列表
            List<Map<String, Object>> contentList = firstChoice.getMessage().getContent();
            
            // 提取文本内容
            StringBuilder rawContentBuilder = new StringBuilder();
            for (Map<String, Object> contentItem : contentList) {
                Object textObj = contentItem.get("text");
                if (textObj != null) {
                    rawContentBuilder.append(textObj.toString());
                }
            }
            
            String rawContent = rawContentBuilder.toString();
            log.info("API返回内容: {}", rawContent);
            
            // 尝试提取JSON内容
            // 因为模型可能会在JSON前后添加其他文字，所以需要提取
            String jsonContent = extractJsonContent(rawContent);
            if (jsonContent == null) {
                log.warn("无法提取JSON内容，使用原始内容");
                jsonContent = rawContent;
            }
            
            // 清理JSON内容，确保数值字段是有效的数字
            // 模型有时会返回带单位的数值，比如"2-4周"，需要处理
            jsonContent = cleanJsonContent(jsonContent);
            
            // 解析JSON
            JsonNode rootNode = objectMapper.readTree(jsonContent);
            
            List<GarbageRecognitionVO.RecognitionResult> results = new ArrayList<>();
            
            if (rootNode.isArray()) {
                for (JsonNode itemNode : rootNode) {
                    GarbageRecognitionVO.RecognitionResult resultItem = new GarbageRecognitionVO.RecognitionResult();
                    resultItem.setName(itemNode.has("name") ? itemNode.get("name").asText() : null);
                    resultItem.setCategory(itemNode.has("category") ? itemNode.get("category").asText() : null);
                    resultItem.setConfidence(itemNode.has("confidence") ? itemNode.get("confidence").asDouble() : null);
                    resultItem.setSuggestion(itemNode.has("suggestion") ? itemNode.get("suggestion").asText() : null);
                    resultItem.setCarbonReductionCoefficient(itemNode.has("carbonReductionCoefficient") ? itemNode.get("carbonReductionCoefficient").asDouble() : null);
                    resultItem.setUnit(itemNode.has("unit") ? itemNode.get("unit").asText() : null);
                    resultItem.setRecyclingValue(itemNode.has("recyclingValue") ? itemNode.get("recyclingValue").asDouble() : null);
                    resultItem.setEnvironmentalTip(itemNode.has("environmentalTip") ? itemNode.get("environmentalTip").asText() : null);
                    resultItem.setDegradationTime(itemNode.has("degradationTime") ? itemNode.get("degradationTime").asInt() : null);
                    
                    // 解析复杂垃圾处理步骤
                    if (itemNode.has("complexProcessingSteps") && itemNode.get("complexProcessingSteps").isArray()) {
                        List<String> steps = new ArrayList<>();
                        for (JsonNode stepNode : itemNode.get("complexProcessingSteps")) {
                            steps.add(stepNode.asText());
                        }
                        resultItem.setComplexProcessingSteps(steps);
                    }
                    
                    // 解析特殊垃圾处理规范
                    if (itemNode.has("specialHandling")) {
                        resultItem.setSpecialHandling(itemNode.get("specialHandling").asText());
                    }
                    
                    // 标准化垃圾名称
                    // 把各种果皮统一为"瓜果皮"，方便前端处理
                    normalizeGarbageName(resultItem);
                    
                    results.add(resultItem);
                }
            }
            
            log.info("解析后的识别结果数量: {}", results.size());
            for (int i = 0; i < results.size(); i++) {
                GarbageRecognitionVO.RecognitionResult r = results.get(i);
                log.info("结果{}: 名称={}, 分类={}, 置信度={}, 建议={}", 
                         i+1, r.getName(), r.getCategory(), r.getConfidence(), r.getSuggestion());
            }
            
            // 应用置信度阈值与结果数量限制
            double threshold = getConfidenceThreshold();
            Integer maxResults = getMaxResults();
            if (threshold > 0) {
                int before = results.size();
                results.removeIf(r -> r.getConfidence() != null && r.getConfidence() < threshold);
                log.info("应用阈值 {} 后结果数量: {}（筛除 {}）", threshold, results.size(), (before - results.size()));
            }
            if (maxResults != null && maxResults > 0 && results.size() > maxResults) {
                results = results.subList(0, maxResults);
                log.info("应用最大返回数 {} 后结果数量: {}", maxResults, results.size());
            }
            
            return results;
        } catch (Exception e) {
            log.error("解析识别结果失败", e);
            throw new BusinessException("解析识别结果失败: " + e.getMessage());
        }
    }
    
    // 清理JSON内容，确保数值字段是有效的数字
    // 模型有时会返回带单位的数值，需要处理成纯数字
    private String cleanJsonContent(String jsonContent) {
        try {
            // 移除降解时间中的非法字符（如"2-4周"变为"2"）
            jsonContent = jsonContent.replaceAll("\"degradationTime\"\\s*:\\s*\"[^\"]*?(\\d+)[^\"]*\"", "\"degradationTime\": $1");
            
            // 移除碳减排系数中的非法字符
            jsonContent = jsonContent.replaceAll("\"carbonReductionCoefficient\"\\s*:\\s*\"[^\"]*?(\\d+(?:\\.\\d+)?)[^\"]*\"", "\"carbonReductionCoefficient\": $1");
            
            // 移除回收价值中的非法字符
            jsonContent = jsonContent.replaceAll("\"recyclingValue\"\\s*:\\s*\"[^\"]*?(\\d+(?:\\.\\d+)?)[^\"]*\"", "\"recyclingValue\": $1");
            
            return jsonContent;
        } catch (Exception e) {
            log.warn("清理JSON内容时发生错误", e);
            return jsonContent;
        }
    }
    
    // 提取JSON内容
    // 因为模型可能会在JSON前后添加其他文字，所以需要提取
    private String extractJsonContent(String rawContent) {
        try {
            // 尝试查找第一个[和最后一个]之间的内容
            int startIndex = rawContent.indexOf('[');
            int endIndex = rawContent.lastIndexOf(']');
            
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                return rawContent.substring(startIndex, endIndex + 1);
            }
            
            // 尝试查找第一个{和最后一个}之间的内容
            startIndex = rawContent.indexOf('{');
            endIndex = rawContent.lastIndexOf('}');
            
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                return rawContent.substring(startIndex, endIndex + 1);
            }
        } catch (Exception e) {
            log.warn("提取JSON内容时发生错误", e);
        }
        
        return null;
    }
    
    // 标准化垃圾名称
    // 把各种果皮统一为"瓜果皮"，方便前端处理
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
            case "废牙刷":
            case "旧牙刷":
                resultItem.setName("牙刷");
                resultItem.setCategory("其他垃圾");
                resultItem.setSuggestion("牙刷属于难以回收的混合材料制品，建议作为其他垃圾处理。");
            default:
                // 其他垃圾名称保持不变
                break;
        }
    }
    
    // 获取置信度阈值
    // 优先从Redis获取，其次从配置文件获取
    private double getConfidenceThreshold() {
        try {
            if (redisTemplate != null) {
                Object v = redisTemplate.opsForValue().get("system:confidence-threshold");
                if (v instanceof Number) return ((Number) v).doubleValue();
                if (v instanceof String) return Double.parseDouble((String) v);
            }
        } catch (Exception ignore) {}
        try {
            Double t = aiProperties.getImage().getConfidenceThreshold();
            return t != null ? t : 0.0;
        } catch (Exception e) { return 0.0; }
    }
    
    // 获取最大返回结果数
    private Integer getMaxResults() {
        try {
            return aiProperties.getImage().getMaxResults();
        } catch (Exception e) { return null; }
    }
}