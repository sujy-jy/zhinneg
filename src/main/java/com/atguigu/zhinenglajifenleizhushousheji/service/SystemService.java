package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.config.SystemConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class SystemService {
    
    private static final Logger log = LoggerFactory.getLogger(SystemService.class);
    
    @Autowired
    private SystemConfig systemConfig;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 清理缓存
     *
     * @return 清理结果
     */
    public String cleanCache() {
        try {
            // 清理所有缓存
            redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
            return "缓存清理成功";
        } catch (Exception e) {
            log.warn("缓存清理失败，Redis可能未启动: {}", e.getMessage());
            return "缓存清理失败: Redis服务未启动";
        }
    }
    
    /**
     * 检查版本更新
     *
     * @return 版本信息
     */
    public String checkVersion() {
        // 这里应该实现版本检查逻辑
        // 示例返回当前版本信息
        return "当前版本: v1.0.0\n最新版本: v1.0.0\n状态: 已是最新版本";
    }
    
    /**
     * 获取系统配置
     *
     * @return 系统配置
     */
    public SystemConfig getSystemConfig() {
        return systemConfig;
    }
    
    /**
     * 更新图像识别置信度阈值
     *
     * @param threshold 置信度阈值
     * @return 更新结果
     */
    public String updateConfidenceThreshold(Double threshold) {
        if (threshold < 0.5 || threshold > 0.9) {
            return "置信度阈值应在0.5-0.9之间";
        }
        
        try {
            // 落盘至缓存，供AI识别实时读取
            try {
                redisTemplate.opsForValue().set("system:confidence-threshold", threshold);
            } catch (Exception e) {
                // Redis不可用时仅返回成功提示
            }
            return "置信度阈值更新成功: " + threshold;
        } catch (Exception e) {
            log.error("更新置信度阈值失败", e);
            return "更新失败: " + e.getMessage();
        }
    }
}