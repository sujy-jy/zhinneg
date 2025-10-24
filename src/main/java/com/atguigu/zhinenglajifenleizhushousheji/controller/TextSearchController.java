package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.service.TextSearchService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 文本搜索控制器
 */
@RestController
@RequestMapping("/api/search")
@CrossOrigin
public class TextSearchController {
    
    private static final Logger log = LoggerFactory.getLogger(TextSearchController.class);
    
    @Autowired
    private TextSearchService textSearchService;
    
    /**
     * 文本搜索垃圾分类
     *
     * @param keyword 搜索关键词
     * @param userId  用户ID
     * @return 搜索结果
     */
    @GetMapping("/text")
    public GarbageRecognitionVO searchText(@RequestParam("keyword") String keyword,
                                           @RequestParam(value = "userId", defaultValue = "anonymous") String userId) {
        try {
            List<GarbageInfo> garbageInfos = textSearchService.searchByText(keyword);
            
            GarbageRecognitionVO result = new GarbageRecognitionVO();
            result.setSuccess(true);
            
            List<GarbageRecognitionVO.RecognitionResult> recognitionResults = new ArrayList<>();
            for (GarbageInfo info : garbageInfos) {
                GarbageRecognitionVO.RecognitionResult recognitionResult = new GarbageRecognitionVO.RecognitionResult();
                recognitionResult.setName(info.getName());
                recognitionResult.setCategory(info.getCategory());
                recognitionResult.setConfidence(0.95); // 文本搜索结果置信度设为固定值
                recognitionResult.setSuggestion(info.getProcessingMethod());
                recognitionResult.setCarbonReductionCoefficient(info.getCarbonReductionCoefficient());
                recognitionResult.setUnit(info.getUnit());
                recognitionResults.add(recognitionResult);
            }
            
            result.setResults(recognitionResults);
            
            // 保存搜索记录，用于碳足迹计算
            if (!garbageInfos.isEmpty()) {
                GarbageInfo firstResult = garbageInfos.get(0);
                textSearchService.saveSearchRecord(userId, firstResult, keyword);
            } else {
                // 如果没有找到匹配的垃圾信息，也要保存记录
                textSearchService.saveSearchRecordForUnknownGarbage(userId, keyword, keyword);
                result.setGarbageName(keyword);
                result.setCategory("未知");
                result.setDescription("暂无该垃圾的详细信息");
                result.setProcessingMethod("请根据垃圾类型合理投放");
            }
            
            return result;
        } catch (Exception e) {
            log.error("文本搜索失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("文本搜索失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 按分类搜索
     *
     * @param category 分类
     * @param keyword  关键词
     * @param userId   用户ID
     * @return 搜索结果
     */
    @GetMapping("/category")
    public GarbageRecognitionVO searchByCategory(@RequestParam("category") String category,
                                                 @RequestParam(value = "keyword", required = false) String keyword,
                                                 @RequestParam(value = "userId", defaultValue = "anonymous") String userId) {
        try {
            List<GarbageInfo> garbageInfos = textSearchService.searchByCategory(category, keyword);
            
            GarbageRecognitionVO result = new GarbageRecognitionVO();
            result.setSuccess(true);
            
            List<GarbageRecognitionVO.RecognitionResult> recognitionResults = new ArrayList<>();
            for (GarbageInfo info : garbageInfos) {
                GarbageRecognitionVO.RecognitionResult recognitionResult = new GarbageRecognitionVO.RecognitionResult();
                recognitionResult.setName(info.getName());
                recognitionResult.setCategory(info.getCategory());
                recognitionResult.setConfidence(0.95);
                recognitionResult.setSuggestion(info.getProcessingMethod());
                recognitionResult.setCarbonReductionCoefficient(info.getCarbonReductionCoefficient());
                recognitionResult.setUnit(info.getUnit());
                recognitionResults.add(recognitionResult);
            }
            
            result.setResults(recognitionResults);
            
            // 保存搜索记录，用于碳足迹计算
            if (!garbageInfos.isEmpty()) {
                GarbageInfo firstResult = garbageInfos.get(0);
                textSearchService.saveSearchRecord(userId, firstResult, keyword != null ? keyword : category);
            } else {
                // 如果没有找到匹配的垃圾信息，也要保存记录
                String searchKeyword = keyword != null ? keyword : category;
                textSearchService.saveSearchRecordForUnknownGarbage(userId, searchKeyword, searchKeyword);
                result.setGarbageName(searchKeyword);
                result.setCategory("未知");
                result.setDescription("暂无该垃圾的详细信息");
                result.setProcessingMethod("请根据垃圾类型合理投放");
            }
            
            return result;
        } catch (Exception e) {
            log.error("按分类搜索失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("按分类搜索失败: " + e.getMessage());
            return errorResult;
        }
    }
}