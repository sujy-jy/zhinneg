package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.ai.DashScopeImageModel;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 垃圾识别服务类
 */
@Service
public class GarbageRecognitionService {
    
    private static final Logger log = LoggerFactory.getLogger(GarbageRecognitionService.class);
    
    private static final String CACHE_PREFIX = "garbage:recognition:";
    private static final long CACHE_EXPIRE_HOURS = 24;
    
    @Autowired
    private DashScopeImageModel aiModel;
    
    @Autowired
    private GarbageInfoRepository garbageInfoRepository;
    
    @Autowired
    private GarbageRecordRepository garbageRecordRepository;
    
    @Autowired
    private com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository userRepository;
    
    @Autowired
    private GarbageInfoService garbageInfoService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private RecognitionLearningService learningService;
    
    /**
     * 识别垃圾
     * 
     * @param imageBase64 图片Base64编码
     * @param userId 用户ID
     * @return 识别结果
     */
    public GarbageRecognitionVO recognizeGarbage(String imageBase64, String userId) {
        try {
            log.info("用户 {} 开始识别垃圾", userId);
            
            String imageHash = calculateImageHash(imageBase64);
            String cacheKey = CACHE_PREFIX + imageHash;
            
            GarbageRecognitionVO cachedResult = (GarbageRecognitionVO) redisTemplate.opsForValue().get(cacheKey);
            if (cachedResult != null) {
                log.info("用户 {} 从缓存获取识别结果，缓存命中", userId);
                cachedResult.setFromCache(true);
                return cachedResult;
            }
            
            List<GarbageRecognitionVO.RecognitionResult> results = aiModel.recognize(imageBase64);
            
            GarbageRecognitionVO result = new GarbageRecognitionVO();
            result.setSuccess(true);
            result.setResults(results);
            result.setFromCache(false);
            
            if (results != null && !results.isEmpty()) {
                GarbageRecognitionVO.RecognitionResult firstResult = results.get(0);
                String originalCategory = firstResult.getCategory();
                double originalConfidence = firstResult.getConfidence();
                
                // 应用学习优化：检查是否需要纠正分类
                String correctedCategory = learningService.getCorrectedCategory(
                    firstResult.getName(), originalCategory);
                
                if (correctedCategory != null && !correctedCategory.equals(originalCategory)) {
                    log.info("用户 {} 识别结果优化：'{}' 从 '{}' 纠正为 '{}'", 
                            userId, firstResult.getName(), originalCategory, correctedCategory);
                    firstResult.setCategory(correctedCategory);
                    result.setCategoryCorrected(true);
                    result.setOriginalCategory(originalCategory);
                }
                
                // 应用学习优化：调整置信度
                double adjustedConfidence = learningService.adjustConfidence(
                    firstResult.getName(), originalConfidence);
                firstResult.setConfidence(adjustedConfidence);
                result.setConfidence(adjustedConfidence);
                
                result.setGarbageName(firstResult.getName());
                result.setCategory(firstResult.getCategory());
                result.setProcessingMethod(firstResult.getSuggestion());
                
                Optional<GarbageInfo> garbageInfoOptional = garbageInfoRepository.findByName(firstResult.getName());
                if (garbageInfoOptional.isPresent()) {
                    GarbageInfo garbageInfo = garbageInfoOptional.get();
                    result.setDescription(garbageInfo.getDescription());
                    result.setProcessingMethod(garbageInfo.getProcessingMethod());
                    result.setCarbonReductionCoefficient(garbageInfo.getCarbonReductionCoefficient());
                    result.setUnit(garbageInfo.getUnit());
                    result.setRecyclingValue(garbageInfo.getRecyclingValue());
                    result.setEnvironmentalTip(garbageInfo.getEnvironmentalTip());
                    result.setDegradationTime(garbageInfo.getDegradationTime());
                } else {
                    log.info("用户 {} 识别到新垃圾物品: {}", userId, firstResult.getName());
                    // 尝试从学习服务获取建议
                    java.util.Map<String, String> suggestions = learningService.getRecognitionSuggestions(firstResult.getName());
                    if (suggestions.containsKey("userSuggestion")) {
                        result.setEnvironmentalTip(suggestions.get("userSuggestion"));
                    }
                }
                
                for (GarbageRecognitionVO.RecognitionResult recognitionResult : results) {
                    // 对每个结果应用学习优化
                    String resultOriginalCategory = recognitionResult.getCategory();
                    String resultCorrectedCategory = learningService.getCorrectedCategory(
                        recognitionResult.getName(), resultOriginalCategory);
                    
                    if (resultCorrectedCategory != null && !resultCorrectedCategory.equals(resultOriginalCategory)) {
                        recognitionResult.setCategory(resultCorrectedCategory);
                        recognitionResult.setCategoryCorrected(true);
                        recognitionResult.setOriginalCategory(resultOriginalCategory);
                    }
                    
                    double resultAdjustedConfidence = learningService.adjustConfidence(
                        recognitionResult.getName(), recognitionResult.getConfidence());
                    recognitionResult.setConfidence(resultAdjustedConfidence);
                    
                    Optional<GarbageInfo> infoOptional = garbageInfoRepository.findByName(recognitionResult.getName());
                    if (infoOptional.isPresent()) {
                        GarbageInfo info = infoOptional.get();
                        recognitionResult.setCarbonReductionCoefficient(info.getCarbonReductionCoefficient());
                        recognitionResult.setUnit(info.getUnit());
                        recognitionResult.setRecyclingValue(info.getRecyclingValue());
                        recognitionResult.setEnvironmentalTip(info.getEnvironmentalTip());
                        recognitionResult.setDegradationTime(info.getDegradationTime());
                        recognitionResult.setDescription(info.getDescription());
                        recognitionResult.setProcessingMethod(info.getProcessingMethod());
                    } else {
                        Double estimatedCoefficient = garbageInfoService.estimateCarbonReductionCoefficient(recognitionResult.getName());
                        if (estimatedCoefficient != null) {
                            recognitionResult.setCarbonReductionCoefficient(estimatedCoefficient);
                            recognitionResult.setUnit("个");
                            log.info("为垃圾 {} 估算碳减排系数: {}", recognitionResult.getName(), estimatedCoefficient);
                        }
                    }
                    
                    saveIndividualRecognitionRecord(userId, recognitionResult, "image");
                }
                
                redisTemplate.opsForValue().set(cacheKey, result, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
                log.info("用户 {} 识别结果已缓存，缓存键: {}", userId, imageHash);
            } else {
                result.setSuccess(false);
                result.setErrorMsg("未识别到垃圾物品");
                log.warn("用户 {} 识别垃圾失败: 未识别到垃圾物品", userId);
            }
            
            return result;
        } catch (Exception e) {
            log.error("用户 {} 识别垃圾异常", userId, e);
            GarbageRecognitionVO result = new GarbageRecognitionVO();
            result.setSuccess(false);
            result.setErrorMsg("识别异常: " + e.getMessage());
            return result;
        }
    }
    
    /**
     * 计算图像的MD5哈希值
     * 
     * @param imageBase64 图片Base64编码
     * @return MD5哈希值
     */
    private String calculateImageHash(String imageBase64) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(imageBase64.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("计算图像哈希失败", e);
            return String.valueOf(imageBase64.hashCode());
        }
    }
    
    /**
     * 根据名称获取垃圾信息
     * 
     * @param garbageName 垃圾名称
     * @param userId 用户ID
     * @return 垃圾信息
     */
    public GarbageRecognitionVO getGarbageInfoByName(String garbageName, String userId) {
        try {
            log.info("用户 {} 查询垃圾信息: {}", userId, garbageName);
            
            Optional<GarbageInfo> garbageInfoOptional = garbageInfoRepository.findByName(garbageName);
            if (garbageInfoOptional.isPresent()) {
                GarbageInfo garbageInfo = garbageInfoOptional.get();
                
                GarbageRecognitionVO result = new GarbageRecognitionVO();
                result.setSuccess(true);
                result.setGarbageName(garbageInfo.getName());
                result.setCategory(garbageInfo.getCategory());
                result.setDescription(garbageInfo.getDescription());
                result.setProcessingMethod(garbageInfo.getProcessingMethod());
                result.setCarbonReductionCoefficient(garbageInfo.getCarbonReductionCoefficient());
                result.setUnit(garbageInfo.getUnit());
                // 添加回收价值和环保提示信息
                result.setRecyclingValue(garbageInfo.getRecyclingValue());
                result.setEnvironmentalTip(garbageInfo.getEnvironmentalTip());
                result.setDegradationTime(garbageInfo.getDegradationTime());
                
                // 保存查询记录
                saveRecognitionRecord(userId, result, "text");
                
                return result;
            } else {
                // 即使数据库中没有该垃圾信息，也要返回识别结果
                GarbageRecognitionVO result = new GarbageRecognitionVO();
                result.setSuccess(true);
                result.setGarbageName(garbageName);
                result.setCategory("未知");
                result.setDescription("暂无该垃圾的详细信息");
                result.setProcessingMethod("请根据垃圾类型合理投放");
                
                // 尝试估算碳减排系数
                Double estimatedCoefficient = garbageInfoService.estimateCarbonReductionCoefficient(garbageName);
                if (estimatedCoefficient != null) {
                    result.setCarbonReductionCoefficient(estimatedCoefficient);
                    result.setUnit("个"); // 默认单位
                    log.info("为垃圾 {} 估算碳减排系数: {}", garbageName, estimatedCoefficient);
                }
                
                // 保存查询记录
                saveRecognitionRecord(userId, result, "text");
                
                return result;
            }
        } catch (Exception e) {
            log.error("用户 {} 查询垃圾信息异常: {}", userId, garbageName, e);
            GarbageRecognitionVO result = new GarbageRecognitionVO();
            result.setSuccess(false);
            result.setErrorMsg("查询异常: " + e.getMessage());
            return result;
        }
    }
    
    /**
     * 保存识别记录（整体识别结果）
     * 
     * @param userId 用户ID
     * @param result 识别结果
     * @param method 识别方式
     */
    private void saveRecognitionRecord(String userId, GarbageRecognitionVO result, String method) {
        try {
            GarbageRecord record = new GarbageRecord();
            // 设置用户ID
            if ("anonymous".equals(userId)) {
                record.setUserId(userId); // 匿名用户保持字符串
            } else {
                record.setUserId(Long.valueOf(userId)); // 注册用户使用Long类型
            }
            record.setGarbageName(result.getGarbageName());
            record.setCategory(result.getCategory());
            record.setMethod(method);
            record.setCreateTime(LocalDateTime.now());
            try {
                if (!"anonymous".equals(userId)) {
                    Long uid = Long.valueOf(userId);
                    com.atguigu.zhinenglajifenleizhushousheji.entity.User u = userRepository.findById(uid).orElse(null);
                    if (u != null) {
                        record.setCommunityId(u.getCommunityId());
                    }
                }
            } catch (Exception ignore) {}
            
            // 如果有碳减排系数信息，计算碳减排量（默认按1个单位计算）
            if (result.getCarbonReductionCoefficient() != null) {
                double carbonReduction = result.getCarbonReductionCoefficient();
                record.setCarbonReduction(carbonReduction);
                // 默认单位数量为1
                record.setWeight("个".equals(result.getUnit()) ? 1.0 : 
                               "kg".equals(result.getUnit()) ? 1.0 : 1.0);
            }
            
            garbageRecordRepository.save(record);
        } catch (Exception e) {
            log.error("保存识别记录异常", e);
        }
    }
    
    /**
     * 保存单个识别结果记录
     * 
     * @param userId 用户ID
     * @param result 单个识别结果
     * @param method 识别方式
     */
    private void saveIndividualRecognitionRecord(String userId, GarbageRecognitionVO.RecognitionResult result, String method) {
        try {
            GarbageRecord record = new GarbageRecord();
            // 设置用户ID
            if ("anonymous".equals(userId)) {
                record.setUserId(userId); // 匿名用户保持字符串
            } else {
                record.setUserId(Long.valueOf(userId)); // 注册用户使用Long类型
            }
            record.setGarbageName(result.getName());
            record.setCategory(result.getCategory());
            record.setMethod(method);
            record.setCreateTime(LocalDateTime.now());
            try {
                if (!"anonymous".equals(userId)) {
                    Long uid = Long.valueOf(userId);
                    com.atguigu.zhinenglajifenleizhushousheji.entity.User u = userRepository.findById(uid).orElse(null);
                    if (u != null) {
                        record.setCommunityId(u.getCommunityId());
                    }
                }
            } catch (Exception ignore) {}
            
            // 如果有碳减排系数信息，计算碳减排量（默认按1个单位计算）
            if (result.getCarbonReductionCoefficient() != null) {
                double carbonReduction = result.getCarbonReductionCoefficient();
                record.setCarbonReduction(carbonReduction);
                // 默认单位数量为1
                record.setWeight("个".equals(result.getUnit()) ? 1.0 : 
                               "kg".equals(result.getUnit()) ? 1.0 : 1.0);
            }
            
            garbageRecordRepository.save(record);
        } catch (Exception e) {
            log.error("保存单个识别记录异常", e);
        }
    }
    
    /**
     * 获取所有垃圾信息
     * 
     * @return 垃圾信息列表
     */
    public List<GarbageInfo> getAllGarbageItems() {
        try {
            return garbageInfoRepository.findAll();
        } catch (Exception e) {
            log.error("获取所有垃圾信息异常", e);
            throw e;
        }
    }
}