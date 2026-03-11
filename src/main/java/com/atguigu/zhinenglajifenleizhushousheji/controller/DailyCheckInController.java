package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DailyCheckIn;
import com.atguigu.zhinenglajifenleizhushousheji.service.DailyCheckInService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

/**
 * 每日签到控制器
 */
@RestController
@RequestMapping("/api/checkin")
@CrossOrigin
public class DailyCheckInController {

    private static final Logger log = LoggerFactory.getLogger(DailyCheckInController.class);

    @Autowired
    private DailyCheckInService dailyCheckInService;

    /**
     * 用户签到
     */
    @PostMapping
    public ResponseEntity<?> checkIn(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录"));
            }

            Map<String, Object> result = dailyCheckInService.checkIn(userId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("签到失败", e);
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", "签到失败: " + e.getMessage()));
        }
    }

    /**
     * 获取签到状态
     */
    @GetMapping("/status")
    public ResponseEntity<?> getCheckInStatus(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录"));
            }

            Map<String, Object> status = dailyCheckInService.getCheckInStatus(userId);
            status.put("success", true);
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            log.error("获取签到状态失败", e);
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", "获取签到状态失败"));
        }
    }

    /**
     * 获取签到历史
     */
    @GetMapping("/history")
    public ResponseEntity<?> getCheckInHistory(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录"));
            }

            List<DailyCheckIn> history = dailyCheckInService.getCheckInHistory(userId);
            return ResponseEntity.ok(Map.of("success", true, "data", history));
        } catch (Exception e) {
            log.error("获取签到历史失败", e);
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", "获取签到历史失败"));
        }
    }
}
