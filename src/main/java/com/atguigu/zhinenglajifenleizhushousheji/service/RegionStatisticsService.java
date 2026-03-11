package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RegionStatistics;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RegionStatisticsRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RegionStatisticsService {
    
    @Autowired
    private RegionStatisticsRepository regionStatisticsRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    public Optional<RegionStatistics> getStatistics(Long regionId, Long communityId, LocalDate date) {
        return regionStatisticsRepository.findByRegionIdAndCommunityIdAndStatDate(regionId, communityId, date);
    }
    
    public List<RegionStatistics> getRegionStatistics(Long regionId, LocalDate startDate, LocalDate endDate) {
        return regionStatisticsRepository.findRegionStats(regionId, startDate, endDate);
    }
    
    public List<RegionStatistics> getCommunityStatistics(Long communityId, LocalDate startDate, LocalDate endDate) {
        return regionStatisticsRepository.findByCommunityIdAndStatDateBetweenOrderByStatDateAsc(communityId, startDate, endDate);
    }
    
    @Transactional
    public RegionStatistics generateDailyStatistics(Long regionId, Long communityId, LocalDate date) {
        Optional<RegionStatistics> existingOpt = regionStatisticsRepository
            .findByRegionIdAndCommunityIdAndStatDate(regionId, communityId, date);
        
        RegionStatistics stats;
        if (existingOpt.isPresent()) {
            stats = existingOpt.get();
        } else {
            stats = new RegionStatistics();
            stats.setRegionId(regionId);
            stats.setCommunityId(communityId);
            stats.setStatDate(date);
        }
        
        Long totalAppointments = appointmentRepository.countByCommunityIdAndDate(communityId, date);
        Double totalWeight = appointmentRepository.sumWeightByCommunityIdAndDate(communityId, date);
        
        stats.setTotalAppointments(totalAppointments != null ? totalAppointments.intValue() : 0);
        stats.setTotalWeight(totalWeight != null ? totalWeight : 0.0);
        
        return regionStatisticsRepository.save(stats);
    }
    
    public Map<String, Object> getStatisticsSummary(Long regionId, Long communityId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> summary = new HashMap<>();
        
        List<RegionStatistics> statsList;
        if (communityId != null) {
            statsList = regionStatisticsRepository.findByCommunityIdAndStatDateBetweenOrderByStatDateAsc(
                communityId, startDate, endDate);
        } else {
            statsList = regionStatisticsRepository.findRegionStats(regionId, startDate, endDate);
        }
        
        int totalAppointments = 0;
        double totalWeight = 0.0;
        double totalCarbonReduction = 0.0;
        
        for (RegionStatistics stats : statsList) {
            totalAppointments += stats.getTotalAppointments() != null ? stats.getTotalAppointments() : 0;
            totalWeight += stats.getTotalWeight() != null ? stats.getTotalWeight() : 0.0;
            totalCarbonReduction += stats.getCarbonReduction() != null ? stats.getCarbonReduction() : 0.0;
        }
        
        summary.put("totalAppointments", totalAppointments);
        summary.put("totalWeight", totalWeight);
        summary.put("totalCarbonReduction", totalCarbonReduction);
        summary.put("dailyStats", statsList);
        
        return summary;
    }
    
    public Map<String, Object> getDashboardData(Long communityId) {
        Map<String, Object> dashboard = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(7);
        LocalDate monthStart = today.minusDays(30);
        
        Long todayAppointments = appointmentRepository.countByCommunityIdAndDate(communityId, today);
        Double todayWeight = appointmentRepository.sumWeightByCommunityIdAndDate(communityId, today);
        
        Long pendingCount = appointmentRepository.countByCommunityIdAndStatus(communityId, "PENDING");
        Long confirmedCount = appointmentRepository.countByCommunityIdAndStatus(communityId, "CONFIRMED");
        
        List<RegionStatistics> weekStats = regionStatisticsRepository
            .findByCommunityIdAndStatDateBetweenOrderByStatDateAsc(communityId, weekStart, today);
        
        dashboard.put("todayAppointments", todayAppointments != null ? todayAppointments : 0);
        dashboard.put("todayWeight", todayWeight != null ? todayWeight : 0.0);
        dashboard.put("pendingCount", pendingCount != null ? pendingCount : 0);
        dashboard.put("confirmedCount", confirmedCount != null ? confirmedCount : 0);
        dashboard.put("weekStats", weekStats);
        
        return dashboard;
    }
}
