package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.service.RecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/records")
@CrossOrigin
public class RecordController {

    @Autowired
    private RecordService recordService;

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