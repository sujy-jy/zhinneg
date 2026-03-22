package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.RecognitionFeedback;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RecognitionFeedbackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 识别学习服务类
 * 基于用户反馈数据持续优化识别准确率
 */
@Service
public class RecognitionLearningService {
    
    private static final Logger log = LoggerFactory.getLogger(RecognitionLearningService.class);
    
    private static final String LEARNING_CACHE_PREFIX = "learning:correction:";
    private static final long CACHE_EXPIRE_DAYS = 7;
    
    @Autowired
    private RecognitionFeedbackRepository feedbackRepository;
    
    @Autowired
    private GarbageInfoRepository garbageInfoRepository;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 获取垃圾的纠正信息（基于历史反馈）
     * 如果某种垃圾被多次纠正为其他分类，则返回纠正后的分类
     * 
     * @param garbageName 垃圾名称
     * @param aiCategory AI识别的分类
     * @return 纠正后的分类（如果有）
     */
    public String getCorrectedCategory(String garbageName, String aiCategory) {
        try {
            String cacheKey = LEARNING_CACHE_PREFIX + garbageName + ":" + aiCategory;
            
            // 尝试从缓存获取
            @SuppressWarnings("unchecked")
            Map<String, Object> cachedCorrection = (Map<String, Object>) redisTemplate.opsForValue().get(cacheKey);
            if (cachedCorrection != null) {
                Boolean shouldCorrect = (Boolean) cachedCorrection.get("shouldCorrect");
                if (shouldCorrect != null && shouldCorrect) {
                    return (String) cachedCorrection.get("correctedCategory");
                }
                return null;
            }
            
            // 查询该垃圾的反馈统计
            List<Object[]> stats = feedbackRepository.getFeedbackStatsByGarbageName(garbageName);
            
            if (stats.isEmpty()) {
                return null;
            }
            
            Object[] stat = stats.get(0);
            Long totalFeedback = (Long) stat[2];
            Long correctCount = (Long) stat[3];
            
            // 如果反馈数量不足，不进行纠正
            if (totalFeedback < 5) {
                cacheCorrectionResult(cacheKey, false, null, 0.0);
                return null;
            }
            
            Double accuracy = totalFeedback > 0 ? (correctCount * 1.0 / totalFeedback) : 0.0;
            
            // 如果准确率低于阈值，查找正确的分类
            if (accuracy < 0.6) {
                String correctedCategory = findMostCommonCorrectCategory(garbageName, aiCategory);
                if (correctedCategory != null && !correctedCategory.equals(aiCategory)) {
                    cacheCorrectionResult(cacheKey, true, correctedCategory, accuracy);
                    log.info("垃圾 '{}' 的AI分类 '{}' 准确率过低({})，纠正为 '{}'", 
                            garbageName, aiCategory, accuracy, correctedCategory);
                    return correctedCategory;
                }
            }
            
            cacheCorrectionResult(cacheKey, false, null, accuracy);
            return null;
            
        } catch (Exception e) {
            log.error("获取纠正分类失败: {}", garbageName, e);
            return null;
        }
    }
    
    /**
     * 查找最常见的正确分类
     */
    private String findMostCommonCorrectCategory(String garbageName, String aiCategory) {
        List<RecognitionFeedback> incorrectFeedback = 
            feedbackRepository.findIncorrectFeedbackByCategory(aiCategory);
        
        Map<String, Long> categoryCount = incorrectFeedback.stream()
            .filter(f -> f.getGarbageName().equals(garbageName) && f.getCorrectCategory() != null)
            .collect(Collectors.groupingBy(
                RecognitionFeedback::getCorrectCategory,
                Collectors.counting()
            ));
        
        return categoryCount.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
    }
    
    /**
     * 缓存纠正结果
     */
    private void cacheCorrectionResult(String key, boolean shouldCorrect, 
                                       String correctedCategory, double accuracy) {
        Map<String, Object> result = new HashMap<>();
        result.put("shouldCorrect", shouldCorrect);
        result.put("correctedCategory", correctedCategory);
        result.put("accuracy", accuracy);
        result.put("cachedAt", LocalDateTime.now().toString());
        
        redisTemplate.opsForValue().set(key, result, CACHE_EXPIRE_DAYS, TimeUnit.DAYS);
    }
    
    /**
     * 获取垃圾的识别建议（基于历史数据）
     * 返回处理建议和环保提示
     * 
     * @param garbageName 垃圾名称
     * @return 建议信息
     */
    public Map<String, String> getRecognitionSuggestions(String garbageName) {
        Map<String, String> suggestions = new HashMap<>();
        
        try {
            // 1. 从GarbageInfo获取标准信息
            Optional<GarbageInfo> infoOpt = garbageInfoRepository.findByName(garbageName);
            if (infoOpt.isPresent()) {
                GarbageInfo info = infoOpt.get();
                suggestions.put("processingMethod", info.getProcessingMethod());
                suggestions.put("description", info.getDescription());
                suggestions.put("environmentalTip", info.getEnvironmentalTip());
                return suggestions;
            }
            
            // 2. 如果没有标准信息，从用户反馈中提取常见建议
            List<RecognitionFeedback> feedbacks = 
                feedbackRepository.findByGarbageNameOrderByCreateTimeDesc(garbageName);
            
            if (!feedbacks.isEmpty()) {
                // 提取最常见的评论作为建议
                String commonComment = feedbacks.stream()
                    .filter(f -> f.getComment() != null && !f.getComment().isEmpty())
                    .collect(Collectors.groupingBy(
                        RecognitionFeedback::getComment,
                        Collectors.counting()
                    ))
                    .entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);
                
                if (commonComment != null) {
                    suggestions.put("userSuggestion", commonComment);
                }
            }
            
        } catch (Exception e) {
            log.error("获取识别建议失败: {}", garbageName, e);
        }
        
        return suggestions;
    }
    
    /**
     * 计算垃圾的置信度调整因子
     * 基于历史准确率调整AI返回的置信度
     * 
     * @param garbageName 垃圾名称
     * @param originalConfidence 原始置信度
     * @return 调整后的置信度
     */
    public double adjustConfidence(String garbageName, double originalConfidence) {
        try {
            List<Object[]> stats = feedbackRepository.getFeedbackStatsByGarbageName(garbageName);
            
            if (stats.isEmpty()) {
                return originalConfidence;
            }
            
            Object[] stat = stats.get(0);
            Long totalFeedback = (Long) stat[2];
            Long correctCount = (Long) stat[3];
            
            // 反馈数量不足，不调整
            if (totalFeedback < 3) {
                return originalConfidence;
            }
            
            double historicalAccuracy = totalFeedback > 0 ? 
                (correctCount * 1.0 / totalFeedback) : 0.0;
            
            // 根据历史准确率调整置信度
            // 如果历史准确率低，降低置信度；如果高，略微提升
            double adjustedConfidence = originalConfidence * (0.5 + 0.5 * historicalAccuracy);
            
            // 限制在合理范围内
            return Math.max(0.1, Math.min(0.99, adjustedConfidence));
            
        } catch (Exception e) {
            log.error("调整置信度失败: {}", garbageName, e);
            return originalConfidence;
        }
    }
    
    /**
     * 获取垃圾的相似识别记录
     * 用于辅助判断新垃圾的分类
     * 
     * @param garbageName 垃圾名称
     * @return 相似垃圾列表
     */
    public List<Map<String, Object>> getSimilarGarbageRecords(String garbageName) {
        List<Map<String, Object>> similarRecords = new ArrayList<>();
        
        try {
            // 基于名称相似度查找
            String[] keywords = garbageName.split("");
            
            // 获取所有反馈记录
            List<RecognitionFeedback> allFeedback = feedbackRepository.findAll();
            
            Map<String, List<RecognitionFeedback>> groupedByName = allFeedback.stream()
                .collect(Collectors.groupingBy(RecognitionFeedback::getGarbageName));
            
            for (Map.Entry<String, List<RecognitionFeedback>> entry : groupedByName.entrySet()) {
                String name = entry.getKey();
                List<RecognitionFeedback> feedbacks = entry.getValue();
                
                // 简单的相似度计算：共享字符数量
                long sharedChars = Arrays.stream(keywords)
                    .filter(name::contains)
                    .count();
                
                double similarity = (double) sharedChars / Math.max(garbageName.length(), name.length());
                
                if (similarity > 0.5 && !name.equals(garbageName)) {
                    Map<String, Object> record = new HashMap<>();
                    record.put("garbageName", name);
                    record.put("similarity", similarity);
                    
                    // 统计该垃圾的分类分布
                    Map<String, Long> categoryDistribution = feedbacks.stream()
                        .collect(Collectors.groupingBy(
                            RecognitionFeedback::getAiCategory,
                            Collectors.counting()
                        ));
                    
                    record.put("categoryDistribution", categoryDistribution);
                    similarRecords.add(record);
                }
            }
            
            // 按相似度排序
            similarRecords.sort((a, b) -> 
                Double.compare((Double) b.get("similarity"), (Double) a.get("similarity")));
            
            // 只返回前5个
            return similarRecords.stream().limit(5).collect(Collectors.toList());
            
        } catch (Exception e) {
            log.error("获取相似记录失败: {}", garbageName, e);
            return similarRecords;
        }
    }
    
    /**
     * 生成AI提示词优化建议
     * 基于反馈数据生成用于优化AI模型的提示词
     * 
     * @return 优化建议列表
     */
    public List<Map<String, Object>> generatePromptOptimizations() {
        List<Map<String, Object>> optimizations = new ArrayList<>();
        
        try {
            // 1. 获取高频错误识别的垃圾
            List<Object[]> highErrorItems = feedbackRepository.findHighErrorRateGarbage(5L, 0.4);
            
            for (Object[] item : highErrorItems) {
                String garbageName = (String) item[0];
                String aiCategory = (String) item[1];
                Long total = (Long) item[2];
                Long incorrect = (Long) item[3];
                
                Map<String, Object> optimization = new HashMap<>();
                optimization.put("type", "MISCLASSIFICATION");
                optimization.put("garbageName", garbageName);
                optimization.put("currentCategory", aiCategory);
                optimization.put("errorRate", incorrect * 100.0 / total);
                
                // 查找正确的分类
                String correctedCategory = findMostCommonCorrectCategory(garbageName, aiCategory);
                optimization.put("suggestedCategory", correctedCategory);
                
                // 生成提示词建议
                String promptSuggestion = String.format(
                    "注意：'%s' 经常被误识别为 '%s'，实际上应该属于 '%s'。" +
                    "在识别时，请关注该垃圾的材质、用途等特征。",
                    garbageName, aiCategory, correctedCategory
                );
                optimization.put("promptSuggestion", promptSuggestion);
                
                optimizations.add(optimization);
            }
            
            // 2. 获取各分类的准确率分析
            List<Object[]> categoryStats = feedbackRepository.getAccuracyByCategory();
            
            for (Object[] stat : categoryStats) {
                String category = (String) stat[0];
                Long total = (Long) stat[1];
                Long correct = (Long) stat[2];
                
                double accuracy = total > 0 ? (correct * 100.0 / total) : 0.0;
                
                if (accuracy < 70.0 && total >= 10) {
                    Map<String, Object> optimization = new HashMap<>();
                    optimization.put("type", "LOW_ACCURACY_CATEGORY");
                    optimization.put("category", category);
                    optimization.put("accuracy", accuracy);
                    optimization.put("promptSuggestion", 
                        String.format("'%s' 分类的识别准确率较低(%.1f%%)，请加强对该分类特征的学习。", 
                        category, accuracy));
                    optimizations.add(optimization);
                }
            }
            
        } catch (Exception e) {
            log.error("生成提示词优化建议失败", e);
        }
        
        return optimizations;
    }
    
    /**
     * 定期清理过期的学习缓存
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点执行
    public void cleanExpiredCache() {
        try {
            log.info("开始清理过期的学习缓存...");
            // Redis会自动处理过期键，这里可以添加额外的清理逻辑
            log.info("学习缓存清理完成");
        } catch (Exception e) {
            log.error("清理学习缓存失败", e);
        }
    }
    
    /**
     * 获取学习统计报告
     * 
     * @return 统计报告
     */
    public Map<String, Object> getLearningReport() {
        Map<String, Object> report = new HashMap<>();
        
        try {
            // 全局准确率
            Double globalAccuracy = feedbackRepository.getGlobalAccuracy();
            report.put("globalAccuracy", globalAccuracy != null ? globalAccuracy * 100 : 0.0);
            
            // 总反馈数
            long totalFeedback = feedbackRepository.count();
            report.put("totalFeedback", totalFeedback);
            
            // 已处理反馈数
            long processedFeedback = feedbackRepository.findByProcessedFalseOrderByCreateTimeAsc().size();
            report.put("unprocessedFeedback", processedFeedback);
            
            // 需要优化的垃圾数量
            List<Map<String, Object>> optimizationList = 
                getGarbageForOptimization(5L, 0.4);
            report.put("garbageNeedOptimization", optimizationList.size());
            
            // 生成优化建议
            List<Map<String, Object>> suggestions = generatePromptOptimizations();
            report.put("optimizationSuggestions", suggestions);
            
        } catch (Exception e) {
            log.error("生成学习报告失败", e);
        }
        
        return report;
    }
    
    /**
     * 获取需要优化的垃圾列表
     */
    private List<Map<String, Object>> getGarbageForOptimization(Long minSamples, Double errorThreshold) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        try {
            List<Object[]> items = feedbackRepository.findHighErrorRateGarbage(minSamples, errorThreshold);
            
            for (Object[] item : items) {
                Map<String, Object> map = new HashMap<>();
                map.put("garbageName", item[0]);
                map.put("aiCategory", item[1]);
                map.put("totalFeedback", item[2]);
                map.put("incorrectCount", item[3]);
                result.add(map);
            }
        } catch (Exception e) {
            log.error("获取优化列表失败", e);
        }
        
        return result;
    }
}
