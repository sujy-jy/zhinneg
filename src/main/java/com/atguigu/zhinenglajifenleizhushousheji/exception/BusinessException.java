package com.atguigu.zhinenglajifenleizhushousheji.exception;

// 业务异常类
// 用于处理业务逻辑中的错误，比如参数验证失败、业务规则违反等
// 继承自RuntimeException，不需要显式捕获
public class BusinessException extends RuntimeException {
    
    // 构造方法，传入错误消息
    public BusinessException(String message) {
        super(message);
    }
    
    // 构造方法，传入错误消息和异常原因
    // 用于包装底层异常，保留异常链
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}