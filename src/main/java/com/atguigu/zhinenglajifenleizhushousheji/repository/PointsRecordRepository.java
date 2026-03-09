package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.PointsRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分记录数据访问层
 */
@Repository
public interface PointsRecordRepository extends JpaRepository<PointsRecord, Long> {

    /**
     * 查询用户的积分记录
     * @param userId 用户ID
     * @return 积分记录列表
     */
    List<PointsRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 分页查询用户的积分记录
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 分页积分记录
     */
    Page<PointsRecord> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 查询用户特定类型的积分记录
     * @param userId 用户ID
     * @param type 类型（EARN/CONSUME）
     * @return 积分记录列表
     */
    List<PointsRecord> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, String type);

    /**
     * 查询用户特定来源的积分记录
     * @param userId 用户ID
     * @param source 来源
     * @return 积分记录列表
     */
    List<PointsRecord> findByUserIdAndSourceOrderByCreatedAtDesc(Long userId, String source);

    /**
     * 统计用户在时间段内获得的总积分
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 总积分
     */
    @Query("SELECT SUM(pr.points) FROM PointsRecord pr WHERE pr.userId = :userId AND pr.type = 'EARN' AND pr.createdAt BETWEEN :startTime AND :endTime")
    Integer sumEarnedPointsByUserIdAndTimeRange(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计用户在时间段内消耗的总积分
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 总积分
     */
    @Query("SELECT SUM(ABS(pr.points)) FROM PointsRecord pr WHERE pr.userId = :userId AND pr.type = 'CONSUME' AND pr.createdAt BETWEEN :startTime AND :endTime")
    Integer sumConsumedPointsByUserIdAndTimeRange(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询用户最近的积分记录
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 积分记录列表
     */
    @Query("SELECT pr FROM PointsRecord pr WHERE pr.userId = :userId ORDER BY pr.createdAt DESC")
    List<PointsRecord> findRecentByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * 统计用户总获得积分
     * @param userId 用户ID
     * @return 总获得积分
     */
    @Query("SELECT SUM(pr.points) FROM PointsRecord pr WHERE pr.userId = :userId AND pr.type = 'EARN'")
    Integer sumTotalEarnedPointsByUserId(@Param("userId") Long userId);

    /**
     * 统计用户总消耗积分
     * @param userId 用户ID
     * @return 总消耗积分
     */
    @Query("SELECT SUM(ABS(pr.points)) FROM PointsRecord pr WHERE pr.userId = :userId AND pr.type = 'CONSUME'")
    Integer sumTotalConsumedPointsByUserId(@Param("userId") Long userId);
}
