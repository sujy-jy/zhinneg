package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.GarbageRecognitionService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GarbageRecognitionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/api/throw")
@CrossOrigin
public class GarbageThrowController {
    
    private static final Logger log = LoggerFactory.getLogger(GarbageThrowController.class);
    
    @Autowired
    private GarbageRecognitionService garbageRecognitionService;
    
    @Autowired
    private com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository garbageRecordRepository;
    
    @Autowired
    private com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository userRepository;
    
    // 预定义的垃圾数据
    private static final List<GarbageItem> GARBAGE_ITEMS = new ArrayList<>();
    
    static {
        GARBAGE_ITEMS.add(new GarbageItem("塑料瓶", "可回收垃圾", "请清洗干净后投放至可回收垃圾桶"));
        GARBAGE_ITEMS.add(new GarbageItem("电池", "有害垃圾", "请投放至有害垃圾桶，避免污染环境"));
        GARBAGE_ITEMS.add(new GarbageItem("苹果皮", "厨余垃圾", "请投放至厨余垃圾桶，可用于堆肥"));
        GARBAGE_ITEMS.add(new GarbageItem("纸巾", "其他垃圾", "请投放至其他垃圾桶"));
        GARBAGE_ITEMS.add(new GarbageItem("易拉罐", "可回收垃圾", "请清洗干净后投放至可回收垃圾桶"));
        GARBAGE_ITEMS.add(new GarbageItem("温度计", "有害垃圾", "请投放至有害垃圾桶，避免污染环境"));
        GARBAGE_ITEMS.add(new GarbageItem("鱼骨", "厨余垃圾", "请投放至厨余垃圾桶，可用于堆肥"));
        GARBAGE_ITEMS.add(new GarbageItem("烟蒂", "其他垃圾", "请投放至其他垃圾桶"));
        GARBAGE_ITEMS.add(new GarbageItem("废灯管", "有害垃圾", "请轻投轻放，避免破损"));
        GARBAGE_ITEMS.add(new GarbageItem("剩菜", "厨余垃圾", "请投放至厨余垃圾桶"));
        GARBAGE_ITEMS.add(new GarbageItem("报纸", "可回收垃圾", "请保持干燥，避免污染"));
        GARBAGE_ITEMS.add(new GarbageItem("陶瓷", "其他垃圾", "请投放至其他垃圾桶"));
    }
    
    /**
     * 模拟投掷垃圾并识别类型
     *
     * @param garbageName 垃圾名称
     * @param userId 用户ID
     * @return 识别结果
     */
    @PostMapping("/recognize")
    public GarbageRecognitionVO recognizeThrownGarbage(
            @RequestParam(value = "garbageName", required = false) String garbageName,
            @RequestParam(value = "userId", defaultValue = "anonymous") String userId) {
        log.info("收到垃圾投掷识别请求，用户ID: {}, 垃圾名称: {}", userId, garbageName);
        
        try {
            GarbageItem selectedItem;
            
            // 如果指定了垃圾名称，则查找对应的垃圾信息
            if (garbageName != null && !garbageName.isEmpty()) {
                selectedItem = GARBAGE_ITEMS.stream()
                        .filter(item -> item.getName().equals(garbageName))
                        .findFirst()
                        .orElseGet(() -> {
                            // 如果找不到指定的垃圾，随机选择一个
                            Random random = new Random();
                            return GARBAGE_ITEMS.get(random.nextInt(GARBAGE_ITEMS.size()));
                        });
            } else {
                // 如果没有指定垃圾名称，随机选择一个垃圾
                Random random = new Random();
                selectedItem = GARBAGE_ITEMS.get(random.nextInt(GARBAGE_ITEMS.size()));
            }
            
            // 创建识别结果
            GarbageRecognitionVO result = new GarbageRecognitionVO();
            result.setSuccess(true);
            
            List<GarbageRecognitionVO.RecognitionResult> results = new ArrayList<>();
            GarbageRecognitionVO.RecognitionResult recognitionResult = new GarbageRecognitionVO.RecognitionResult();
            recognitionResult.setName(selectedItem.getName());
            recognitionResult.setCategory(selectedItem.getCategory());
            recognitionResult.setConfidence(0.85 + new Random().nextDouble() * 0.15); // 0.85-1.0之间的置信度
            recognitionResult.setSuggestion(selectedItem.getSuggestion());
            results.add(recognitionResult);
            
            result.setResults(results);
            try {
                if (userId != null) {
                    for (GarbageRecognitionVO.RecognitionResult r : results) {
                        com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord record = new com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord();
                        if ("anonymous".equals(userId)) {
                            record.setUserId(userId);
                        } else {
                            record.setUserId(Long.valueOf(userId));
                        }
                        record.setGarbageName(r.getName());
                        record.setCategory(r.getCategory());
                        record.setMethod("throw");
                        record.setCreateTime(java.time.LocalDateTime.now());
                        if (r.getCarbonReductionCoefficient() != null) {
                            record.setCarbonReduction(r.getCarbonReductionCoefficient());
                        }
                        try {
                            if (!"anonymous".equals(userId)) {
                                Long uid = Long.valueOf(userId);
                                com.atguigu.zhinenglajifenleizhushousheji.entity.User u = userRepository.findById(uid).orElse(null);
                                if (u != null) {
                                    record.setCommunityId(u.getCommunityId());
                                }
                            }
                        } catch (Exception ignore) {}
                        garbageRecordRepository.save(record);
                    }
                }
            } catch (Exception e) {
                log.warn("保存投掷记录失败", e);
            }
            
            log.info("垃圾投掷识别完成: {} - {}", selectedItem.getName(), selectedItem.getCategory());
            return result;
        } catch (Exception e) {
            log.error("垃圾投掷识别失败", e);
            GarbageRecognitionVO errorResult = new GarbageRecognitionVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg(e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 获取所有垃圾信息（用于游戏提示）
     *
     * @return 所有垃圾信息列表
     */
    @GetMapping("/garbage-list")
    public List<GarbageItem> getAllGarbageItems() {
        return new ArrayList<>(GARBAGE_ITEMS);
    }
    
    /**
     * 垃圾物品数据类
     */
    public static class GarbageItem {
        private String name;
        private String category;
        private String suggestion;
        
        public GarbageItem() {
        }
        
        public GarbageItem(String name, String category, String suggestion) {
            this.name = name;
            this.category = category;
            this.suggestion = suggestion;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getCategory() {
            return category;
        }
        
        public void setCategory(String category) {
            this.category = category;
        }
        
        public String getSuggestion() {
            return suggestion;
        }
        
        public void setSuggestion(String suggestion) {
            this.suggestion = suggestion;
        }
    }
}