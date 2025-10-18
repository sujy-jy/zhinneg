package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.service.RecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
@CrossOrigin // 移除origins参数，使用全局CORS配置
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
    public List<GarbageRecord> getRecordsByUserId(@PathVariable String userId) {
        return recordService.findAllRecordsByUserId(userId);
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