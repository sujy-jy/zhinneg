package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.ChallengeParticipant;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 挑战赛参与数据访问层
 */
@Repository
public interface ChallengeParticipantRepository extends JpaRepository<ChallengeParticipant, Long> {
    
    /**
     * 根据挑战赛ID和用户ID查询参与记录
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 参与记录
     */
    Optional<ChallengeParticipant> findByChallengeIdAndUserId(Long challengeId, Long userId);
    
    /**
     * 检查用户是否已参与挑战赛
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 是否存在
     */
    boolean existsByChallengeIdAndUserId(Long challengeId, Long userId);
    
    /**
     * 根据挑战赛ID查询参与人数
     * @param challengeId 挑战赛ID
     * @return 参与人数
     */
    long countByChallengeId(Long challengeId);
    
    /**
     * 根据挑战赛ID查询所有参与者
     * @param challengeId 挑战赛ID
     * @return 参与记录列表
     */
    List<ChallengeParticipant> findByChallengeIdOrderByTotalScoreDesc(Long challengeId);
    
    /**
     * 查询排名前N的参与者
     * @param challengeId 挑战赛ID
     * @param pageable 分页参数
     * @return 参与记录列表
     */
    List<ChallengeParticipant> findTopByChallengeIdOrderByTotalScoreDesc(Long challengeId, Pageable pageable);
    
    /**
     * 根据挑战赛ID和社区ID查询参与记录
     * @param challengeId 挑战赛ID
     * @param communityId 社区ID
     * @return 参与记录列表
     */
    List<ChallengeParticipant> findByChallengeIdAndCommunityId(Long challengeId, Long communityId);
    
    /**
     * 查询社区排名
     * @param challengeId 挑战赛ID
     * @return 社区排名列表
     */
    @Query("SELECT new com.atguigu.zhinenglajifenleizhushousheji.vo.ChallengeRankingVO(" +
           "c.id, c.communityName, COUNT(cp.id), SUM(cp.totalScore), " +
           "SUM(cp.correctCount), SUM(cp.wrongCount), 0) " +
           "FROM ChallengeParticipant cp " +
           "JOIN Community c ON cp.communityId = c.id " +
           "WHERE cp.challengeId = :challengeId AND cp.communityId IS NOT NULL " +
           "GROUP BY c.id, c.communityName " +
           "ORDER BY SUM(cp.totalScore) DESC")
    List<com.atguigu.zhinenglajifenleizhushousheji.vo.ChallengeRankingVO> findCommunityRanking(@Param("challengeId") Long challengeId);
    
    /**
     * 查询个人排名
     * @param challengeId 挑战赛ID
     * @param limit 限制数量
     * @return 排名列表
     */
    @Query("SELECT new com.atguigu.zhinenglajifenleizhushousheji.vo.ChallengeRankingVO(" +
           "u.id, u.username, c.communityName, cp.totalScore, " +
           "cp.correctCount, cp.wrongCount, 0) " +
           "FROM ChallengeParticipant cp " +
           "JOIN User u ON cp.userId = u.id " +
           "LEFT JOIN Community c ON cp.communityId = c.id " +
           "WHERE cp.challengeId = :challengeId " +
           "ORDER BY cp.totalScore DESC")
    List<com.atguigu.zhinenglajifenleizhushousheji.vo.ChallengeRankingVO> findTopParticipantsByScore(
            @Param("challengeId") Long challengeId, Pageable pageable);
    
    /**
     * 查询用户的排名位置
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 排名
     */
    @Query("SELECT COUNT(cp2) + 1 FROM ChallengeParticipant cp2 " +
           "WHERE cp2.challengeId = :challengeId AND cp2.totalScore > " +
           "(SELECT cp.totalScore FROM ChallengeParticipant cp WHERE cp.challengeId = :challengeId AND cp.userId = :userId)")
    Integer findUserRankPosition(@Param("challengeId") Long challengeId, @Param("userId") Long userId);
}
