package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.CarbonFootprintService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.CarbonFootprintVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 碳足迹控制器
 */
@RestController
@RequestMapping("/api/carbon")
@CrossOrigin
public class CarbonFootprintController {
    
    private static final Logger log = LoggerFactory.getLogger(CarbonFootprintController.class);
    
    @Autowired
    private CarbonFootprintService carbonFootprintService;
    
    /**
     * 获取用户的碳足迹数据
     * 
     * @param userId 用户ID
     * @return 碳足迹数据
     */
    @GetMapping("/footprint")
    public CarbonFootprintVO getCarbonFootprint(@RequestParam String userId) {
        try {
            log.info("获取用户 {} 的碳足迹数据", userId);
            return carbonFootprintService.getCarbonFootprint(userId);
        } catch (Exception e) {
            log.error("获取用户 {} 的碳足迹数据失败", userId, e);
            CarbonFootprintVO errorResult = new CarbonFootprintVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("获取碳足迹数据失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 手动添加垃圾碳减排记录
     * 
     * @param userId 用户ID
     * @param garbageName 垃圾名称
     * @param weight 重量
     * @return 碳足迹数据
     */
    @PostMapping("/add")
    public CarbonFootprintVO addCarbonRecord(@RequestParam String userId,
                                           @RequestParam String garbageName,
                                           @RequestParam Double weight) {
        try {
            log.info("用户 {} 添加碳减排记录: {} {}kg", userId, garbageName, weight);
            return carbonFootprintService.addCarbonRecord(userId, garbageName, weight);
        } catch (Exception e) {
            log.error("用户 {} 添加碳减排记录失败", userId, e);
            CarbonFootprintVO errorResult = new CarbonFootprintVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("添加碳减排记录失败: " + e.getMessage());
            return errorResult;
        }
    }
}