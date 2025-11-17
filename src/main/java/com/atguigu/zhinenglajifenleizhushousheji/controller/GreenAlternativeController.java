package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenAlternative;
import com.atguigu.zhinenglajifenleizhushousheji.service.GreenAlternativeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/green-alternatives")
@CrossOrigin
public class GreenAlternativeController {
    
    private static final Logger log = LoggerFactory.getLogger(GreenAlternativeController.class);
    
    @Autowired
    private GreenAlternativeService greenAlternativeService;
    
    /**
     * 根据垃圾名称获取绿色替代品
     * 
     * @param garbageName 垃圾名称
     * @return 替代品列表
     */
    @GetMapping
    public List<GreenAlternative> getGreenAlternatives(@RequestParam String garbageName) {
        try {
            log.info("获取垃圾 {} 的绿色替代品", garbageName);
            return greenAlternativeService.findAlternativesByGarbageName(garbageName);
        } catch (Exception e) {
            log.error("获取垃圾 {} 的绿色替代品失败", garbageName, e);
            return List.of();
        }
    }
    
    /**
     * 添加绿色替代品（管理员功能）
     * 
     * @param alternative 替代品信息
     * @return 保存结果
     */
    @PostMapping("/add")
    public GreenAlternative addGreenAlternative(@RequestBody GreenAlternative alternative) {
        try {
            log.info("添加绿色替代品: {} -> {}", alternative.getOriginalProduct(), alternative.getAlternativeProduct());
            return greenAlternativeService.saveAlternative(alternative);
        } catch (Exception e) {
            log.error("添加绿色替代品失败: {} -> {}", alternative.getOriginalProduct(), alternative.getAlternativeProduct(), e);
            return null;
        }
    }
    
}