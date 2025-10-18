package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TextSearchService {
    
    private static final Logger log = LoggerFactory.getLogger(TextSearchService.class);
    
    @Autowired
    private GarbageInfoRepository garbageInfoRepository;
    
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
}