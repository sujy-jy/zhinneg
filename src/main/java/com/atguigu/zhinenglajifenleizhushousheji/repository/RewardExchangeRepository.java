package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RewardExchange;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 权益兑换记录数据访问层
 */
@Repository
public interface RewardExchangeRepository extends JpaRepository<RewardExchange, Long> {

    /**
     * 查询用户的兑换记录
     * @param userId 用户ID
     * @return 兑换记录列表
     */
    List<RewardExchange> findByUserIdOrderByExchangeTimeDesc(Long userId);

    /**
     * 分页查询用户的兑换记录
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 分页兑换记录
     */
    Page<RewardExchange> findByUserIdOrderByExchangeTimeDesc(Long userId, Pageable pageable);

    /**
     * 查询用户特定商品的兑换记录
     * @param userId 用户ID
     * @param rewardId 商品ID
     * @return 兑换记录列表
     */
    List<RewardExchange> findByUserIdAndRewardId(Long userId, Long rewardId);

    /**
     * 统计用户兑换特定商品的次数
     * @param userId 用户ID
     * @param rewardId 商品ID
     * @param status 状态（可选）
     * @return 兑换次数
     */
    @Query("SELECT COUNT(re) FROM RewardExchange re WHERE re.userId = :userId AND re.rewardId = :rewardId " +
           "AND (:status IS NULL OR re.status = :status)")
    Long countByUserIdAndRewardIdAndStatus(@Param("userId") Long userId, @Param("rewardId") Long rewardId, @Param("status") String status);

    /**
     * 统计用户兑换特定商品的次数（不包括已取消的）
     * @param userId 用户ID
     * @param rewardId 商品ID
     * @return 兑换次数
     */
    @Query("SELECT COUNT(re) FROM RewardExchange re WHERE re.userId = :userId AND re.rewardId = :rewardId AND re.status != 'CANCELLED'")
    Long countValidExchangesByUserAndReward(@Param("userId") Long userId, @Param("rewardId") Long rewardId);

    /**
     * 查询特定状态的兑换记录
     * @param status 状态
     * @return 兑换记录列表
     */
    List<RewardExchange> findByStatusOrderByExchangeTimeDesc(String status);

    /**
     * 分页查询特定状态的兑换记录
     * @param status 状态
     * @param pageable 分页参数
     * @return 分页兑换记录
     */
    Page<RewardExchange> findByStatusOrderByExchangeTimeDesc(String status, Pageable pageable);

    /**
     * 查询用户在时间段内的兑换记录
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 兑换记录列表
     */
    @Query("SELECT re FROM RewardExchange re WHERE re.userId = :userId AND re.exchangeTime BETWEEN :startTime AND :endTime ORDER BY re.exchangeTime DESC")
    List<RewardExchange> findByUserIdAndTimeRange(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 统计用户总兑换次数
     * @param userId 用户ID
     * @return 兑换次数
     */
    @Query("SELECT COUNT(re) FROM RewardExchange re WHERE re.userId = :userId AND re.status != 'CANCELLED'")
    Long countTotalExchangesByUserId(@Param("userId") Long userId);

    /**
     * 统计用户总消耗积分
     * @param userId 用户ID
     * @return 总消耗积分
     */
    @Query("SELECT SUM(re.points) FROM RewardExchange re WHERE re.userId = :userId AND re.status != 'CANCELLED'")
    Integer sumTotalPointsConsumedByUserId(@Param("userId") Long userId);

    /**
     * 查询最近的兑换记录
     * @param limit 限制数量
     * @return 兑换记录列表
     */
    @Query("SELECT re FROM RewardExchange re ORDER BY re.exchangeTime DESC")
    List<RewardExchange> findRecentExchanges(Pageable pageable);

    /**
     * 查询用户最近的兑换记录
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 兑换记录列表
     */
    @Query("SELECT re FROM RewardExchange re WHERE re.userId = :userId ORDER BY re.exchangeTime DESC")
    List<RewardExchange> findRecentByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * 根据ID和用户ID查询兑换记录
     * @param id 记录ID
     * @param userId 用户ID
     * @return 兑换记录
     */
    Optional<RewardExchange> findByIdAndUserId(Long id, Long userId);
}
