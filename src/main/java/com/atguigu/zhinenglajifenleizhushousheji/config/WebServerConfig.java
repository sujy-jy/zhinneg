package com.atguigu.zhinenglajifenleizhushousheji.config;

import org.springframework.boot.web.embedded.tomcat.TomcatConnectorCustomizer;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;

import jakarta.servlet.MultipartConfigElement;

/**
 * Web服务器配置类
 * 用于配置Tomcat服务器和文件上传大小限制
 */
@Configuration
public class WebServerConfig implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {

    @Bean
    public ServletWebServerFactory servletWebServerFactory() {
        TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory();
        // 设置Tomcat连接器属性
        factory.addConnectorCustomizers((TomcatConnectorCustomizer) connector -> {
            // 设置最大POST请求大小为50MB
            connector.setMaxPostSize(50 * 1024 * 1024);
            // 设置最大吞咽大小为无限制，避免因客户端取消上传而导致的问题
            connector.setProperty("maxSwallowSize", "-1");
            // 设置最大保存的POST大小
            connector.setProperty("maxSavePostSize", "50MB");
        });
        return factory;
    }

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        // 单个文件最大大小
        factory.setMaxFileSize(DataSize.ofMegabytes(50));
        // 总上传数据最大大小
        factory.setMaxRequestSize(DataSize.ofMegabytes(50));
        return factory.createMultipartConfig();
    }
    
    @Override
    public void customize(TomcatServletWebServerFactory factory) {
        factory.addConnectorCustomizers((TomcatConnectorCustomizer) connector -> {
            // 设置最大POST请求大小为50MB
            connector.setMaxPostSize(50 * 1024 * 1024);
            // 设置最大吞咽大小为无限制，避免因客户端取消上传而导致的问题
            connector.setProperty("maxSwallowSize", "-1");
            // 设置最大保存的POST大小
            connector.setProperty("maxSavePostSize", "50MB");
        });
    }
}