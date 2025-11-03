package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.RecyclingReceipt;
import com.atguigu.zhinenglajifenleizhushousheji.service.RecyclingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recycling")
@CrossOrigin
public class RecyclingController {
    
    private static final Logger log = LoggerFactory.getLogger(RecyclingController.class);
    
    @Autowired
    private RecyclingService recyclingService;
    
    /**
     * 获取垃圾回收信息
     * @param garbageName 垃圾名称
     * @return 垃圾回收信息
     */
    @GetMapping("/info")
    public Map<String, Object> getGarbageRecyclingInfo(@RequestParam String garbageName) {
        Map<String, Object> result = new HashMap<>();
        try {
            GarbageInfo garbageInfo = recyclingService.getGarbageInfoByName(garbageName);
            if (garbageInfo != null) {
                result.put("success", true);
                result.put("data", garbageInfo);
            } else {
                result.put("success", false);
                result.put("errorMsg", "未找到垃圾信息");
            }
        } catch (Exception e) {
            log.error("获取垃圾 {} 回收信息失败", garbageName, e);
            result.put("success", false);
            result.put("errorMsg", "获取垃圾信息失败");
        }
        return result;
    }
    
    /**
     * 提交回收凭证
     * @param receipt 回收凭证
     * @param session HTTP会话
     * @return 提交结果
     */
    @PostMapping("/receipt")
    public Map<String, Object> submitRecyclingReceipt(@RequestBody RecyclingReceipt receipt, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        try {
            log.info("开始提交回收凭证: {}", receipt);
            Long userId = (Long) session.getAttribute("userId");
            log.info("用户ID: {}", userId);
            if (userId == null) {
                log.warn("用户未登录，无法提交回收凭证");
                result.put("success", false);
                result.put("errorMsg", "用户未登录");
                return result;
            }
            
            receipt.setUserId(userId);
            log.info("设置用户ID后的凭证信息: {}", receipt);
            RecyclingReceipt savedReceipt = recyclingService.submitRecyclingReceipt(receipt);
            log.info("保存后的凭证信息: {}", savedReceipt);
            if (savedReceipt != null) {
                result.put("success", true);
                result.put("data", savedReceipt);
            } else {
                log.error("提交回收凭证失败，savedReceipt为null");
                result.put("success", false);
                result.put("errorMsg", "提交回收凭证失败");
            }
        } catch (Exception e) {
            log.error("提交回收凭证失败，发生异常: ", e);
            result.put("success", false);
            result.put("errorMsg", "提交回收凭证失败: " + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取用户回收凭证列表
     * @param session HTTP会话
     * @return 回收凭证列表
     */
    @GetMapping("/receipts")
    public Map<String, Object> getUserRecyclingReceipts(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                result.put("success", false);
                result.put("errorMsg", "用户未登录");
                return result;
            }
            
            List<RecyclingReceipt> receipts = recyclingService.getUserRecyclingReceipts(userId);
            result.put("success", true);
            result.put("data", receipts);
        } catch (Exception e) {
            log.error("获取用户回收凭证列表失败", e);
            result.put("success", false);
            result.put("errorMsg", "获取回收凭证列表失败");
        }
        return result;
    }
}