package com.atguigu.zhinenglajifenleizhushousheji.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

// 全局异常处理器
// 统一处理所有控制器的异常，返回标准化的错误响应
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    // 处理业务异常
    // 业务异常通常是业务逻辑验证失败，直接返回错误消息
    @ExceptionHandler(BusinessException.class)
    public Map<String, Object> handleBusinessException(BusinessException e) {
        log.error("业务异常", e);
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("errorMsg", e.getMessage());
        result.put("message", e.getMessage());
        result.put("code", "BUSINESS_ERROR");
        return result;
    }

    // 处理状态异常
    // 比如对象状态不符合操作要求
    @ExceptionHandler(IllegalStateException.class)
    public Map<String, Object> handleIllegalStateException(IllegalStateException e) {
        log.error("状态异常", e);
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("errorMsg", e.getMessage());
        result.put("message", e.getMessage());
        result.put("code", "ILLEGAL_STATE");
        return result;
    }

    // 处理参数异常
    // 比如方法参数验证失败
    @ExceptionHandler(IllegalArgumentException.class)
    public Map<String, Object> handleIllegalArgumentException(IllegalArgumentException e) {
        log.error("参数异常", e);
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("errorMsg", e.getMessage());
        result.put("message", e.getMessage());
        result.put("code", "ILLEGAL_ARGUMENT");
        return result;
    }
    
    // 处理系统异常
    // 兜底异常处理，防止未捕获的异常导致接口返回500
    @ExceptionHandler(Exception.class)
    public Map<String, Object> handleException(Exception e) {
        log.error("系统异常", e);
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("errorMsg", "系统异常，请联系管理员");
        result.put("message", "系统异常，请联系管理员");
        result.put("code", "SYSTEM_ERROR");
        return result;
    }
}
