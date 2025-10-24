package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TextSearchService {
    
    private static final Logger log = LoggerFactory.getLogger(TextSearchService.class);
    
    @Autowired
    private GarbageInfoRepository garbageInfoRepository;
    
    @Autowired
    private GarbageRecordRepository garbageRecordRepository;
    
    @Autowired
    private GarbageInfoService garbageInfoService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 根据关键词搜索垃圾信息
     *
     * @param keyword 搜索关键词
     * @return 匹配的垃圾信息列表
     */
    public List<GarbageInfo> searchByText(String keyword) {
        try {
            // 先从Redis缓存中查找
            String cacheKey = "search:" + keyword;
            List<GarbageInfo> cachedResult = (List<GarbageInfo>) redisTemplate.opsForValue().get(cacheKey);
            if (cachedResult != null) {
                log.info("从缓存中获取搜索结果: {}", keyword);
                return cachedResult;
            }
            
            // 缓存中没有则从数据库查询
            List<GarbageInfo> result = garbageInfoRepository.findByNameContainingIgnoreCase(keyword);
            
            // 将结果存入缓存，过期时间30分钟
            redisTemplate.opsForValue().set(cacheKey, result, 30 * 60);
            
            return result;
        } catch (Exception e) {
            log.error("文本搜索失败", e);
            throw e;
        }
    }
    
    /**
     * 获取热门垃圾信息
     *
     * @return 热门垃圾信息列表
     */
    public List<GarbageInfo> getPopularGarbage() {
        try {
            String cacheKey = "popular:garbage";
            List<GarbageInfo> cachedResult = (List<GarbageInfo>) redisTemplate.opsForValue().get(cacheKey);
            if (cachedResult != null) {
                log.info("从缓存中获取热门垃圾信息");
                return cachedResult;
            }
            
            List<GarbageInfo> result = garbageInfoRepository.findPopularGarbage();
            
            // 缓存热门信息，过期时间1小时
            redisTemplate.opsForValue().set(cacheKey, result, 60 * 60);
            
            return result;
        } catch (Exception e) {
            log.error("获取热门垃圾信息失败", e);
            throw e;
        }
    }
    
    /**
     * 根据分类筛选垃圾信息
     *
     * @param category 分类
     * @param keyword  关键词（可选）
     * @return 匹配的垃圾信息列表
     */
    public List<GarbageInfo> searchByCategory(String category, String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return garbageInfoRepository.findByCategory(category);
        } else {
            return garbageInfoRepository.findByCategoryAndNameContainingIgnoreCase(category, keyword);
        }
    }
    
    /**
     * 保存搜索记录，用于碳足迹计算
     *
     * @param userId 用户ID
     * @param garbageInfo 垃圾信息
     * @param keyword 搜索关键词
     */
    public void saveSearchRecord(String userId, GarbageInfo garbageInfo, String keyword) {
        try {
            GarbageRecord record = new GarbageRecord();
            record.setUserId(userId);
            record.setGarbageName(garbageInfo.getName());
            record.setCategory(garbageInfo.getCategory());
            record.setMethod("text");
            record.setCreateTime(LocalDateTime.now());
            
            // 如果有碳减排系数信息，计算碳减排量（默认按1个单位计算）
            if (garbageInfo.getCarbonReductionCoefficient() != null) {
                double carbonReduction = garbageInfo.getCarbonReductionCoefficient();
                record.setCarbonReduction(carbonReduction);
                // 默认单位数量为1
                record.setWeight("个".equals(garbageInfo.getUnit()) ? 1.0 : 
                               "kg".equals(garbageInfo.getUnit()) ? 1.0 : 1.0);
            }
            
            garbageRecordRepository.save(record);
            log.info("保存文本搜索记录成功: 用户{}搜索{}，分类为{}", userId, garbageInfo.getName(), garbageInfo.getCategory());
        } catch (Exception e) {
            log.error("保存文本搜索记录异常", e);
        }
    }
    
    /**
     * 保存搜索记录，用于碳足迹计算（针对数据库中不存在的垃圾）
     *
     * @param userId 用户ID
     * @param garbageName 垃圾名称
     * @param keyword 搜索关键词
     */
    public void saveSearchRecordForUnknownGarbage(String userId, String garbageName, String keyword) {
        try {
            GarbageRecord record = new GarbageRecord();
            record.setUserId(userId);
            record.setGarbageName(garbageName);
            record.setCategory("未知");
            record.setMethod("text");
            record.setCreateTime(LocalDateTime.now());
            
            // 尝试估算碳减排系数
            Double estimatedCoefficient = garbageInfoService.estimateCarbonReductionCoefficient(garbageName);
            if (estimatedCoefficient != null) {
                record.setCarbonReduction(estimatedCoefficient);
                record.setWeight(1.0); // 默认单位数量为1
                log.info("为垃圾 {} 估算碳减排系数: {}", garbageName, estimatedCoefficient);
            }
            
            garbageRecordRepository.save(record);
            log.info("保存未知垃圾的文本搜索记录成功: 用户{}搜索{}", userId, garbageName);
        } catch (Exception e) {
            log.error("保存未知垃圾的文本搜索记录异常", e);
        }
    }
}