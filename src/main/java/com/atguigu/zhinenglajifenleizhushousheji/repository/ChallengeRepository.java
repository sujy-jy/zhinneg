package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Challenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 挑战赛数据访问层
 */
@Repository
public interface ChallengeRepository extends JpaRepository<Challenge, Long> {
    
    /**
     * 根据状态和时间范围查询挑战赛
     * @param status 状态
     * @param currentTime 当前时间
     * @return 挑战赛列表
     */
    @Query("SELECT c FROM Challenge c WHERE c.status = :status AND c.startTime <= :currentTime AND c.endTime >= :currentTime")
    List<Challenge> findByStatusAndTimeRange(@Param("status") Integer status, @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 查询进行中的挑战赛
     * @param currentTime 当前时间
     * @return 挑战赛列表
     */
    @Query("SELECT c FROM Challenge c WHERE c.status = 1 AND c.startTime <= :currentTime AND c.endTime >= :currentTime")
    List<Challenge> findActiveChallenges(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 查询即将开始的挑战赛
     * @param currentTime 当前时间
     * @return 挑战赛列表
     */
    @Query("SELECT c FROM Challenge c WHERE c.status = 0 AND c.startTime > :currentTime ORDER BY c.startTime ASC")
    List<Challenge> findUpcomingChallenges(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 查询已结束的挑战赛
     * @param currentTime 当前时间
     * @return 挑战赛列表
     */
    @Query("SELECT c FROM Challenge c WHERE c.status = 2 OR c.endTime < :currentTime ORDER BY c.endTime DESC")
    List<Challenge> findEndedChallenges(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根据类型查询挑战赛
     * @param challengeType 挑战赛类型
     * @return 挑战赛列表
     */
    List<Challenge> findByChallengeTypeOrderByStartTimeDesc(Integer challengeType);
    
    /**
     * 查询所有进行中的挑战赛
     * @return 挑战赛列表
     */
    List<Challenge> findByStatusOrderByStartTimeDesc(Integer status);
}
