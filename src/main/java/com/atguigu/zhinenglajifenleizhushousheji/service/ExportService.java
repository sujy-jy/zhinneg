package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.utils.ExcelUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ExportService {
    
    private static final Logger log = LoggerFactory.getLogger(ExportService.class);
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 导出用户垃圾分类记录为Excel
     *
     * @param userId 用户ID
     * @return Excel字节数组
     */
    public byte[] exportRecordsToExcel(String userId) {
        try {
            List<GarbageRecord> records = recordService.findAllRecordsByUserId(userId);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ExcelUtils.exportGarbageRecordsToExcel(records, outputStream);
            
            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("导出记录到Excel失败", e);
            throw new RuntimeException("导出记录到Excel失败: " + e.getMessage());
        }
    }
}