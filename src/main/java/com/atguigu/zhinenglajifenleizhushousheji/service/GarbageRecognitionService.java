package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.ai.AiModel;
import com.atguigu.zhinenglajifenleizhushousheji.ai.DashScopeImageModel;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 垃圾识别服务类
 */
@Service
public class GarbageRecognitionService {
    
    private static final Logger log = LoggerFactory.getLogger(GarbageRecognitionService.class);
    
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
            
            // 调用AI模型进行识别
            List<GarbageRecognitionVO.RecognitionResult> results = aiModel.recognize(imageBase64);
            
            GarbageRecognitionVO result = new GarbageRecognitionVO();
            result.setSuccess(true);
            result.setResults(results);
            
            // 如果识别成功，获取第一个结果的详细信息作为主要返回信息
            if (results != null && !results.isEmpty()) {
                GarbageRecognitionVO.RecognitionResult firstResult = results.get(0);
                result.setGarbageName(firstResult.getName());
                result.setCategory(firstResult.getCategory());
                result.setConfidence(firstResult.getConfidence());
                result.setProcessingMethod(firstResult.getSuggestion());
                
                // 查询数据库获取第一个结果的详细信息
                Optional<GarbageInfo> garbageInfoOptional = garbageInfoRepository.findByName(firstResult.getName());
                if (garbageInfoOptional.isPresent()) {
                    GarbageInfo garbageInfo = garbageInfoOptional.get();
                    result.setDescription(garbageInfo.getDescription());
                    result.setProcessingMethod(garbageInfo.getProcessingMethod());
                    result.setCarbonReductionCoefficient(garbageInfo.getCarbonReductionCoefficient());
                    result.setUnit(garbageInfo.getUnit());
                    // 添加回收价值和环保提示信息
                    result.setRecyclingValue(garbageInfo.getRecyclingValue());
                    result.setEnvironmentalTip(garbageInfo.getEnvironmentalTip());
                    result.setDegradationTime(garbageInfo.getDegradationTime());
                } else {
                    // 即使数据库中没有该垃圾信息，也要保存识别记录用于碳足迹统计
                    log.info("用户 {} 识别到新垃圾物品: {}", userId, firstResult.getName());
                }
                
                // 为每个识别结果设置数据库中的详细信息，并保存记录
                for (GarbageRecognitionVO.RecognitionResult recognitionResult : results) {
                    Optional<GarbageInfo> infoOptional = garbageInfoRepository.findByName(recognitionResult.getName());
                    if (infoOptional.isPresent()) {
                        GarbageInfo info = infoOptional.get();
                        recognitionResult.setCarbonReductionCoefficient(info.getCarbonReductionCoefficient());
                        recognitionResult.setUnit(info.getUnit());
                        // 添加回收价值和环保提示信息
                        recognitionResult.setRecyclingValue(info.getRecyclingValue());
                        recognitionResult.setEnvironmentalTip(info.getEnvironmentalTip());
                        recognitionResult.setDegradationTime(info.getDegradationTime());
                        // 补充描述与处理方式
                        recognitionResult.setDescription(info.getDescription());
                        recognitionResult.setProcessingMethod(info.getProcessingMethod());
                    } else {
                        // 对于数据库中不存在的垃圾，尝试估算碳减排系数
                        Double estimatedCoefficient = garbageInfoService.estimateCarbonReductionCoefficient(recognitionResult.getName());
                        if (estimatedCoefficient != null) {
                            recognitionResult.setCarbonReductionCoefficient(estimatedCoefficient);
                            recognitionResult.setUnit("个"); // 默认单位
                            log.info("为垃圾 {} 估算碳减排系数: {}", recognitionResult.getName(), estimatedCoefficient);
                        }
                    }
                    
                    // 保存每个识别结果的记录
                    saveIndividualRecognitionRecord(userId, recognitionResult, "image");
                }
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