package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.ChallengeQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 挑战赛题目数据访问层
 */
@Repository
public interface ChallengeQuestionRepository extends JpaRepository<ChallengeQuestion, Long> {
    
    /**
     * 根据挑战赛ID查询所有题目
     * @param challengeId 挑战赛ID
     * @return 题目列表
     */
    List<ChallengeQuestion> findByChallengeIdOrderBySortOrderAsc(Long challengeId);
    
    /**
     * 根据挑战赛ID和题目类型查询题目
     * @param challengeId 挑战赛ID
     * @param questionType 题目类型
     * @return 题目列表
     */
    List<ChallengeQuestion> findByChallengeIdAndQuestionTypeOrderBySortOrderAsc(Long challengeId, Integer questionType);
    
    /**
     * 根据挑战赛ID和难度查询题目
     * @param challengeId 挑战赛ID
     * @param difficulty 难度
     * @return 题目列表
     */
    List<ChallengeQuestion> findByChallengeIdAndDifficultyOrderBySortOrderAsc(Long challengeId, Integer difficulty);
    
    /**
     * 统计挑战赛的题目数量
     * @param challengeId 挑战赛ID
     * @return 题目数量
     */
    long countByChallengeId(Long challengeId);
    
    /**
     * 根据挑战赛ID查询题目总分
     * @param challengeId 挑战赛ID
     * @return 总分
     */
    @Query("SELECT SUM(q.points) FROM ChallengeQuestion q WHERE q.challengeId = :challengeId")
    Integer sumPointsByChallengeId(@Param("challengeId") Long challengeId);
    
    /**
     * 随机获取指定数量的题目
     * @param challengeId 挑战赛ID
     * @param limit 数量限制
     * @return 题目列表
     */
    @Query(value = "SELECT * FROM challenge_question WHERE challenge_id = :challengeId ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<ChallengeQuestion> findRandomQuestions(@Param("challengeId") Long challengeId, @Param("limit") int limit);
}
