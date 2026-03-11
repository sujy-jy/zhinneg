package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RegionStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegionStatisticsRepository extends JpaRepository<RegionStatistics, Long> {
    
    Optional<RegionStatistics> findByRegionIdAndCommunityIdAndStatDate(Long regionId, Long communityId, LocalDate statDate);
    
    Optional<RegionStatistics> findByRegionIdAndStatDate(Long regionId, LocalDate statDate);
    
    List<RegionStatistics> findByRegionIdAndStatDateBetweenOrderByStatDateAsc(Long regionId, LocalDate startDate, LocalDate endDate);
    
    List<RegionStatistics> findByCommunityIdAndStatDateBetweenOrderByStatDateAsc(Long communityId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT rs FROM RegionStatistics rs WHERE rs.regionId = :regionId AND rs.communityId IS NULL AND rs.statDate BETWEEN :startDate AND :endDate ORDER BY rs.statDate ASC")
    List<RegionStatistics> findRegionStats(@Param("regionId") Long regionId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(rs.totalAppointments), SUM(rs.totalWeight), SUM(rs.carbonReduction) FROM RegionStatistics rs WHERE rs.regionId = :regionId AND rs.statDate BETWEEN :startDate AND :endDate")
    Object[] sumRegionStats(@Param("regionId") Long regionId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
