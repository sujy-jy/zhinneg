package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.service.GarbageInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 垃圾信息控制器
 */
@RestController
@RequestMapping("/api/garbage-info")
@CrossOrigin
public class GarbageInfoController {
    
    private static final Logger log = LoggerFactory.getLogger(GarbageInfoController.class);
    
    @Autowired
    private GarbageInfoService garbageInfoService;
    
    /**
     * 获取最常见的未知垃圾统计
     *
     * @param limit 返回结果数量限制，默认为10
     * @return 未知垃圾统计列表
     */
    @GetMapping("/unknown-statistics")
    public Map<String, Integer> getUnknownGarbageStatistics(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        try {
            log.info("获取未知垃圾统计，限制数量: {}", limit);
            return garbageInfoService.getMostCommonUnknownGarbages(limit);
        } catch (Exception e) {
            log.error("获取未知垃圾统计失败", e);
            return Map.of("error", -1);
        }
    }
    
    /**
     * 估算垃圾的碳减排系数
     *
     * @param garbageName 垃圾名称
     * @return 估算的碳减排系数
     */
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