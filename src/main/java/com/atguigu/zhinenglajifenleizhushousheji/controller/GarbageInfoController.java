package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.GarbageInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// 垃圾信息相关接口，处理未知垃圾统计和碳减排估算
@RestController
@RequestMapping("/api/garbage-info")
@CrossOrigin
public class GarbageInfoController {
    
    private static final Logger log = LoggerFactory.getLogger(GarbageInfoController.class);
    
    @Autowired
    private GarbageInfoService garbageInfoService;
    
    // 获取最常见的未知垃圾统计
    // 前端用这个数据来展示用户经常搜索但识别失败的垃圾
    @GetMapping("/unknown-statistics")
    public Map<String, Integer> getUnknownGarbageStatistics(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        try {
            log.info("获取未知垃圾统计，限制数量: {}", limit);
            return garbageInfoService.getMostCommonUnknownGarbages(limit);
        } catch (Exception e) {
            log.error("获取未知垃圾统计失败", e);
            // 这里返回错误标记，前端会做相应处理
            return Map.of("error", -1);
        }
    }
    
    // 估算垃圾的碳减排系数
    // 注意：这个估算结果仅供参考，不是精确值
    @GetMapping("/estimate-carbon")
    public Map<String, Object> estimateCarbonReduction(@RequestParam("garbageName") String garbageName) {
        try {
            log.info("估算垃圾 {} 的碳减排系数", garbageName);
            Double estimatedCoefficient = garbageInfoService.estimateCarbonReductionCoefficient(garbageName);
            
            return Map.of(
                "success", true,
                "garbageName", garbageName,
                "carbonReductionCoefficient", estimatedCoefficient != null ? estimatedCoefficient : 0.0,
                "unit", "个"
            );
        } catch (Exception e) {
            log.error("估算垃圾 {} 的碳减排系数失败", garbageName, e);
            return Map.of(
                "success", false,
                "errorMsg", "估算失败: " + e.getMessage()
            );
        }
    }
}