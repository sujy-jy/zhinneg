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

@RestController
@RequestMapping("/api/search")
@CrossOrigin // 移除origins参数，使用全局CORS配置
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
                recognitionResults.add(recognitionResult);
            }
            
            result.setResults(recognitionResults);
            return result;
        } catch (Exception e) {
            log.error("文本搜索失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("文本搜索失败: " + e.getMessage());
            return errorResult;
        }
    }
}