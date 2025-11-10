package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.service.RecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/records")
@CrossOrigin
public class RecordController {

    @Autowired
    private RecordService recordService;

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
}