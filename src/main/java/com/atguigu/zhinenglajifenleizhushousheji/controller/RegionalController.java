package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.RegionalService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.RegionalVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/regional")
@CrossOrigin
public class RegionalController {
    
    private static final Logger log = LoggerFactory.getLogger(RegionalController.class);
    
    @Autowired
    private RegionalService regionalService;
    
    /**
     * 获取区域化垃圾分类信息
     * 
     * @param regionName 区域名称
     * @param userId 用户ID
     * @return 区域化信息
     */
    @GetMapping("/info")
    public RegionalVO getRegionalInfo(@RequestParam String regionName,
                                     @RequestParam(required = false, defaultValue = "anonymous") String userId) {
        try {
            log.info("获取区域 {} 的垃圾分类信息，用户ID: {}", regionName, userId);
            return regionalService.getRegionalInfo(regionName, userId);
        } catch (Exception e) {
            log.error("获取区域化信息失败", e);
            RegionalVO errorResult = new RegionalVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("获取区域化信息失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 创建预约
     * 
     * @param userId 用户ID
     * @param disposalPointId 投放点ID
     * @param appointmentTimeStr 预约时间字符串
     * @param garbageType 垃圾类型
     * @return 是否成功
     */
    @PostMapping("/appointment")
    public boolean createAppointment(@RequestParam String userId,
                                   @RequestParam Long disposalPointId,
                                   @RequestParam String appointmentTimeStr,
                                   @RequestParam String garbageType) {
        try {
            log.info("用户 {} 在投放点 {} 创建预约，时间: {}，垃圾类型: {}", 
                    userId, disposalPointId, appointmentTimeStr, garbageType);
            
            LocalDateTime appointmentTime = LocalDateTime.parse(appointmentTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            return regionalService.createAppointment(userId, disposalPointId, appointmentTime, garbageType);
        } catch (Exception e) {
            log.error("创建预约失败", e);
            return false;
        }
    }
    
    /**
     * 取消预约
     * 
     * @param appointmentId 预约ID
     * @return 是否成功
     */
    @DeleteMapping("/appointment/{appointmentId}")
    public boolean cancelAppointment(@PathVariable Long appointmentId) {
        try {
            log.info("取消预约，预约ID: {}", appointmentId);
            return regionalService.cancelAppointment(appointmentId);
        } catch (Exception e) {
            log.error("取消预约失败", e);
            return false;
        }
    }
}