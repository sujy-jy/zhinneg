package com.atguigu.zhinenglajifenleizhushousheji.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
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
