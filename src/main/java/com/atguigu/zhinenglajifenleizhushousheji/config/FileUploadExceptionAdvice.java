package com.atguigu.zhinenglajifenleizhushousheji.config;

import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.WebRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;

@ControllerAdvice
public class FileUploadExceptionAdvice {
    
    private static final Logger log = LoggerFactory.getLogger(FileUploadExceptionAdvice.class);
    
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<GarbageRecognitionVO> handleMaxSizeException(MaxUploadSizeExceededException exc, WebRequest request) {
        log.error("文件上传大小超出限制", exc);
        GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
        errorResult.setSuccess(false);
        errorResult.setErrorMsg("文件大小超出限制，请上传小于50MB的文件");
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(errorResult);
    }
}