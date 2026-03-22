package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RecognitionFeedback;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RecognitionFeedbackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 识别反馈服务类
 * 处理用户反馈的收集、统计和学习优化
 */
@Service
public class RecognitionFeedbackService {
    
    private static final Logger log = LoggerFactory.getLogger(RecognitionFeedbackService.class);
    
    @Autowired
    private RecognitionFeedbackRepository feedbackRepository;
    
    @Autowired
    private VirtualWalletService virtualWalletService;
    
    /**
     * 提交识别反馈
     * 
     * @param userId 用户ID
     * @param garbageName 垃圾名称
     * @param aiCategory AI识别的分类
     * @param isCorrect 是否正确
     * @param correctCategory 正确的分类（如果isCorrect为false）
     * @param comment 用户评论
     * @param recordId 关联的记录ID
     * @param imageHash 图片哈希
     * @param confidence 置信度
     * @return 保存的反馈记录
     */
    @Transactional
    public RecognitionFeedback submitFeedback(String userId, 
                                               String garbageName, 
                                               String aiCategory,
                                               Boolean isCorrect,
                                               String correctCategory,
                                               String comment,
                                               Long recordId,
                                               String imageHash,
                                               Double confidence) {
        try {
            log.info("用户 {} 提交识别反馈: 垃圾={}, AI分类={}, 是否正确={}", 
                    userId, garbageName, aiCategory, isCorrect);
            
            // 检查是否已存在相同图片的反馈
            if (imageHash != null && !imageHash.isEmpty()) {
                Optional<RecognitionFeedback> existingFeedback = feedbackRepository.findByImageHash(imageHash);
                if (existingFeedback.isPresent()) {
                    log.info("图片 {} 已存在反馈记录，更新反馈", imageHash);
                    RecognitionFeedback feedback = existingFeedback.get();
                    feedback.setIsCorrect(isCorrect);
                    feedback.setCorrectCategory(correctCategory);
                    feedback.setComment(comment);
                    feedback.setProcessed(false);
                    return feedbackRepository.save(feedback);
                }
            }
            
            RecognitionFeedback feedback = new RecognitionFeedback();
            feedback.setUserId(userId);
            feedback.setGarbageName(garbageName);
            feedback.setAiCategory(aiCategory);
            feedback.setIsCorrect(isCorrect);
            feedback.setCorrectCategory(isCorrect ? null : correctCategory);
            feedback.setComment(comment);
            feedback.setRecordId(recordId);
            feedback.setImageHash(imageHash);
            feedback.setConfidence(confidence);
            feedback.setFeedbackType(isCorrect ? "CORRECT" : "CORRECTION");
            feedback.setCreateTime(LocalDateTime.now());
            feedback.setProcessed(false);
            
            RecognitionFeedback savedFeedback = feedbackRepository.save(feedback);
            
            // 给予用户反馈奖励
            rewardUserForFeedback(userId, isCorrect);
            
            log.info("反馈提交成功, ID={}", savedFeedback.getId());
            return savedFeedback;
        } catch (Exception e) {
            log.error("提交反馈失败", e);
            throw e;
        }
    }
    
    /**
     * 给予用户反馈奖励
     */
    private void rewardUserForFeedback(String userId, Boolean isCorrect) {
        try {
            if ("anonymous".equals(userId)) {
                return;
            }
            
            // 反馈奖励：正确反馈2积分，纠错反馈5积分
            int points = isCorrect ? 2 : 5;
            
            virtualWalletService.addBalance(Long.valueOf(userId), points);
            log.info("用户 {} 获得反馈奖励 {} 环保币", userId, points);
        } catch (Exception e) {
            log.error("发放反馈奖励失败", e);
        }
    }
    
    /**
     * 获取用户的反馈历史
     */
    public Page<RecognitionFeedback> getUserFeedbackHistory(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return feedbackRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable);
    }
    
    /**
     * 获取特定垃圾的反馈统计
     */
    public Map<String, Object> getGarbageFeedbackStats(String garbageName) {
        List<Object[]> stats = feedbackRepository.getFeedbackStatsByGarbageName(garbageName);
        Map<String, Object> result = new HashMap<>();
        
        if (!stats.isEmpty()) {
            Object[] stat = stats.get(0);
            Long total = (Long) stat[2];
            Long correct = (Long) stat[3];
            Double accuracy = total > 0 ? (correct * 100.0 / total) : 0.0;
            
            result.put("garbageName", stat[0]);
            result.put("aiCategory", stat[1]);
            result.put("totalFeedback", total);
            result.put("correctCount", correct);
            result.put("accuracy", accuracy);
        }
        
        return result;
    }
    
    /**
     * 获取全局准确率统计
     */
    public Map<String, Object> getGlobalAccuracyStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Double globalAccuracy = feedbackRepository.getGlobalAccuracy();
        stats.put("globalAccuracy", globalAccuracy != null ? globalAccuracy * 100 : 0.0);
        
        // 各分类准确率
        List<Object[]> categoryStats = feedbackRepository.getAccuracyByCategory();
        List<Map<String, Object>> categoryList = new ArrayList<>();
        
        for (Object[] stat : categoryStats) {
            Map<String, Object> categoryMap = new HashMap<>();
            String category = (String) stat[0];
            Long total = (Long) stat[1];
            Long correct = (Long) stat[2];
            Double accuracy = total > 0 ? (correct * 100.0 / total) : 0.0;
            
            categoryMap.put("category", category);
            categoryMap.put("total", total);
            categoryMap.put("correct", correct);
            categoryMap.put("accuracy", accuracy);
            categoryList.add(categoryMap);
        }
        
        stats.put("categoryStats", categoryList);
        return stats;
    }
    
    /**
     * 获取需要优化的垃圾列表（错误率高的）
     */
    public List<Map<String, Object>> getGarbageForOptimization(Long minSamples, Double errorThreshold) {
        List<Object[]> highErrorGarbage = feedbackRepository.findHighErrorRateGarbage(minSamples, errorThreshold);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Object[] item : highErrorGarbage) {
            Map<String, Object> map = new HashMap<>();
            String garbageName = (String) item[0];
            String aiCategory = (String) item[1];
            Long total = (Long) item[2];
            Long incorrect = (Long) item[3];
            Double errorRate = total > 0 ? (incorrect * 100.0 / total) : 0.0;
            
            map.put("garbageName", garbageName);
            map.put("aiCategory", aiCategory);
            map.put("totalFeedback", total);
            map.put("incorrectCount", incorrect);
            map.put("errorRate", errorRate);
            
            // 获取常见的正确分类
            List<RecognitionFeedback> incorrectFeedback = 
                feedbackRepository.findIncorrectFeedbackByCategory(aiCategory);
            Map<String, Long> correctCategoryCount = new HashMap<>();
            for (RecognitionFeedback feedback : incorrectFeedback) {
                if (feedback.getGarbageName().equals(garbageName) && feedback.getCorrectCategory() != null) {
                    correctCategoryCount.merge(feedback.getCorrectCategory(), 1L, Long::sum);
                }
            }
            
            // 找出最常见的正确分类
            String mostCommonCorrect = correctCategoryCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
            
            map.put("suggestedCorrectCategory", mostCommonCorrect);
            result.add(map);
        }
        
        return result;
    }
    
    /**
     * 获取用户的反馈准确率
     */
    public Double getUserFeedbackAccuracy(String userId) {
        Double accuracy = feedbackRepository.getUserFeedbackAccuracy(userId);
        return accuracy != null ? accuracy * 100 : 0.0;
    }
    
    /**
     * 获取学习优化建议
     * 基于历史反馈数据生成优化建议
     */
    public List<Map<String, Object>> getLearningSuggestions() {
        List<Map<String, Object>> suggestions = new ArrayList<>();
        
        // 1. 获取错误率高的垃圾
        List<Map<String, Object>> highErrorItems = getGarbageForOptimization(3L, 0.3);
        
        for (Map<String, Object> item : highErrorItems) {
            Map<String, Object> suggestion = new HashMap<>();
            suggestion.put("type", "HIGH_ERROR_RATE");
            suggestion.put("garbageName", item.get("garbageName"));
            suggestion.put("currentCategory", item.get("aiCategory"));
            suggestion.put("suggestedCategory", item.get("suggestedCorrectCategory"));
            suggestion.put("errorRate", item.get("errorRate"));
            suggestion.put("description", String.format(
                "垃圾 '%s' 当前被识别为 '%s'，但错误率高达 %.1f%%，建议修正为 '%s'",
                item.get("garbageName"),
                item.get("aiCategory"),
                item.get("errorRate"),
                item.get("suggestedCorrectCategory")
            ));
            suggestions.add(suggestion);
        }
        
        // 2. 获取各分类的准确率分析
        Map<String, Object> globalStats = getGlobalAccuracyStats();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> categoryStats = (List<Map<String, Object>>) globalStats.get("categoryStats");
        
        for (Map<String, Object> stat : categoryStats) {
            Double accuracy = (Double) stat.get("accuracy");
            if (accuracy < 70.0) {
                Map<String, Object> suggestion = new HashMap<>();
                suggestion.put("type", "LOW_CATEGORY_ACCURACY");
                suggestion.put("category", stat.get("category"));
                suggestion.put("accuracy", accuracy);
                suggestion.put("description", String.format(
                    "分类 '%s' 的识别准确率仅为 %.1f%%，建议优化该分类的训练数据",
                    stat.get("category"),
                    accuracy
                ));
                suggestions.add(suggestion);
            }
        }
        
        return suggestions;
    }
    
    /**
     * 标记反馈为已处理
     */
    @Transactional
    public void markFeedbackAsProcessed(Long feedbackId) {
        Optional<RecognitionFeedback> feedbackOpt = feedbackRepository.findById(feedbackId);
        if (feedbackOpt.isPresent()) {
            RecognitionFeedback feedback = feedbackOpt.get();
            feedback.setProcessed(true);
            feedback.setProcessTime(LocalDateTime.now());
            feedbackRepository.save(feedback);
            log.info("反馈 {} 已标记为已处理", feedbackId);
        }
    }
    
    /**
     * 批量标记反馈为已处理
     */
    @Transactional
    public void batchMarkAsProcessed(List<Long> feedbackIds) {
        for (Long id : feedbackIds) {
            markFeedbackAsProcessed(id);
        }
    }
    
    /**
     * 获取未处理的反馈数量
     */
    public Long getUnprocessedFeedbackCount() {
        return (long) feedbackRepository.findByProcessedFalseOrderByCreateTimeAsc().size();
    }
}
