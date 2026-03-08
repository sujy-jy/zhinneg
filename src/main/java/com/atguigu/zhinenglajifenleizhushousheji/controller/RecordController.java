package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.service.RecordService;
import com.atguigu.zhinenglajifenleizhushousheji.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/records")
@CrossOrigin
public class RecordController {

    @Autowired
    private RecordService recordService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 从请求头中获取用户ID
     */
    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtUtil.validateToken(token)) {
                return jwtUtil.extractUserId(token);
            }
        }
        return null;
    }

    /**
     * 保存垃圾分类记录
     *
     * @param record 记录信息
     * @return 保存后的记录
     */
    @PostMapping("/save")
    public GarbageRecord saveRecord(@RequestBody GarbageRecord record, HttpSession session) {
        try {
            // 从session中获取用户ID
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                // 如果session中没有userId，尝试从record中获取
                if (record.getUserId() != null && !record.getUserId().isEmpty()) {
                    // 如果record中已经有userId，直接使用
                    // 这是为了兼容前端直接传递userId的情况
                } else {
                    // 如果都没有，使用匿名用户
                    record.setUserId("anonymous");
                }
            } else {
                record.setUserId(userId.toString());
            }
            
            return recordService.saveRecord(record);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * 获取用户的识别记录
     *
     * @param userId 用户ID
     * @return 识别记录列表
     */
    @GetMapping("/user/{userId}")
    public Page<GarbageRecord> getRecordsByUserId(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return recordService.findRecordsByUserId(userId, page, size);
    }

    /**
     * 删除识别记录
     *
     * @param recordId 记录ID
     */
    @DeleteMapping("/{recordId}")
    public void deleteRecord(@PathVariable Long recordId) {
        recordService.deleteRecordById(recordId);
    }

    /**
     * 为用户增加环保积分
     *
     * @param points 积分数量
     * @param source 积分来源
     * @param request HTTP请求
     * @return 操作结果
     */
    @PostMapping("/add-points")
    public String addPoints(
            @RequestParam Integer points,
            @RequestParam(defaultValue = "游戏奖励") String source,
            HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            if (userId == null) {
                return "用户未登录";
            }

            recordService.addPointsToUser(userId, points);
            System.out.println("[RecordController] 为用户 " + userId + " 增加 " + points + " 积分，来源: " + source);
            return "积分增加成功";
        } catch (Exception e) {
            e.printStackTrace();
            return "积分增加失败: " + e.getMessage();
        }
    }
}