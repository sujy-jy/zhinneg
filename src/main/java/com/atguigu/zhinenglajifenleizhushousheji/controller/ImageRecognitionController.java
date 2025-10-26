package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.GarbageRecognitionService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;

@RestController
@RequestMapping("/api/image")
@CrossOrigin // 移除origins参数，使用全局CORS配置
public class ImageRecognitionController {
    
    private static final Logger log = LoggerFactory.getLogger(ImageRecognitionController.class);
    
    @Autowired
    private GarbageRecognitionService garbageRecognitionService;
    
    /**
     * 上传图片进行垃圾分类识别
     *
     * @param imageBase64 Base64编码的图片数据
     * @param userId      用户ID
     * @return 识别结果
     */
    @PostMapping("/recognize")
    public GarbageRecognitionVO recognizeImage(@RequestParam("imageBase64") String imageBase64,
                                               @RequestParam(value = "userId", defaultValue = "anonymous") String userId) {
        log.info("收到图像识别请求，用户ID: {}, Base64数据长度: {}", userId, imageBase64.length());
        try {
            // 检查Base64数据长度
            if (imageBase64.length() > 67 * 1024 * 1024) { // 约50MB原始数据的Base64大小
                log.warn("Base64数据过大，长度: {} 字符", imageBase64.length());
                GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
                errorResult.setSuccess(false);
                errorResult.setErrorMsg("图像数据过大，请选择较小的图片");
                return errorResult;
            }
            
            GarbageRecognitionVO result = garbageRecognitionService.recognizeGarbage(imageBase64, userId);
            log.info("图像识别请求处理完成，结果: {}", result.getSuccess() ? "成功" : "失败");
            if (result.getSuccess()) {
                log.info("识别到 {} 个垃圾物品", result.getResults() != null ? result.getResults().size() : 0);
            } else {
                log.error("识别失败: {}", result.getErrorMsg());
            }
            return result;
        } catch (Exception e) {
            log.error("图像识别失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg(e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 上传文件进行垃圾分类识别
     *
     * @param file   图片文件
     * @param userId 用户ID
     * @return 识别结果
     */
    @PostMapping("/upload")
    public GarbageRecognitionVO uploadImage(@RequestParam("file") MultipartFile file,
                                            @RequestParam(value = "userId", defaultValue = "anonymous") String userId) {
        try {
            log.info("收到文件上传请求，文件名: {}, 文件大小: {} bytes, 用户ID: {}", 
                     file.getOriginalFilename(), file.getSize(), userId);
            
            // 检查文件大小
            long maxSize = 50 * 1024 * 1024; // 50MB
            if (file.getSize() > maxSize) {
                log.warn("文件大小超出限制，文件大小: {} bytes, 最大允许: {} bytes", file.getSize(), maxSize);
                throw new IllegalArgumentException("文件大小不能超过50MB");
            }
            
            // 将文件转换为Base64字符串
            String imageBase64 = Base64.getEncoder().encodeToString(file.getBytes());
            log.info("文件转换为Base64完成，Base64字符串长度: {}", imageBase64.length());
            
            // 检查Base64数据长度
            if (imageBase64.length() > 67 * 1024 * 1024) { // 约50MB原始数据的Base64大小
                log.warn("Base64数据过大，长度: {} 字符", imageBase64.length());
                GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
                errorResult.setSuccess(false);
                errorResult.setErrorMsg("图像数据过大，请选择较小的图片");
                return errorResult;
            }
            
            return recognizeImage(imageBase64, userId);
        } catch (IllegalArgumentException e) {
            log.error("文件大小超出限制", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("文件大小超出限制: " + e.getMessage());
            return errorResult;
        } catch (MaxUploadSizeExceededException e) {
            log.error("文件大小超出限制", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("文件大小超出限制，请上传小于50MB的文件");
            return errorResult;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("文件上传失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 上传图片进行垃圾分类识别（支持JSON格式请求体）
     *
     * @param request 图像识别请求
     * @return 识别结果
     */
    @PostMapping(path = "/recognize", consumes = "application/json") // 合并路径，使用consumes区分
    public GarbageRecognitionVO recognizeImageJson(@RequestBody(required = false) ImageRecognitionRequest request) {
        try {
            String imageBase64 = request != null ? request.getImageBase64() : null;
            String userId = request != null ? request.getUserId() : "anonymous";
            
            if (imageBase64 == null || imageBase64.isEmpty()) {
                throw new IllegalArgumentException("缺少必需的参数: imageBase64");
            }
            
            // 检查Base64数据长度
            if (imageBase64.length() > 67 * 1024 * 1024) { // 约50MB原始数据的Base64大小
                log.warn("Base64数据过大，长度: {} 字符", imageBase64.length());
                GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
                errorResult.setSuccess(false);
                errorResult.setErrorMsg("图像数据过大，请选择较小的图片");
                return errorResult;
            }
            
            return garbageRecognitionService.recognizeGarbage(imageBase64, userId);
        } catch (Exception e) {
            log.error("图像识别失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg(e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 图像识别请求的数据传输对象
     */
    public static class ImageRecognitionRequest {
        private String imageBase64;
        private String userId = "anonymous";
        
        public String getImageBase64() {
            return imageBase64;
        }
        
        public void setImageBase64(String imageBase64) {
            this.imageBase64 = imageBase64;
        }
        
        public String getUserId() {
            return userId;
        }
        
        public void setUserId(String userId) {
            this.userId = userId;
        }
    }
}