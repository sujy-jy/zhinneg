package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RecognitionFeedback;
import com.atguigu.zhinenglajifenleizhushousheji.service.RecognitionFeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 识别反馈控制器
 * 处理用户对AI识别结果的反馈
 */
@RestController
@RequestMapping("/api/feedback")
@CrossOrigin
public class RecognitionFeedbackController {
    
    private static final Logger log = LoggerFactory.getLogger(RecognitionFeedbackController.class);
    
    @Autowired
    private RecognitionFeedbackService feedbackService;
    
    /**
     * 提交识别反馈
     * 
     * @param request 反馈请求
     * @return 提交结果
     */
    @PostMapping("/submit")
    public Map<String, Object> submitFeedback(@RequestBody FeedbackSubmitRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            log.info("收到识别反馈请求: userId={}, garbageName={}, isCorrect={}", 
                    request.getUserId(), request.getGarbageName(), request.getIsCorrect());
            
            RecognitionFeedback feedback = feedbackService.submitFeedback(
                request.getUserId(),
                request.getGarbageName(),
                request.getAiCategory(),
                request.getIsCorrect(),
                request.getCorrectCategory(),
                request.getComment(),
                request.getRecordId(),
                request.getImageHash(),
                request.getConfidence()
            );
            
            result.put("success", true);
            result.put("data", feedback);
            result.put("message", "反馈提交成功");
        } catch (Exception e) {
            log.error("提交反馈失败", e);
            result.put("success", false);
            result.put("errorMsg", "提交反馈失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取用户的反馈历史
     * 
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 反馈历史列表
     */
    @GetMapping("/history/{userId}")
    public Map<String, Object> getUserFeedbackHistory(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> result = new HashMap<>();
        try {
            Page<RecognitionFeedback> history = feedbackService.getUserFeedbackHistory(userId, page, size);
            result.put("success", true);
            result.put("data", history);
        } catch (Exception e) {
            log.error("获取反馈历史失败", e);
            result.put("success", false);
            result.put("errorMsg", "获取反馈历史失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取特定垃圾的反馈统计
     * 
     * @param garbageName 垃圾名称
     * @return 反馈统计信息
     */
    @GetMapping("/stats/garbage")
    public Map<String, Object> getGarbageFeedbackStats(@RequestParam String garbageName) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> stats = feedbackService.getGarbageFeedbackStats(garbageName);
            result.put("success", true);
            result.put("data", stats);
        } catch (Exception e) {
            log.error("获取垃圾反馈统计失败", e);
            result.put("success", false);
            result.put("errorMsg", "获取统计失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取全局准确率统计
     * 
     * @return 全局统计信息
     */
    @GetMapping("/stats/global")
    public Map<String, Object> getGlobalAccuracyStats() {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> stats = feedbackService.getGlobalAccuracyStats();
            result.put("success", true);
            result.put("data", stats);
        } catch (Exception e) {
            log.error("获取全局统计失败", e);
            result.put("success", false);
            result.put("errorMsg", "获取统计失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取学习优化建议
     * 
     * @return 优化建议列表
     */
    @GetMapping("/suggestions")
    public Map<String, Object> getLearningSuggestions() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> suggestions = feedbackService.getLearningSuggestions();
            result.put("success", true);
            result.put("data", suggestions);
        } catch (Exception e) {
            log.error("获取学习建议失败", e);
            result.put("success", false);
            result.put("errorMsg", "获取建议失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取需要优化的垃圾列表
     * 
     * @param minSamples 最小样本数
     * @param errorThreshold 错误率阈值
     * @return 需要优化的垃圾列表
     */
    @GetMapping("/optimization-list")
    public Map<String, Object> getGarbageForOptimization(
            @RequestParam(defaultValue = "3") Long minSamples,
            @RequestParam(defaultValue = "0.3") Double errorThreshold) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> list = feedbackService.getGarbageForOptimization(minSamples, errorThreshold);
            result.put("success", true);
            result.put("data", list);
        } catch (Exception e) {
            log.error("获取优化列表失败", e);
            result.put("success", false);
            result.put("errorMsg", "获取列表失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取用户的反馈准确率
     * 
     * @param userId 用户ID
     * @return 准确率信息
     */
    @GetMapping("/accuracy/{userId}")
    public Map<String, Object> getUserFeedbackAccuracy(@PathVariable String userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Double accuracy = feedbackService.getUserFeedbackAccuracy(userId);
            Map<String, Object> data = new HashMap<>();
            data.put("userId", userId);
            data.put("accuracy", accuracy);
            result.put("success", true);
            result.put("data", data);
        } catch (Exception e) {
            log.error("获取用户准确率失败", e);
            result.put("success", false);
            result.put("errorMsg", "获取准确率失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 标记反馈为已处理（管理员接口）
     * 
     * @param feedbackId 反馈ID
     * @return 操作结果
     */
    @PostMapping("/mark-processed/{feedbackId}")
    public Map<String, Object> markFeedbackAsProcessed(@PathVariable Long feedbackId) {
        Map<String, Object> result = new HashMap<>();
        try {
            feedbackService.markFeedbackAsProcessed(feedbackId);
            result.put("success", true);
            result.put("message", "标记成功");
        } catch (Exception e) {
            log.error("标记反馈失败", e);
            result.put("success", false);
            result.put("errorMsg", "标记失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取未处理反馈数量（管理员接口）
     * 
     * @return 未处理数量
     */
    @GetMapping("/unprocessed-count")
    public Map<String, Object> getUnprocessedCount() {
        Map<String, Object> result = new HashMap<>();
        try {
            Long count = feedbackService.getUnprocessedFeedbackCount();
            Map<String, Long> data = new HashMap<>();
            data.put("count", count);
            result.put("success", true);
            result.put("data", data);
        } catch (Exception e) {
            log.error("获取未处理数量失败", e);
            result.put("success", false);
            result.put("errorMsg", "获取失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 反馈提交请求DTO
     */
    public static class FeedbackSubmitRequest {
        private String userId;
        private String garbageName;
        private String aiCategory;
        private Boolean isCorrect;
        private String correctCategory;
        private String comment;
        private Long recordId;
        private String imageHash;
        private Double confidence;
        
        // Getters and Setters
        public String getUserId() {
            return userId;
        }
        
        public void setUserId(String userId) {
            this.userId = userId;
        }
        
        public String getGarbageName() {
            return garbageName;
        }
        
        public void setGarbageName(String garbageName) {
            this.garbageName = garbageName;
        }
        
        public String getAiCategory() {
            return aiCategory;
        }
        
        public void setAiCategory(String aiCategory) {
            this.aiCategory = aiCategory;
        }
        
        public Boolean getIsCorrect() {
            return isCorrect;
        }
        
        public void setIsCorrect(Boolean isCorrect) {
            this.isCorrect = isCorrect;
        }
        
        public String getCorrectCategory() {
            return correctCategory;
        }
        
        public void setCorrectCategory(String correctCategory) {
            this.correctCategory = correctCategory;
        }
        
        public String getComment() {
            return comment;
        }
        
        public void setComment(String comment) {
            this.comment = comment;
        }
        
        public Long getRecordId() {
            return recordId;
        }
        
        public void setRecordId(Long recordId) {
            this.recordId = recordId;
        }
        
        public String getImageHash() {
            return imageHash;
        }
        
        public void setImageHash(String imageHash) {
            this.imageHash = imageHash;
        }
        
        public Double getConfidence() {
            return confidence;
        }
        
        public void setConfidence(Double confidence) {
            this.confidence = confidence;
        }
    }
}
