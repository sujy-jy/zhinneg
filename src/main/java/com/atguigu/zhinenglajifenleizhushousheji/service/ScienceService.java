package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.ScienceInfo;
import com.atguigu.zhinenglajifenleizhushousheji.repository.ScienceInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScienceService {
    
    private static final Logger log = LoggerFactory.getLogger(ScienceService.class);
    
    @Autowired
    private ScienceInfoRepository scienceInfoRepository;
    
    /**
     * 获取最新的科普信息
     *
     * @return 科普信息列表
     */
    public List<ScienceInfo> getLatestScienceInfo() {
        try {
            return scienceInfoRepository.findLatestScienceInfo();
        } catch (Exception e) {
            log.error("获取最新科普信息失败", e);
            throw e;
        }
    }
    
    /**
     * 根据分类获取科普信息
     *
     * @param category 分类
     * @return 科普信息列表
     */
    public List<ScienceInfo> getScienceInfoByCategory(String category) {
        try {
            return scienceInfoRepository.findByCategory(category);
        } catch (Exception e) {
            log.error("根据分类获取科普信息失败", e);
            throw e;
        }
    }
    
    /**
     * 根据地区获取科普信息
     *
     * @param region 地区
     * @return 科普信息列表
     */
    public List<ScienceInfo> getScienceInfoByRegion(String region) {
        try {
            return scienceInfoRepository.findByRegion(region);
        } catch (Exception e) {
            log.error("根据地区获取科普信息失败", e);
            throw e;
        }
    }
    
    /**
     * 标记为已读
     *
     * @param id 科普信息ID
     */
    public void markAsRead(Long id) {
        try {
            ScienceInfo scienceInfo = scienceInfoRepository.findById(id).orElse(null);
            if (scienceInfo != null) {
                scienceInfo.setIsRead(true);
                scienceInfoRepository.save(scienceInfo);
            }
        } catch (Exception e) {
            log.error("标记为已读失败", e);
            throw e;
        }
    }
    
    /**
     * 每日推送科普信息
     *
     * @return 推送的科普信息
     */
    public ScienceInfo dailyPush() {
        try {
            // 获取最新的未读科普信息
            List<ScienceInfo> latestInfos = scienceInfoRepository.findLatestScienceInfo();
            if (!latestInfos.isEmpty()) {
                return latestInfos.get(0);
            }
            return null;
        } catch (Exception e) {
            log.error("每日推送科普信息失败", e);
            throw e;
        }
    }
}