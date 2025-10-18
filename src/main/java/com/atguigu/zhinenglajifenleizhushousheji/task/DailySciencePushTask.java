package com.atguigu.zhinenglajifenleizhushousheji.task;

import com.atguigu.zhinenglajifenleizhushousheji.service.ScienceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DailySciencePushTask {
    
    private static final Logger log = LoggerFactory.getLogger(DailySciencePushTask.class);
    
    @Autowired
    private ScienceService scienceService;
    
    /**
     * 每日推送科普信息
     * 每天早上8:30执行
     */
    @Scheduled(cron = "0 30 8 * * ?")
    public void dailySciencePush() {
        try {
            log.info("开始执行每日科普推送任务");
            // 执行推送逻辑
            scienceService.dailyPush();
            log.info("每日科普推送任务执行完成");
        } catch (Exception e) {
            log.error("每日科普推送任务执行失败", e);
        }
    }
}