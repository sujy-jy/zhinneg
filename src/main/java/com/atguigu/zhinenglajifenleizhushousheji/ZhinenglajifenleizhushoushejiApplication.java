package com.atguigu.zhinenglajifenleizhushousheji;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

// 智能垃圾分类助手应用主类
// 继承 SpringBootServletInitializer 是为了支持 WAR 包部署
@SpringBootApplication // 启用 Spring Boot 自动配置
@EnableScheduling // 启用定时任务，用于社区排行榜更新等
@EnableTransactionManagement // 启用事务管理
public class ZhinenglajifenleizhushoushejiApplication extends SpringBootServletInitializer {

    // 主方法，应用的入口点
    public static void main(String[] args) {
        // 设置文件编码为 UTF-8，避免中文乱码问题
        System.setProperty("file.encoding", "UTF-8");
        // 启动 Spring Boot 应用
        SpringApplication.run(ZhinenglajifenleizhushoushejiApplication.class, args);
    }
    
    // 用于 WAR 包部署时的配置
    // 当应用以 WAR 包形式部署到外部容器时，会调用此方法
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(ZhinenglajifenleizhushoushejiApplication.class);
    }

}