package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.GarbageRecognitionService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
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
        log.info("收到图像识别请求，用户ID: {}", userId);
        try {
            GarbageRecognitionVO result = (GarbageRecognitionVO) garbageRecognitionService.recognizeImage(imageBase64, userId);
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
            // 将文件转换为Base64字符串
            String imageBase64 = Base64.getEncoder().encodeToString(file.getBytes());
            return recognizeImage(imageBase64, userId);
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
     * @param imageBase64 Base64编码的图片数据
     * @param userId      用户ID
     * @return 识别结果
     */
    @PostMapping(path = "/recognize", consumes = "application/json")
    public GarbageRecognitionVO recognizeImageJson(@RequestBody(required = false) ImageRecognitionRequest request) {
        try {
            String imageBase64 = request != null ? request.getImageBase64() : null;
            String userId = request != null ? request.getUserId() : "anonymous";
            
            if (imageBase64 == null || imageBase64.isEmpty()) {
                throw new IllegalArgumentException("缺少必需的参数: imageBase64");
            }
            
            GarbageRecognitionVO result = (GarbageRecognitionVO) garbageRecognitionService.recognizeImage(imageBase64, userId);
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