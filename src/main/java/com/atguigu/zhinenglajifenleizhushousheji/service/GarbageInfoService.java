package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GarbageInfoService {
    
    private static final Logger log = LoggerFactory.getLogger(GarbageInfoService.class);
    
    @Autowired
    private GarbageInfoRepository garbageInfoRepository;
    
    @Autowired
    private GarbageRecordRepository garbageRecordRepository;
    
    /**
     * 获取最常见的未知垃圾统计
     * 
     * @param limit 返回结果数量限制
     * @return 未知垃圾统计列表
     */
    public Map<String, Integer> getMostCommonUnknownGarbages(int limit) {
        try {
            List<GarbageRecord> unknownRecords = garbageRecordRepository.findByCategory("未知");
            
            // 统计每个未知垃圾的出现次数
            Map<String, Integer> garbageCountMap = new HashMap<>();
            for (GarbageRecord record : unknownRecords) {
                String garbageName = record.getGarbageName();
                garbageCountMap.put(garbageName, garbageCountMap.getOrDefault(garbageName, 0) + 1);
            }
            
            // 按出现次数排序并返回前limit个
            return garbageCountMap.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(limit)
                    .collect(HashMap::new, 
                            (map, entry) -> map.put(entry.getKey(), entry.getValue()), 
                            HashMap::putAll);
        } catch (Exception e) {
            log.error("获取未知垃圾统计失败", e);
            return new HashMap<>();
        }
    }
    
    /**
     * 估算未知垃圾的碳减排系数
     * 
     * @param garbageName 垃圾名称
     * @return 估算的碳减排系数，如果无法估算则返回null
     */
    public Double estimateCarbonReductionCoefficient(String garbageName) {
        try {
            // 获取所有已知垃圾信息
            List<GarbageInfo> allGarbageInfo = garbageInfoRepository.findAll();
            
            // 基于垃圾名称的相似性进行估算
            Double estimatedCoefficient = estimateBySimilarity(garbageName, allGarbageInfo);
            if (estimatedCoefficient != null) {
                return estimatedCoefficient;
            }
            
            // 基于分类的平均值进行估算
            String estimatedCategory = estimateCategory(garbageName);
            if (estimatedCategory != null) {
                return estimateByCategoryAverage(estimatedCategory, allGarbageInfo);
            }
            
            return null;
        } catch (Exception e) {
            log.error("估算垃圾 {} 的碳减排系数失败", garbageName, e);
            return null;
        }
    }
    
    /**
     * 基于相似性估算碳减排系数
     * 
     * @param garbageName 垃圾名称
     * @param allGarbageInfo 所有已知垃圾信息
     * @return 估算的碳减排系数
     */
    private Double estimateBySimilarity(String garbageName, List<GarbageInfo> allGarbageInfo) {
        // 简单的基于关键词匹配的相似性估算
        for (GarbageInfo info : allGarbageInfo) {
            String knownName = info.getName().toLowerCase();
            String unknownName = garbageName.toLowerCase();
            
            // 如果名称包含相同关键词，则使用该垃圾的碳减排系数
            if (knownName.contains("塑料") && unknownName.contains("塑料")) {
                return info.getCarbonReductionCoefficient();
            }
            if (knownName.contains("纸") && unknownName.contains("纸")) {
                return info.getCarbonReductionCoefficient();
            }
            if (knownName.contains("玻璃") && unknownName.contains("玻璃")) {
                return info.getCarbonReductionCoefficient();
            }
            if (knownName.contains("金属") && (unknownName.contains("铁") || unknownName.contains("铝") || unknownName.contains("金属"))) {
                return info.getCarbonReductionCoefficient();
            }
            if (knownName.contains("电池") && unknownName.contains("电池")) {
                return info.getCarbonReductionCoefficient();
            }
        }
        
        return null;
    }
    
    /**
     * 估算垃圾分类
     * 
     * @param garbageName 垃圾名称
     * @return 估算的分类
     */
    public String estimateCategory(String garbageName) {
        String name = garbageName.toLowerCase();
        
        // 基于关键词估算分类
        if (name.contains("电池") || name.contains("灯") || name.contains("药") || name.contains("油") || name.contains("漆")) {
            return "有害垃圾";
        }
        if (name.contains("剩") || name.contains("皮") || name.contains("渣") || name.contains("叶") || name.contains("骨")) {
            return "厨余垃圾";
        }
        if (name.contains("塑料") || name.contains("纸") || name.contains("玻璃") || name.contains("金属") || name.contains("罐")) {
            return "可回收垃圾";
        }
        
        return "其他垃圾";
    }
    
    /**
     * 基于分类平均值估算碳减排系数
     * 
     * @param category 分类
     * @param allGarbageInfo 所有已知垃圾信息
     * @return 估算的碳减排系数
     */
    private Double estimateByCategoryAverage(String category, List<GarbageInfo> allGarbageInfo) {
        // 计算指定分类的平均碳减排系数
        List<GarbageInfo> categoryGarbage = allGarbageInfo.stream()
                .filter(info -> category.equals(info.getCategory()))
                .collect(Collectors.toList());
        
        if (categoryGarbage.isEmpty()) {
            return null;
        }
        
        double sum = categoryGarbage.stream()
                .filter(info -> info.getCarbonReductionCoefficient() != null)
                .mapToDouble(GarbageInfo::getCarbonReductionCoefficient)
                .sum();
        
        long count = categoryGarbage.stream()
                .filter(info -> info.getCarbonReductionCoefficient() != null)
                .count();
        
        return count > 0 ? sum / count : null;
    }
}