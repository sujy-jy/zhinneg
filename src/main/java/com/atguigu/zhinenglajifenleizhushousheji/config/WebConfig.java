package com.atguigu.zhinenglajifenleizhushousheji.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;

// Web配置类，处理跨域、资源映射和拦截器配置
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    // 配置跨域请求
    // 允许所有来源的请求，支持常见的HTTP方法
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*") // 使用allowedOriginPatterns而不是allowedOrigins，支持通配符
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true); // 允许携带凭证，用于session和cookie
    }

    // 配置资源处理器
    // 映射上传文件目录，使前端可以直接访问上传的文件
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 上传目录路径：项目根目录下的uploads文件夹
        Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads");
        String location = uploadDir.toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }

    @Autowired
    private JwtInterceptor jwtInterceptor;

    // 配置拦截器
    // 对超级管理员的接口进行JWT验证
    @Override
    public void addInterceptors(org.springframework.web.servlet.config.annotation.InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/super/admin/**") // 拦截超级管理员相关接口
                .excludePathPatterns("/api/super/admin/login"); // 登录接口不拦截
    }
    
    // 配置Cookie序列化器
    // 用于session共享和跨域Cookie
    @Bean
    public CookieSerializer cookieSerializer() {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        serializer.setCookieName("JSESSIONID"); // Cookie名称
        serializer.setCookiePath("/"); // Cookie路径
        serializer.setDomainNamePattern("^.+?\\.(\\w+\\.[a-z]+)$"); // 域名模式，支持子域名
        return serializer;
    }
}
