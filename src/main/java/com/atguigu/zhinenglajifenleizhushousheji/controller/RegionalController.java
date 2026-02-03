package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.RegionalService;
import jakarta.servlet.http.HttpSession;
import com.atguigu.zhinenglajifenleizhushousheji.vo.RegionalVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/regional")
@CrossOrigin
public class RegionalController {
    
    private static final Logger log = LoggerFactory.getLogger(RegionalController.class);
    
    @Autowired
    private RegionalService regionalService;
    
    // HttpSession 在方法参数中按需传入，避免注入 javax.* 导致 JDK17 环境不兼容
    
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
     * 管理员获取本社区待处理预约
     */
    @GetMapping("/appointments/pending")
    public Map<String, Object> getPendingAppointmentsForAdmin(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long adminUserId = (Long) session.getAttribute("userId");
            String role = (String) session.getAttribute("role");
            if (adminUserId == null) {
                throw new IllegalStateException("用户未登录");
            }
            if (role == null || !"COMMUNITY_ADMIN".equals(role)) {
                throw new IllegalStateException("无权限");
            }
            result.put("success", true);
            result.put("data", regionalService.getPendingAppointmentsForCommunityAdmin(adminUserId));
            return result;
        } catch (Exception e) {
            log.error("获取管理员待处理预约失败", e);
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
            result.put("message", e.getMessage());
            return result;
        }
    }
    
    /** 审批通过 */
    @PostMapping("/appointments/{id}/approve")
    public Map<String, Object> approveAppointment(@PathVariable Long id, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long adminUserId = (Long) session.getAttribute("userId");
            String role = (String) session.getAttribute("role");
            if (adminUserId == null) {
                throw new IllegalStateException("用户未登录");
            }
            if (role == null || !"COMMUNITY_ADMIN".equals(role)) {
                throw new IllegalStateException("无权限");
            }
            boolean success = regionalService.approveAppointment(adminUserId, id);
            result.put("success", success);
            result.put("data", success);
            if (!success) {
                result.put("errorMsg", "审批通过失败");
                result.put("message", "审批通过失败");
            }
            return result;
        } catch (Exception e) {
            log.error("审批通过失败", e);
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
            result.put("message", e.getMessage());
            return result;
        }
    }
    
    /** 审批拒绝 */
    @PostMapping("/appointments/{id}/reject")
    public Map<String, Object> rejectAppointment(@PathVariable Long id, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long adminUserId = (Long) session.getAttribute("userId");
            String role = (String) session.getAttribute("role");
            if (adminUserId == null) {
                throw new IllegalStateException("用户未登录");
            }
            if (role == null || !"COMMUNITY_ADMIN".equals(role)) {
                throw new IllegalStateException("无权限");
            }
            boolean success = regionalService.rejectAppointment(adminUserId, id);
            result.put("success", success);
            result.put("data", success);
            if (!success) {
                result.put("errorMsg", "审批拒绝失败");
                result.put("message", "审批拒绝失败");
            }
            return result;
        } catch (Exception e) {
            log.error("审批拒绝失败", e);
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
            result.put("message", e.getMessage());
            return result;
        }
    }
    
    /** 完成投放（生成记录用于统计） */
    @PostMapping("/appointments/{id}/complete")
    public Map<String, Object> completeAppointment(@PathVariable Long id, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long adminUserId = (Long) session.getAttribute("userId");
            String role = (String) session.getAttribute("role");
            if (adminUserId == null) {
                throw new IllegalStateException("用户未登录");
            }
            if (role == null || !"COMMUNITY_ADMIN".equals(role)) {
                throw new IllegalStateException("无权限");
            }
            boolean success = regionalService.completeAppointment(adminUserId, id);
            result.put("success", success);
            result.put("data", success);
            if (!success) {
                result.put("errorMsg", "完成投放失败");
                result.put("message", "完成投放失败");
            }
            return result;
        } catch (Exception e) {
            log.error("完成投放失败", e);
            result.put("success", false);
            result.put("errorMsg", e.getMessage());
            result.put("message", e.getMessage());
            return result;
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
    public Map<String, Object> createAppointment(@RequestParam String userId,
                                   @RequestParam Long disposalPointId,
                                   @RequestParam String appointmentTimeStr,
                                   @RequestParam String garbageType) {
        Map<String, Object> result = new HashMap<>();
        try {
            log.info("用户 {} 在投放点 {} 创建预约，时间: {}，垃圾类型: {}", 
                    userId, disposalPointId, appointmentTimeStr, garbageType);
            
            LocalDateTime appointmentTime = LocalDateTime.parse(appointmentTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            boolean success = regionalService.createAppointment(userId, disposalPointId, appointmentTime, garbageType);
            result.put("success", success);
            result.put("data", success);
            if (!success) {
                result.put("errorMsg", "预约失败");
                result.put("message", "预约失败");
            }
            return result;
        } catch (Exception e) {
            log.error("创建预约失败", e);
            result.put("success", false);
            result.put("errorMsg", "创建预约失败: " + e.getMessage());
            result.put("message", "创建预约失败: " + e.getMessage());
            return result;
        }
    }
    
    /**
     * 取消预约
     * 
     * @param appointmentId 预约ID
     * @return 是否成功
     */
    @DeleteMapping("/appointment/{appointmentId}")
    public Map<String, Object> cancelAppointment(@PathVariable Long appointmentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            log.info("取消预约，预约ID: {}", appointmentId);
            boolean success = regionalService.cancelAppointment(appointmentId);
            result.put("success", success);
            result.put("data", success);
            if (!success) {
                result.put("errorMsg", "取消预约失败");
                result.put("message", "取消预约失败");
            }
            return result;
        } catch (Exception e) {
            log.error("取消预约失败", e);
            result.put("success", false);
            result.put("errorMsg", "取消预约失败: " + e.getMessage());
            result.put("message", "取消预约失败: " + e.getMessage());
            return result;
        }
    }
}
