package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.ai.AiModel;
import com.atguigu.zhinenglajifenleizhushousheji.ai.DashScopeImageModel;
import com.atguigu.zhinenglajifenleizhushousheji.exception.BusinessException;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;

@Service
public class GarbageRecognitionService {
    
    private static final Logger log = LoggerFactory.getLogger(GarbageRecognitionService.class);
    
    // AI模型
    @Autowired
    private AiModel imageModel;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Value("${garbage.recognition.image-max-size}")
    private long imageMaxSize;
    
    // 1. 图像预处理：压缩、格式转换
    public byte[] processImage(String imageBase64) {
        // 1.1 校验Base64长度（避免过大图像）
        byte[] imageBytes = Base64.getDecoder().decode(imageBase64);
        if (imageBytes.length > imageMaxSize) {
            throw new BusinessException("图像大小超过2MB，请压缩后重试");
        }
        
        // 1.2 转换为BufferedImage
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes)) {
            BufferedImage image = ImageIO.read(inputStream);
            if (image == null) {
                throw new BusinessException("不支持的图像格式，请上传JPG/PNG格式图片");
            }
            
            // 1.3 压缩图像（宽度固定640px，按比例缩放）
            int targetWidth = 640;
            int targetHeight = (int) (image.getHeight() * (double) targetWidth / image.getWidth());
            BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = resizedImage.createGraphics();
            g.drawImage(image, 0, 0, targetWidth, targetHeight, null);
            g.dispose();
            
            // 1.4 灰度化降噪（提升识别效率）
            BufferedImage grayImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_BYTE_GRAY);
            Graphics2D grayG = grayImage.createGraphics();
            grayG.drawImage(resizedImage, 0, 0, null);
            grayG.dispose();
            
            // 1.5 转换为字节数组返回
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(grayImage, "jpg", outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("图像预处理失败", e);
            throw new BusinessException("图像处理异常，请重试");
        }
    }
    
    // 2. 核心识别方法
    public GarbageRecognitionVO recognizeImage(String imageBase64, String userId) {
        log.info("开始进行图像识别，用户ID: {}, 图像大小: {} bytes", userId, imageBase64.length());
        
        // 不进行图像预处理，直接使用原始图像
        GarbageRecognitionVO result = new GarbageRecognitionVO();
        try {
            // 根据实际的AI模型类型调用相应的识别方法
            List<GarbageRecognitionVO.RecognitionResult> recognitionResults;
            if (imageModel instanceof DashScopeImageModel) {
                log.info("使用阿里云百炼图像识别模型");
                recognitionResults = ((DashScopeImageModel) imageModel).recognize(imageBase64);
                log.info("阿里云百炼图像识别完成，返回结果数量: {}", recognitionResults.size());
                for (int i = 0; i < recognitionResults.size(); i++) {
                    GarbageRecognitionVO.RecognitionResult r = recognitionResults.get(i);
                    log.debug("结果{}: 名称={}, 分类={}, 置信度={}, 建议={}", 
                             i+1, r.getName(), r.getCategory(), r.getConfidence(), r.getSuggestion());
                }
            } else {
                // 如果是占位符模型，则返回模拟数据
                log.info("使用模拟图像识别模型");
                recognitionResults = createMockResults();
            }
            
            log.info("图像识别完成，识别到 {} 个结果", recognitionResults.size());
            result.setSuccess(true);
            result.setResults(recognitionResults);
        } catch (Exception e) {
            log.error("图像识别失败", e);
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
        }
        
        // 3. 返回识别结果
        return result;
    }
    
    /**
     * 创建模拟识别结果（用于占位符模型或测试）
     * @return 模拟的识别结果列表
     */
    private List<GarbageRecognitionVO.RecognitionResult> createMockResults() {
        // 创建模拟的识别结果
        GarbageRecognitionVO.RecognitionResult result1 = new GarbageRecognitionVO.RecognitionResult();
        result1.setName("塑料瓶");
        result1.setCategory("可回收垃圾");
        result1.setConfidence(0.95);
        result1.setSuggestion("清洗干净后投放至可回收垃圾桶");
        
        // 添加第二个识别结果
        GarbageRecognitionVO.RecognitionResult result2 = new GarbageRecognitionVO.RecognitionResult();
        result2.setName("香蕉皮");
        result2.setCategory("厨余垃圾");
        result2.setConfidence(0.87);
        result2.setSuggestion("投放至厨余垃圾桶，可用于堆肥");
        
        return List.of(result1, result2);
    }
}