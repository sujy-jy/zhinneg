package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GarbageRecordRepository extends JpaRepository<GarbageRecord, Long> {
    List<GarbageRecord> findByUserIdOrderByCreateTimeDesc(String userId);
    
    // 分页查询用户记录
    Page<GarbageRecord> findByUserIdOrderByCreateTimeDesc(String userId, Pageable pageable);
    
    // 根据用户ID和时间范围查找记录
    List<GarbageRecord> findByUserIdAndCreateTimeBetween(String userId, LocalDateTime start, LocalDateTime end);
    
    // 根据分类查找记录
    List<GarbageRecord> findByCategory(String category);
    
    // 获取所有用户的月度碳减排量
    @Query("SELECT r.userId, SUM(r.carbonReduction) FROM GarbageRecord r " +
           "WHERE r.createTime >= :startOfMonth " +
           "GROUP BY r.userId")
    List<Object[]> getMonthlyCarbonReductionForAllUsers(@Param("startOfMonth") LocalDateTime startOfMonth);

  // 删除指定时间之前的记录
  void deleteByCreateTimeBefore(LocalDateTime threshold);
  
  @Query("SELECT r.communityId, SUM(r.carbonReduction), COUNT(r.id) FROM GarbageRecord r " +
         "WHERE r.createTime >= :start AND r.createTime < :end AND r.communityId IS NOT NULL " +
         "GROUP BY r.communityId")
  List<Object[]> aggregateByCommunityAndMonth(@Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);
}