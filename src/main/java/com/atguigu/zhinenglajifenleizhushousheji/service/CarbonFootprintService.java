package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Family;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.FamilyRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.CarbonFootprintVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 碳足迹服务类
 */
@Service
public class CarbonFootprintService {
    
    private static final Logger log = LoggerFactory.getLogger(CarbonFootprintService.class);
    
    // 种树等效系数 (kg CO2/棵)
    private static final double TREE_EQUIVALENT_COEFFICIENT = 18.0;
    
    @Autowired
    private GarbageInfoRepository garbageInfoRepository;
    
    @Autowired
    private GarbageRecordRepository garbageRecordRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FamilyRepository familyRepository;
    
    @Autowired
    private GarbageInfoService garbageInfoService;
    
    /**
     * 获取用户的碳足迹数据
     * 
     * @param userId 用户ID
     * @return 碳足迹数据
     */
    public CarbonFootprintVO getCarbonFootprint(String userId) {
        CarbonFootprintVO footprint = new CarbonFootprintVO();
        
        // 获取用户的所有碳减排记录
        List<GarbageRecord> records = garbageRecordRepository.findByUserIdOrderByCreateTimeDesc(userId);
        
        // 计算总碳减排量
        double totalCarbonReduction = records.stream()
                .mapToDouble(record -> record.getCarbonReduction() != null ? record.getCarbonReduction() : 0.0)
                .sum();
        footprint.setTotalCarbonReduction(totalCarbonReduction);
        
        // 计算今日碳减排量
        LocalDate today = LocalDate.now();
        double todayCarbonReduction = records.stream()
                .filter(record -> record.getCreateTime().toLocalDate().equals(today))
                .mapToDouble(record -> record.getCarbonReduction() != null ? record.getCarbonReduction() : 0.0)
                .sum();
        footprint.setTodayCarbonReduction(todayCarbonReduction);
        
        // 计算本周碳减排量
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        double weekCarbonReduction = records.stream()
                .filter(record -> !record.getCreateTime().toLocalDate().isBefore(weekStart))
                .filter(record -> !record.getCreateTime().toLocalDate().isAfter(today))
                .mapToDouble(record -> record.getCarbonReduction() != null ? record.getCarbonReduction() : 0.0)
                .sum();
        footprint.setWeekCarbonReduction(weekCarbonReduction);
        
        // 计算本月碳减排量
        LocalDate monthStart = today.withDayOfMonth(1);
        double monthCarbonReduction = records.stream()
                .filter(record -> !record.getCreateTime().toLocalDate().isBefore(monthStart))
                .filter(record -> !record.getCreateTime().toLocalDate().isAfter(today))
                .mapToDouble(record -> record.getCarbonReduction() != null ? record.getCarbonReduction() : 0.0)
                .sum();
        footprint.setMonthCarbonReduction(monthCarbonReduction);
        
        // 计算相当于种树数量
        double treesEquivalent = totalCarbonReduction / TREE_EQUIVALENT_COEFFICIENT;
        footprint.setTreesEquivalent(treesEquivalent);
        
        // 获取最近的碳减排记录
        List<CarbonFootprintVO.CarbonRecord> recentRecords = records.stream()
                .limit(10)
                .map(record -> new CarbonFootprintVO.CarbonRecord(
                        record.getGarbageName(),
                        record.getCategory(),
                        record.getWeight(),
                        record.getCarbonReduction(),
                        record.getMethod()
                ))
                .collect(Collectors.toList());
        footprint.setRecentRecords(recentRecords);
        
        // 获取每日碳减排数据（最近30天）
        List<CarbonFootprintVO.DailyCarbonData> dailyCarbonData = getDailyCarbonData(records);
        footprint.setDailyCarbonData(dailyCarbonData);
        
        // 获取用户垃圾投放频次统计
        Map<String, Map<String, Integer>> frequencyStats = getGarbageFrequencyStats(records);
        footprint.setGarbageFrequencyStats(frequencyStats);
        
        // 获取与行业平均水平的对比
        double comparison = compareWithAverage(userId, monthCarbonReduction);
        footprint.setComparison(comparison);
        
        // 获取家庭碳账户数据
        FamilyCarbonData familyCarbonData = getFamilyCarbonData(userId);
        if (familyCarbonData != null) {
            footprint.setFamilyName(familyCarbonData.getFamilyName());
            footprint.setFamilyTotalCarbonReduction(familyCarbonData.getTotalCarbonReduction());
            footprint.setFamilyTreesEquivalent(familyCarbonData.getTreesEquivalent());
        }
        
        // 获取垃圾溯源建议
        List<CarbonFootprintVO.Suggestion> suggestions = getSuggestions(records);
        footprint.setSuggestions(suggestions);
        
        return footprint;
    }
    
    /**
     * 获取垃圾投放频次统计
     * 
     * @param records 垃圾记录列表
     * @return 垃圾投放频次统计
     */
    private Map<String, Map<String, Integer>> getGarbageFrequencyStats(List<GarbageRecord> records) {
        Map<String, Map<String, Integer>> stats = new HashMap<>();
        
        // 按周统计
        Map<String, Integer> weeklyStats = new HashMap<>();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        
        records.stream()
                .filter(record -> !record.getCreateTime().toLocalDate().isBefore(weekStart))
                .filter(record -> !record.getCreateTime().toLocalDate().isAfter(today))
                .forEach(record -> {
                    String category = record.getCategory();
                    weeklyStats.put(category, weeklyStats.getOrDefault(category, 0) + 1);
                });
        
        stats.put("weekly", weeklyStats);
        
        // 按月统计
        Map<String, Integer> monthlyStats = new HashMap<>();
        LocalDate monthStart = today.withDayOfMonth(1);
        
        records.stream()
                .filter(record -> !record.getCreateTime().toLocalDate().isBefore(monthStart))
                .filter(record -> !record.getCreateTime().toLocalDate().isAfter(today))
                .forEach(record -> {
                    String category = record.getCategory();
                    monthlyStats.put(category, monthlyStats.getOrDefault(category, 0) + 1);
                });
        
        stats.put("monthly", monthlyStats);
        
        return stats;
    }
    
    /**
     * 与行业平均水平对比
     * 
     * @param userId 用户ID
     * @param userMonthCarbonReduction 用户本月碳减排量
     * @return 超过用户的百分比
     */
    private double compareWithAverage(String userId, double userMonthCarbonReduction) {
        // 如果是匿名用户，返回默认值
        if ("anonymous".equals(userId)) {
            return 50.0; // 默认值
        }
        
        // 获取本月第一天作为查询条件
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        
        // 获取所有用户的本月碳减排量
        List<Object[]> userCarbonData = garbageRecordRepository.getMonthlyCarbonReductionForAllUsers(startOfMonth);
        
        if (userCarbonData.isEmpty()) {
            return 50.0; // 默认值
        }
        
        // 计算平均值
        double total = 0;
        for (Object[] data : userCarbonData) {
            Double carbon = (Double) data[1];
            if (carbon != null) {
                total += carbon;
            }
        }
        
        double average = total / userCarbonData.size();
        
        // 计算有多少用户低于当前用户
        long usersBelow = userCarbonData.stream()
                .mapToDouble(data -> (Double) data[1])
                .filter(carbon -> carbon < userMonthCarbonReduction)
                .count();
        
        // 计算百分比
        return (double) usersBelow / userCarbonData.size() * 100;
    }
    
    /**
     * 获取家庭碳账户数据
     * 
     * @param userId 用户ID
     * @return 家庭碳账户数据
     */
    private FamilyCarbonData getFamilyCarbonData(String userId) {
        // 如果是匿名用户，直接返回null
        if ("anonymous".equals(userId)) {
            return null;
        }
        
        Optional<User> userOptional = userRepository.findById(Long.valueOf(userId));
        if (!userOptional.isPresent() || userOptional.get().getFamilyId() == null) {
            return null;
        }
        
        Long familyId = userOptional.get().getFamilyId();
        Optional<Family> familyOptional = familyRepository.findById(familyId);
        if (!familyOptional.isPresent()) {
            return null;
        }
        
        Family family = familyOptional.get();
        List<User> familyMembers = userRepository.findByFamilyId(familyId);
        List<String> memberIds = familyMembers.stream()
                .map(member -> String.valueOf(member.getId()))
                .collect(Collectors.toList());
        
        // 计算家庭总碳减排量
        double totalCarbonReduction = 0;
        for (String memberId : memberIds) {
            List<GarbageRecord> memberRecords = garbageRecordRepository.findByUserIdOrderByCreateTimeDesc(memberId);
            double memberCarbonReduction = memberRecords.stream()
                    .mapToDouble(record -> record.getCarbonReduction() != null ? record.getCarbonReduction() : 0.0)
                    .sum();
            totalCarbonReduction += memberCarbonReduction;
        }
        
        double treesEquivalent = totalCarbonReduction / TREE_EQUIVALENT_COEFFICIENT;
        
        FamilyCarbonData familyCarbonData = new FamilyCarbonData();
        familyCarbonData.setFamilyName(family.getFamilyName());
        familyCarbonData.setTotalCarbonReduction(totalCarbonReduction);
        familyCarbonData.setTreesEquivalent(treesEquivalent);
        
        return familyCarbonData;
    }
    
    /**
     * 获取每日碳减排数据
     * 
     * @param records 垃圾记录列表
     * @return 每日碳减排数据列表
     */
    private List<CarbonFootprintVO.DailyCarbonData> getDailyCarbonData(List<GarbageRecord> records) {
        Map<String, Double> dailyDataMap = new LinkedHashMap<>();
        
        // 初始化最近30天的数据
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 29; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);
            dailyDataMap.put(dateStr, 0.0);
        }
        
        // 统计每日数据
        for (GarbageRecord record : records) {
            if (record.getCarbonReduction() != null) {
                LocalDate recordDate = record.getCreateTime().toLocalDate();
                // 只统计最近30天的数据
                if (!recordDate.isBefore(today.minusDays(29)) && !recordDate.isAfter(today)) {
                    String dateStr = recordDate.format(formatter);
                    dailyDataMap.put(dateStr, dailyDataMap.get(dateStr) + record.getCarbonReduction());
                }
            }
        }
        
        // 转换为列表
        return dailyDataMap.entrySet().stream()
                .map(entry -> new CarbonFootprintVO.DailyCarbonData(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
    
    /**
     * 手动添加垃圾碳减排记录
     * 
     * @param userId 用户ID
     * @param garbageName 垃圾名称
     * @param weight 重量
     * @return 碳足迹数据
     */
    public CarbonFootprintVO addCarbonRecord(String userId, String garbageName, Double weight) {
        try {
            // 查找垃圾信息
            Optional<GarbageInfo> garbageInfoOptional = garbageInfoRepository.findByName(garbageName);
            
            GarbageInfo garbageInfo;
            if (!garbageInfoOptional.isPresent()) {
                // 如果数据库中没有该垃圾信息，则创建一个临时的垃圾信息对象
                log.info("未找到垃圾信息: {}，创建临时垃圾信息", garbageName);
                garbageInfo = new GarbageInfo();
                garbageInfo.setName(garbageName);
                
                // 尝试估算分类
                String estimatedCategory = garbageInfoService.estimateCategory(garbageName);
                garbageInfo.setCategory(estimatedCategory != null ? estimatedCategory : "未知");
                
                // 设置默认描述和处理方法
                garbageInfo.setDescription("系统自动创建的垃圾信息");
                garbageInfo.setProcessingMethod("请根据垃圾类型合理投放");
                
                // 尝试估算碳减排系数
                Double estimatedCoefficient = garbageInfoService.estimateCarbonReductionCoefficient(garbageName);
                garbageInfo.setCarbonReductionCoefficient(estimatedCoefficient);
                garbageInfo.setUnit("个"); // 默认单位
            } else {
                garbageInfo = garbageInfoOptional.get();
            }
            
            // 计算碳减排量
            double carbonReduction = 0.0;
            if (garbageInfo.getCarbonReductionCoefficient() != null && weight != null) {
                carbonReduction = garbageInfo.getCarbonReductionCoefficient() * weight;
            }
            
            // 创建记录
            GarbageRecord record = new GarbageRecord();
            record.setUserId(userId);
            record.setGarbageName(garbageName);
            record.setCategory(garbageInfo.getCategory());
            record.setMethod("manual"); // 手动添加
            record.setCreateTime(LocalDateTime.now());
            record.setWeight(weight);
            record.setCarbonReduction(carbonReduction);
            
            // 保存记录
            garbageRecordRepository.save(record);
            
            // 返回更新后的碳足迹数据
            return getCarbonFootprint(userId);
        } catch (Exception e) {
            log.error("添加碳减排记录失败", e);
            throw new RuntimeException("添加碳减排记录失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 获取垃圾溯源建议
     * 
     * @param records 垃圾记录列表
     * @return 建议列表
     */
    private List<CarbonFootprintVO.Suggestion> getSuggestions(List<GarbageRecord> records) {
        List<CarbonFootprintVO.Suggestion> suggestions = new ArrayList<>();
        
        // 统计近一个月垃圾投放情况
        LocalDate oneMonthAgo = LocalDate.now().minusMonths(1);
        Map<String, Long> garbageCountMap = records.stream()
                .filter(record -> record.getCreateTime().toLocalDate().isAfter(oneMonthAgo))
                .collect(Collectors.groupingBy(
                        GarbageRecord::getGarbageName,
                        Collectors.counting()
                ));
        
        // 计算每种垃圾的碳减排量
        Map<String, Double> garbageCarbonMap = records.stream()
                .filter(record -> record.getCreateTime().toLocalDate().isAfter(oneMonthAgo))
                .collect(Collectors.groupingBy(
                        GarbageRecord::getGarbageName,
                        Collectors.summingDouble(record -> 
                            record.getCarbonReduction() != null ? record.getCarbonReduction() : 0.0)
                ));
        
        // 根据投放频次排序，找出最常见的垃圾
        garbageCountMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3) // 取前3个最常见的垃圾
                .forEach(entry -> {
                    String garbageName = entry.getKey();
                    Long count = entry.getValue();
                    Double carbonReduction = garbageCarbonMap.getOrDefault(garbageName, 0.0);
                    
                    // 生成推荐建议
                    CarbonFootprintVO.Suggestion suggestion = generateSuggestion(garbageName, count.intValue(), carbonReduction);
                    if (suggestion != null) {
                        suggestions.add(suggestion);
                    }
                });
        
        return suggestions;
    }
    
    /**
     * 生成具体的建议
     * 
     * @param garbageName 垃圾名称
     * @param count 投放次数
     * @param carbonReduction 碳减排量
     * @return 建议对象
     */
    private CarbonFootprintVO.Suggestion generateSuggestion(String garbageName, int count, double carbonReduction) {
        // 根据垃圾名称生成推荐方案
        String recommendation = "";
        double potentialReduction = 0.0;
        
        // 针对特定垃圾的推荐
        if ("废奶茶杯".equals(garbageName)) {
            recommendation = "推荐使用可重复使用的不锈钢吸管和玻璃奶茶杯，每月减少约0.6kg塑料垃圾";
            potentialReduction = 0.6; // 每月减少的碳排放量
        } else if ("废塑料袋".equals(garbageName)) {
            recommendation = "推荐使用可重复利用的无纺布购物袋，每月减少约0.3kg塑料垃圾";
            potentialReduction = 0.3;
        } else if ("废塑料吸管".equals(garbageName)) {
            recommendation = "推荐使用可重复使用的不锈钢吸管或玻璃吸管，每月减少约0.03kg塑料垃圾";
            potentialReduction = 0.03;
        } else if ("废纸巾".equals(garbageName)) {
            recommendation = "推荐使用可重复利用的棉柔巾或手帕，每月减少约0.15kg垃圾";
            potentialReduction = 0.15;
        } else if ("废一次性餐具".equals(garbageName)) {
            recommendation = "推荐使用可重复利用的餐具套装，每月减少约0.5kg垃圾";
            potentialReduction = 0.5;
        } else if ("废快递单".equals(garbageName)) {
            recommendation = "推荐使用电子面单，每月减少约0.02kg垃圾";
            potentialReduction = 0.02;
        } else if ("废湿巾".equals(garbageName)) {
            recommendation = "推荐使用可重复利用的湿巾替代品，每月减少约0.2kg垃圾";
            potentialReduction = 0.2;
        } else {
            // 默认建议
            recommendation = "建议寻找可重复使用的替代品，以减少垃圾产生";
            potentialReduction = carbonReduction * 0.3; // 假设可以减少30%的碳排放
        }
        
        CarbonFootprintVO.Suggestion suggestion = new CarbonFootprintVO.Suggestion();
        suggestion.setGarbageName(garbageName);
        suggestion.setCount(count);
        suggestion.setCarbonReduction(carbonReduction);
        suggestion.setRecommendation(recommendation);
        suggestion.setPotentialReduction(potentialReduction);
        
        return suggestion;
    }
    
    /**
     * 家庭碳数据内部类
     */
    private static class FamilyCarbonData {
        private String familyName;
        private double totalCarbonReduction;
        private double treesEquivalent;
        
        public String getFamilyName() {
            return familyName;
        }
        
        public void setFamilyName(String familyName) {
            this.familyName = familyName;
        }
        
        public double getTotalCarbonReduction() {
            return totalCarbonReduction;
        }
        
        public void setTotalCarbonReduction(double totalCarbonReduction) {
            this.totalCarbonReduction = totalCarbonReduction;
        }
        
        public double getTreesEquivalent() {
            return treesEquivalent;
        }
        
        public void setTreesEquivalent(double treesEquivalent) {
            this.treesEquivalent = treesEquivalent;
        }
    }
}