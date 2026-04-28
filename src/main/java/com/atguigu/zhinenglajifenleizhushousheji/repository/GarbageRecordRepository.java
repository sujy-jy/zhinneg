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

// 垃圾记录仓库接口，处理垃圾记录的CRUD操作和统计查询
@Repository
public interface GarbageRecordRepository extends JpaRepository<GarbageRecord, Long> {
    // 根据用户ID查询记录，按创建时间倒序
    // 用于用户个人中心的记录列表
    List<GarbageRecord> findByUserIdOrderByCreateTimeDesc(String userId);

    // 查询社区待审核记录
    // 用于社区管理员审核垃圾记录
    Page<GarbageRecord> findByCommunityIdAndStatus(Long communityId, Integer status, Pageable pageable);

    // 计算用户的总碳减排量
    // 用于用户个人统计
    @Query("SELECT SUM(g.carbonReduction) FROM GarbageRecord g WHERE g.userId = :userId")
    Double sumCarbonReductionByUserId(@Param("userId") String userId);
    
    // 分页查询用户记录
    // 用于前端分页展示
    Page<GarbageRecord> findByUserIdOrderByCreateTimeDesc(String userId, Pageable pageable);
    
    // 根据用户ID和时间范围查找记录
    // 用于用户历史记录查询
    List<GarbageRecord> findByUserIdAndCreateTimeBetween(String userId, LocalDateTime start, LocalDateTime end);
    
    // 根据分类查找记录
    // 用于统计未知垃圾等特殊分类
    List<GarbageRecord> findByCategory(String category);
    
    // 获取所有用户的月度碳减排量
    // 用于月度排行榜
    @Query("SELECT r.userId, SUM(r.carbonReduction) FROM GarbageRecord r " +
           "WHERE r.createTime >= :startOfMonth " +
           "GROUP BY r.userId")
    List<Object[]> getMonthlyCarbonReductionForAllUsers(@Param("startOfMonth") LocalDateTime startOfMonth);

    // 删除指定时间之前的记录
    // 用于清理历史数据，避免数据库过大
    void deleteByCreateTimeBefore(LocalDateTime threshold);
    
    // 按社区聚合月度数据
    // 用于社区排行榜
    @Query("SELECT r.communityId, SUM(r.carbonReduction), COUNT(r.id) FROM GarbageRecord r " +
           "WHERE r.createTime >= :start AND r.createTime < :end AND r.communityId IS NOT NULL " +
           "GROUP BY r.communityId")
    List<Object[]> aggregateByCommunityAndMonth(@Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);

    // 单社区当月总量（总碳减排、总重量、记录数、活跃用户数）
    // 用于社区详情页的统计数据
    @Query("SELECT SUM(r.carbonReduction), SUM(r.weight), COUNT(r.id), COUNT(DISTINCT r.userId) FROM GarbageRecord r " +
           "WHERE r.communityId = :communityId AND r.createTime >= :start AND r.createTime < :end")
    List<Object[]> aggregateCurrentMonthForCommunity(@Param("communityId") Long communityId,
                                                   @Param("start") LocalDateTime start,
                                                   @Param("end") LocalDateTime end);

    // 单社区按月聚合（近N月）：返回 yyyy-MM, sum(carbon), sum(weight), count(distinct userId)
    // 注意：使用原生SQL是因为需要DATE_FORMAT函数
    @Query(value = "SELECT DATE_FORMAT(r.create_time, '%Y-%m') AS ym, " +
                 "SUM(r.carbon_reduction) AS total_carbon, " +
                 "SUM(r.weight) AS total_weight, " +
                 "COUNT(DISTINCT r.user_id) AS active_users " +
                 "FROM garbage_record r " +
                 "WHERE r.community_id = :communityId AND r.create_time >= :start AND r.create_time < :end " +
                 "GROUP BY ym ORDER BY ym DESC",
         nativeQuery = true)
    List<Object[]> aggregateByCommunityAndMonthRange(@Param("communityId") Long communityId,
                                                   @Param("start") LocalDateTime start,
                                                   @Param("end") LocalDateTime end);

    // 根据状态统计记录数
    // 用于后台管理统计
    long countByStatus(Integer status);

    // 计算总碳减排量
    // 用于系统总统计
    @Query("SELECT SUM(g.carbonReduction) FROM GarbageRecord g")
    Double sumTotalCarbonReduction();

    // 根据状态和时间范围统计记录数
    // 用于后台管理统计
    @Query("SELECT COUNT(g) FROM GarbageRecord g WHERE g.status = :status AND g.createTime BETWEEN :start AND :end")
    Long countByStatusAndCreateTimeBetween(@Param("status") Integer status, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // 按日期统计指定状态的记录数
    // 用于后台管理的每日统计图表
    @Query("SELECT FUNCTION('DATE', g.createTime) as date, COUNT(g) FROM GarbageRecord g WHERE g.status = :status AND g.createTime >= :start GROUP BY FUNCTION('DATE', g.createTime)")
    List<Object[]> countDailyByStatus(@Param("status") Integer status, @Param("start") LocalDateTime start);

    // 按日期统计所有记录数
    // 用于后台管理的每日统计图表
    @Query("SELECT FUNCTION('DATE', g.createTime) as date, COUNT(g) FROM GarbageRecord g WHERE g.createTime >= :start GROUP BY FUNCTION('DATE', g.createTime)")
    List<Object[]> countDailyAll(@Param("start") LocalDateTime start);
}