package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.ExportService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.OutputStream;

@RestController
@RequestMapping("/api/export")
@CrossOrigin // 移除origins参数，使用全局CORS配置
public class ExportController {
    
    private static final Logger log = LoggerFactory.getLogger(ExportController.class);

    @Autowired
    private ExportService exportService;

    /**
     * 导出识别记录为Excel文件
     *
     * @param userId 用户ID
     * @param response HTTP响应对象
     * @throws IOException IO异常
     */
    @GetMapping("/records/{userId}")
    public void exportRecords(@PathVariable String userId, HttpServletResponse response) throws IOException {
        try {
            // 调用服务获取Excel字节数据
            byte[] excelData = exportService.exportRecordsToExcel(userId);
            
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=garbage_records.xlsx");
            
            // 写入响应流
            OutputStream outputStream = response.getOutputStream();
            outputStream.write(excelData);
            outputStream.flush();
            outputStream.close();
        } catch (Exception e) {
            log.error("导出记录失败", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "导出记录失败: " + e.getMessage());
        }
    }
}