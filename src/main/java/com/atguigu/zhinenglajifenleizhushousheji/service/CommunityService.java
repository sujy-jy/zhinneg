package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityStats;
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
     * 获取所有社区
     */
    public List<Community> getAllCommunities() {
        return communityRepository.findAll();
    }
    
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
            } else {
                // 回退：按记录动态聚合当月统计
                java.time.LocalDate firstDay = java.time.LocalDate.parse(currentMonth + "-01");
                java.time.LocalDateTime start = firstDay.atStartOfDay();
                java.time.LocalDateTime end = firstDay.plusMonths(1).atStartOfDay();
                List<Object[]> rows = garbageRecordRepository.aggregateCurrentMonthForCommunity(community.getId(), start, end);
                if (rows != null && !rows.isEmpty()) {
                    Object[] r = rows.get(0);
                    CommunityStats cs = new CommunityStats();
                    cs.setCommunityId(community.getId());
                    cs.setMonth(currentMonth);
                    cs.setCarbonReduction(r[0] != null ? (Double) r[0] : 0.0);
                    cs.setWasteReduction(r[1] != null ? (Double) r[1] : 0.0);
                    // 参与率占位：活跃用户数
                    Double active = r[3] != null ? Double.valueOf(r[3].toString()) : 0.0;
                    cs.setParticipationRate(active);
                    cs.setClassificationAccuracy(null);
                    communityVO.setCurrentMonthStats(cs);
                }
            }

            // 历史统计为空时，按近6个月动态生成
            if (communityStats == null || communityStats.isEmpty()) {
                java.time.LocalDate endDate = java.time.LocalDate.now().plusMonths(1).withDayOfMonth(1);
                java.time.LocalDate startDate = endDate.minusMonths(6);
                List<Object[]> monthRows = garbageRecordRepository.aggregateByCommunityAndMonthRange(
                        community.getId(), startDate.atStartOfDay(), endDate.atStartOfDay());
                List<CommunityStats> computed = new java.util.ArrayList<>();
                for (Object[] m : monthRows) {
                    CommunityStats cs = new CommunityStats();
                    cs.setCommunityId(community.getId());
                    cs.setMonth((String) m[0]);
                    cs.setCarbonReduction(m[1] != null ? (Double) m[1] : 0.0);
                    cs.setWasteReduction(m[2] != null ? (Double) m[2] : 0.0);
                    cs.setParticipationRate(m[3] != null ? Double.valueOf(m[3].toString()) : null);
                    cs.setClassificationAccuracy(null);
                    computed.add(cs);
                }
                communityVO.setCommunityStats(computed);
            }
            
        } catch (Exception e) {
            log.error("获取社区信息失败", e);
            communityVO.setSuccess(false);
            communityVO.setErrorMsg("获取社区信息失败: " + e.getMessage());
        }
        
        return communityVO;
    }
    
    public CommunityVO getCommunityInfoById(Long communityId) {
        CommunityVO communityVO = new CommunityVO();
        try {
            Optional<Community> opt = communityRepository.findById(communityId);
            if (!opt.isPresent()) {
                communityVO.setSuccess(false);
                communityVO.setErrorMsg("未找到指定社区信息");
                return communityVO;
            }
            Community community = opt.get();
            communityVO.setSuccess(true);
            communityVO.setCommunityName(community.getCommunityName());
            communityVO.setAddress(community.getAddress());
            communityVO.setContactInfo(community.getContactInfo());
            List<CommunityStats> communityStats = communityStatsRepository.findByCommunityId(community.getId());
            communityVO.setCommunityStats(communityStats);
            String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            Optional<CommunityStats> currentStatsOptional = communityStatsRepository.findByCommunityIdAndMonth(
                    community.getId(), currentMonth);
            if (currentStatsOptional.isPresent()) {
                communityVO.setCurrentMonthStats(currentStatsOptional.get());
            } else {
                java.time.LocalDate firstDay = java.time.LocalDate.parse(currentMonth + "-01");
                java.time.LocalDateTime start = firstDay.atStartOfDay();
                java.time.LocalDateTime end = firstDay.plusMonths(1).atStartOfDay();
                List<Object[]> rows = garbageRecordRepository.aggregateCurrentMonthForCommunity(community.getId(), start, end);
                if (rows != null && !rows.isEmpty()) {
                    Object[] r = rows.get(0);
                    CommunityStats cs = new CommunityStats();
                    cs.setCommunityId(community.getId());
                    cs.setMonth(currentMonth);
                    cs.setCarbonReduction(r[0] != null ? (Double) r[0] : 0.0);
                    cs.setWasteReduction(r[1] != null ? (Double) r[1] : 0.0);
                    Double active = r[3] != null ? Double.valueOf(r[3].toString()) : 0.0;
                    cs.setParticipationRate(active);
                    cs.setClassificationAccuracy(null);
                    communityVO.setCurrentMonthStats(cs);
                }
            }
            if (communityStats == null || communityStats.isEmpty()) {
                java.time.LocalDate endDate = java.time.LocalDate.now().plusMonths(1).withDayOfMonth(1);
                java.time.LocalDate startDate = endDate.minusMonths(6);
                List<Object[]> monthRows = garbageRecordRepository.aggregateByCommunityAndMonthRange(
                        community.getId(), startDate.atStartOfDay(), endDate.atStartOfDay());
                List<CommunityStats> computed = new java.util.ArrayList<>();
                for (Object[] m : monthRows) {
                    CommunityStats cs = new CommunityStats();
                    cs.setCommunityId(community.getId());
                    cs.setMonth((String) m[0]);
                    cs.setCarbonReduction(m[1] != null ? (Double) m[1] : 0.0);
                    cs.setWasteReduction(m[2] != null ? (Double) m[2] : 0.0);
                    cs.setParticipationRate(m[3] != null ? Double.valueOf(m[3].toString()) : null);
                    cs.setClassificationAccuracy(null);
                    computed.add(cs);
                }
                communityVO.setCommunityStats(computed);
            }
        } catch (Exception e) {
            log.error("按ID获取社区信息失败", e);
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

    /**
     * 根据ID获取社区
     *
     * @param id 社区ID
     * @return 社区
     */
    public Community getCommunityById(Long id) {
        Optional<Community> opt = communityRepository.findById(id);
        return opt.orElse(null);
    }
}