package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenAlternative;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GreenAlternativeRepository;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;

@Service
public class GreenAlternativeService {
    
    private static final Logger log = LoggerFactory.getLogger(GreenAlternativeService.class);
    
    @Autowired
    private GreenAlternativeRepository greenAlternativeRepository;
    
    @Autowired
    private GarbageInfoRepository garbageInfoRepository;

    
    /**
     * 根据垃圾名称查找绿色替代品
     * 
     * @param garbageName 垃圾名称
     * @return 替代品列表
     */
    public List<GreenAlternative> findAlternativesByGarbageName(String garbageName) {
        try {
            log.info("查找垃圾 {} 的绿色替代品", garbageName);
            
            // 首先根据垃圾名称精确查找
            List<GreenAlternative> alternatives = greenAlternativeRepository.findByOriginalProduct(garbageName);
            
            // 如果没有找到，尝试根据垃圾类别查找
            if (alternatives.isEmpty()) {
                Optional<GarbageInfo> garbageInfoOptional = garbageInfoRepository.findByName(garbageName);
                if (garbageInfoOptional.isPresent()) {
                    GarbageInfo garbageInfo = garbageInfoOptional.get();
                    alternatives = greenAlternativeRepository.findByOriginalCategoryIgnoreCase(garbageInfo.getCategory());
                }
            }
            
            return alternatives;
        } catch (Exception e) {
            log.error("查找垃圾 {} 的绿色替代品失败", garbageName, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 根据原始商品名称或分类查找绿色替代品
     * 
     * @param originalProduct 原始商品名称
     * @param originalCategory 原始商品分类
     * @return 替代品列表
     */
    public List<GreenAlternative> findAlternatives(String originalProduct, String originalCategory) {
        try {
            log.info("查找原始商品 {} ({}) 的绿色替代品", originalProduct, originalCategory);
            return greenAlternativeRepository.findByOriginalProductOrCategory(originalProduct, originalCategory);
        } catch (Exception e) {
            log.error("查找原始商品 {} ({}) 的绿色替代品失败", originalProduct, originalCategory, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 保存绿色替代品信息
     * 
     * @param alternative 替代品信息
     * @return 保存后的替代品
     */
    public GreenAlternative saveAlternative(GreenAlternative alternative) {
        try {
            // 计算碳减排量
            if (alternative.getOriginalCarbonEmission() != null && alternative.getAlternativeCarbonEmission() != null) {
                alternative.setCarbonSaving(alternative.getOriginalCarbonEmission() - alternative.getAlternativeCarbonEmission());
            }
            
            log.info("保存绿色替代品: {} -> {}", alternative.getOriginalProduct(), alternative.getAlternativeProduct());
            return greenAlternativeRepository.save(alternative);
        } catch (Exception e) {
            log.error("保存绿色替代品失败: {} -> {}", alternative.getOriginalProduct(), alternative.getAlternativeProduct(), e);
            return null;
        }
    }

}