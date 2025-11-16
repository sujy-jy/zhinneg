package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityStats;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityStatsRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.CommunityVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class CommunityService {
    
    private static final Logger log = LoggerFactory.getLogger(CommunityService.class);
    
    @Autowired
    private CommunityRepository communityRepository;
    
    @Autowired
    private CommunityStatsRepository communityStatsRepository;
    
    @Autowired
    private GarbageRecordRepository garbageRecordRepository;
    
    /**
     * 获取社区信息和统计数据
     * 
     * @param communityName 社区名称
     * @return 社区信息
     */
    public CommunityVO getCommunityInfo(String communityName) {
        CommunityVO communityVO = new CommunityVO();
        
        try {
            // 获取社区信息
            List<Community> communityList = communityRepository.findByCommunityName(communityName);
            if (communityList.isEmpty()) {
                communityVO.setSuccess(false);
                communityVO.setErrorMsg("未找到指定社区信息");
                return communityVO;
            }
            
            // 如果有多个同名社区，使用第一个
            Community community = communityList.get(0);
            communityVO.setSuccess(true);
            communityVO.setCommunityName(community.getCommunityName());
            communityVO.setAddress(community.getAddress());
            communityVO.setContactInfo(community.getContactInfo());
            
            // 获取社区统计数据
            List<CommunityStats> communityStats = communityStatsRepository.findByCommunityId(community.getId());
            communityVO.setCommunityStats(communityStats);
            
            // 获取当前月份统计数据
            String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            Optional<CommunityStats> currentStatsOptional = communityStatsRepository.findByCommunityIdAndMonth(
                community.getId(), currentMonth);
            if (currentStatsOptional.isPresent()) {
                communityVO.setCurrentMonthStats(currentStatsOptional.get());
            }
            
        } catch (Exception e) {
            log.error("获取社区信息失败", e);
            communityVO.setSuccess(false);
            communityVO.setErrorMsg("获取社区信息失败: " + e.getMessage());
        }
        
        return communityVO;
    }
    
    /**
     * 计算社区分类准确率
     * 
     * @param communityId 社区ID
     * @return 分类准确率
     */
    public double calculateClassificationAccuracy(Long communityId) {
        // 这里应该实现具体的准确率计算逻辑
        // 例如：(正确分类的记录数 / 总记录数) * 100
        // 由于需要复杂的查询和计算，这里简化处理
        return 95.5; // 示例数据
    }
    
    /**
     * 生成社区环保排名
     * 
     * @param month 月份
     * @return 排名列表
     */
    public List<CommunityStats> generateCommunityRanking(String month) {
        List<CommunityStats> stats = communityStatsRepository.findByMonthOrderByRankingAsc(month);
        if (stats != null && !stats.isEmpty()) {
            return stats;
        }
        java.time.LocalDate firstDay = java.time.LocalDate.parse(month + "-01");
        java.time.LocalDateTime start = firstDay.atStartOfDay();
        java.time.LocalDateTime end = firstDay.plusMonths(1).atStartOfDay();
        List<Object[]> aggregates = garbageRecordRepository.aggregateByCommunityAndMonth(start, end);
        java.util.List<CommunityStats> computed = new java.util.ArrayList<>();
        int rank = 1;
        aggregates.sort((a,b) -> {
            double sa = a[1] != null ? ((Double)a[1]) : 0.0;
            double sb = b[1] != null ? ((Double)b[1]) : 0.0;
            return Double.compare(sb, sa);
        });
        for (Object[] row : aggregates) {
            CommunityStats cs = new CommunityStats();
            cs.setCommunityId((Long) row[0]);
            cs.setMonth(month);
            cs.setCarbonReduction(row[1] != null ? (Double) row[1] : 0.0);
            cs.setWasteReduction(null);
            cs.setParticipationRate(null);
            cs.setClassificationAccuracy(null);
            cs.setRanking(rank++);
            computed.add(cs);
        }
        return computed;
    }
}