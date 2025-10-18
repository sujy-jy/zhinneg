package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.config.SystemConfig;
import com.atguigu.zhinenglajifenleizhushousheji.service.SystemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/system")
@CrossOrigin // 移除origins参数，使用全局CORS配置
public class SystemController {
    
    private static final Logger log = LoggerFactory.getLogger(SystemController.class);

    @Autowired
    private SystemService systemService;

    /**
     * 检查系统状态
     *
     * @return 系统状态信息
     */
    @GetMapping("/status")
    public String checkSystemStatus() {
        return "系统运行正常";
    }
    
    /**
     * 清理缓存
     *
     * @return 清理结果
     */
    @PostMapping("/clean-cache")
    public String cleanCache() {
        return systemService.cleanCache();
    }
    
    /**
     * 检查版本更新
     *
     * @return 版本信息
     */
    @GetMapping("/version")
    public String checkVersion() {
        return systemService.checkVersion();
    }
    
    /**
     * 获取系统配置
     *
     * @return 系统配置
     */
    @GetMapping("/config")
    public SystemConfig getSystemConfig() {
        return systemService.getSystemConfig();
    }
    
    /**
     * 更新图像识别置信度阈值
     *
     * @param threshold 置信度阈值
     * @return 更新结果
     */
    @PostMapping("/update-threshold")
    public String updateConfidenceThreshold(@RequestParam Double threshold) {
        return systemService.updateConfidenceThreshold(threshold);
    }
}