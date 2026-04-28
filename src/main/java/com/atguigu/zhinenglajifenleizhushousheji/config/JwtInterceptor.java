package com.atguigu.zhinenglajifenleizhushousheji.config;

import com.atguigu.zhinenglajifenleizhushousheji.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// JWT 拦截器，用于验证超级管理员权限
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 对于OPTIONS请求直接放行
        // 因为前端跨域请求会先发送OPTIONS预检请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 从请求头获取Token
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            // 验证Token有效性
            if (jwtUtil.validateToken(token)) {
                // 提取角色信息
                String role = jwtUtil.extractRole(token);
                // 只有超级管理员可以访问
                if ("SUPER_ADMIN".equals(role)) {
                    return true;
                }
            }
        }
        
        // 未授权或Token无效
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\": 401, \"msg\": \"未授权或Token无效\", \"data\": null}");
        return false;
    }
}
