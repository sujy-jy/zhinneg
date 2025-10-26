package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommunityStatsRepository extends JpaRepository<CommunityStats, Long> {
    List<CommunityStats> findByCommunityId(Long communityId);
    
    Optional<CommunityStats> findByCommunityIdAndMonth(Long communityId, String month);
    
    @Query("SELECT cs FROM CommunityStats cs WHERE cs.month = :month ORDER BY cs.ranking ASC")
    List<CommunityStats> findByMonthOrderByRankingAsc(@Param("month") String month);
}