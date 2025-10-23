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
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Random;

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
     * 根据文本搜索垃圾信息
     * @param text 搜索文本
     * @param userId 用户ID
     * @return 识别结果
     */
    public GarbageRecognitionVO searchGarbageByText(String text, String userId) {
        log.info("开始进行文本搜索，用户ID: {}, 搜索文本: {}", userId, text);
        
        GarbageRecognitionVO result = new GarbageRecognitionVO();
        try {
            // 创建模拟的识别结果，使用识别出的文本
            List<GarbageRecognitionVO.RecognitionResult> recognitionResults = new ArrayList<>();
            
            // 创建一个识别结果对象
            GarbageRecognitionVO.RecognitionResult recognitionResult = new GarbageRecognitionVO.RecognitionResult();
            recognitionResult.setName(text);
            
            // 根据垃圾名称确定分类（模拟实现）
            String category = determineCategoryByText(text);
            recognitionResult.setCategory(category);
            
            // 设置置信度和建议
            recognitionResult.setConfidence(0.95); // 模拟置信度
            recognitionResult.setSuggestion(getSuggestionByCategory(category));
            
            recognitionResults.add(recognitionResult);
            
            log.info("文本搜索完成，识别到 {} 个结果", recognitionResults.size());
            result.setSuccess(true);
            result.setResults(recognitionResults);
        } catch (Exception e) {
            log.error("文本搜索失败", e);
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 根据文本确定垃圾类别
     * @param text 垃圾名称
     * @return 垃圾类别
     */
    private String determineCategoryByText(String text) {
        // 简单的分类逻辑（实际项目中应该从数据库查询）
        if (text.contains("塑料") || text.contains("瓶") || text.contains("罐") || text.contains("纸") || text.contains("衣")) {
            return "可回收垃圾";
        } else if (text.contains("电池") || text.contains("灯") || text.contains("药")) {
            return "有害垃圾";
        } else if (text.contains("皮") || text.contains("菜") || text.contains("饭") || text.contains("叶") || text.contains("骨")) {
            return "厨余垃圾";
        } else {
            return "其他垃圾";
        }
    }
    
    /**
     * 根据分类获取处理建议
     * @param category 垃圾分类
     * @return 处理建议
     */
    private String getSuggestionByCategory(String category) {
        switch (category) {
            case "可回收垃圾":
                return "清洗干净后投放至可回收垃圾桶";
            case "有害垃圾":
                return "请投放至有害垃圾收集点";
            case "厨余垃圾":
                return "沥干水分后投放至厨余垃圾桶";
            case "其他垃圾":
                return "直接投放至其他垃圾桶";
            default:
                return "按规定分类投放";
        }
    }
    
    /**
     * 创建模拟识别结果（用于占位符模型或测试）
     * @return 模拟的识别结果列表
     */
    private List<GarbageRecognitionVO.RecognitionResult> createMockResults() {
        // 创建多个模拟的识别结果
        List<GarbageRecognitionVO.RecognitionResult> results = new ArrayList<>();
        
        // 定义更多垃圾类型示例
        String[][] mockData = {
            {"塑料瓶", "可回收垃圾", "清洗干净后投放至可回收垃圾桶"},
            {"香蕉皮", "厨余垃圾", "投放至厨余垃圾桶，可用于堆肥"},
            {"废旧电池", "有害垃圾", "请投放至有害垃圾收集点"},
            {"旧衣服", "可回收垃圾", "清洗干净后投放至可回收垃圾桶"},
            {"剩菜剩饭", "厨余垃圾", "沥干水分后投放至厨余垃圾桶"},
            {"废灯管", "有害垃圾", "轻投轻放，避免破损"},
            {"纸巾", "其他垃圾", "直接投放至其他垃圾桶"},
            {"易拉罐", "可回收垃圾", "压扁后投放至可回收垃圾桶"},
            {"瓜果皮", "厨余垃圾", "直接投放至厨余垃圾桶"},
            {"过期药品", "有害垃圾", "请投放至有害垃圾收集点"},
            {"报纸", "可回收垃圾", "叠放整齐后投放至可回收垃圾桶"},
            {"金属罐头盒", "可回收垃圾", "洗净压扁后投放至可回收垃圾桶"},
            {"塑料袋", "其他垃圾", "直接投放至其他垃圾桶"},
            {"破旧鞋子", "其他垃圾", "直接投放至其他垃圾桶"},
            {"手机电池", "有害垃圾", "请投放至有害垃圾收集点"},
            {"节能灯", "有害垃圾", "轻投轻放，避免破损"},
            {"猫砂", "其他垃圾", "密封后投放至其他垃圾桶"},
            {"榴莲壳", "其他垃圾", "直接投放至其他垃圾桶"},
            {"坚果壳", "其他垃圾", "直接投放至其他垃圾桶"},
            {"大骨头", "其他垃圾", "直接投放至其他垃圾桶"},
            {"纸团", "可回收垃圾", "投放至可回收垃圾桶"}
        };
        
        // 随机选择几个垃圾作为识别结果
        Random random = new Random();
        int count = 2 + random.nextInt(3); // 随机选择2-4个垃圾
        
        for (int i = 0; i < count; i++) {
            int index = random.nextInt(mockData.length);
            GarbageRecognitionVO.RecognitionResult result = new GarbageRecognitionVO.RecognitionResult();
            result.setName(mockData[index][0]);
            result.setCategory(mockData[index][1]);
            result.setConfidence(0.80 + random.nextDouble() * 0.19); // 置信度在0.80-0.99之间
            result.setSuggestion(mockData[index][2]);
            results.add(result);
        }
        
        return results;
    }
}