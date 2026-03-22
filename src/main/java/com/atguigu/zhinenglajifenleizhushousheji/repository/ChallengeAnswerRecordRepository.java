package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.ChallengeAnswerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 挑战赛答题记录数据访问层
 */
@Repository
public interface ChallengeAnswerRecordRepository extends JpaRepository<ChallengeAnswerRecord, Long> {
    
    /**
     * 根据挑战赛ID和用户ID查询答题记录
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 答题记录列表
     */
    List<ChallengeAnswerRecord> findByChallengeIdAndUserIdOrderByAnsweredAtAsc(Long challengeId, Long userId);
    
    /**
     * 根据挑战赛ID、用户ID和题目ID查询答题记录
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @param questionId 题目ID
     * @return 答题记录
     */
    ChallengeAnswerRecord findByChallengeIdAndUserIdAndQuestionId(Long challengeId, Long userId, Long questionId);
    
    /**
     * 检查用户是否已回答某题
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @param questionId 题目ID
     * @return 是否存在
     */
    boolean existsByChallengeIdAndUserIdAndQuestionId(Long challengeId, Long userId, Long questionId);
    
    /**
     * 统计用户的答题数量
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 答题数量
     */
    long countByChallengeIdAndUserId(Long challengeId, Long userId);
    
    /**
     * 统计用户的正确答题数量
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 正确答题数量
     */
    long countByChallengeIdAndUserIdAndIsCorrect(Long challengeId, Long userId, Integer isCorrect);
    
    /**
     * 统计用户获得的总积分
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 总积分
     */
    @Query("SELECT SUM(car.earnedPoints) FROM ChallengeAnswerRecord car WHERE car.challengeId = :challengeId AND car.userId = :userId")
    Integer sumEarnedPointsByChallengeIdAndUserId(@Param("challengeId") Long challengeId, @Param("userId") Long userId);
    
    /**
     * 查询用户的平均答题时间
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 平均答题时间
     */
    @Query("SELECT AVG(car.answerTime) FROM ChallengeAnswerRecord car WHERE car.challengeId = :challengeId AND car.userId = :userId")
    Double findAverageAnswerTimeByChallengeIdAndUserId(@Param("challengeId") Long challengeId, @Param("userId") Long userId);
    
    /**
     * 删除用户的所有答题记录（用于重考）
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     */
    void deleteByChallengeIdAndUserId(Long challengeId, Long userId);
}
