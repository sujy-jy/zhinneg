package com.atguigu.zhinenglajifenleizhushousheji.utils;

import com.alibaba.excel.EasyExcel;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.OutputStream;
import java.util.List;

public class ExcelUtils {
    
    private static final Logger log = LoggerFactory.getLogger(ExcelUtils.class);
    
    /**
     * 导出垃圾分类记录到Excel
     *
     * @param records 记录列表
     * @param outputStream 输出流
     */
    public static void exportGarbageRecordsToExcel(List<GarbageRecord> records, OutputStream outputStream) {
        try {
            EasyExcel.write(outputStream, GarbageRecord.class)
                    .sheet("垃圾分类记录")
                    .doWrite(records);
        } catch (Exception e) {
            log.error("导出Excel失败", e);
            throw new RuntimeException("导出Excel失败", e);
        }
    }
}