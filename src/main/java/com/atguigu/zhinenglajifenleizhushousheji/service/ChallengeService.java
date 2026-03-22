package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.*;
import com.atguigu.zhinenglajifenleizhushousheji.repository.*;
import com.atguigu.zhinenglajifenleizhushousheji.vo.ChallengeRankingVO;
import com.atguigu.zhinenglajifenleizhushousheji.vo.ChallengeVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 挑战赛服务类
 * 处理挑战赛相关的业务逻辑
 */
@Service
public class ChallengeService {
    
    private static final Logger log = LoggerFactory.getLogger(ChallengeService.class);
    
    @Autowired
    private ChallengeRepository challengeRepository;
    
    @Autowired
    private ChallengeParticipantRepository participantRepository;
    
    @Autowired
    private ChallengeQuestionRepository questionRepository;
    
    @Autowired
    private ChallengeAnswerRecordRepository answerRecordRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CommunityRepository communityRepository;
    
    @Autowired
    private VirtualWalletService walletService;
    
    private ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 创建挑战赛
     * @param challenge 挑战赛信息
     * @return 创建后的挑战赛
     */
    @Transactional
    public Challenge createChallenge(Challenge challenge) {
        challenge.setStatus(0);
        challenge.setCreatedAt(LocalDateTime.now());
        Challenge saved = challengeRepository.save(challenge);
        log.info("创建挑战赛成功: {}", saved.getChallengeName());
        return saved;
    }
    
    /**
     * 获取进行中的挑战赛列表
     * @return 挑战赛列表
     */
    public List<Challenge> getActiveChallenges() {
        return challengeRepository.findActiveChallenges(LocalDateTime.now());
    }
    
    /**
     * 获取所有挑战赛
     * @return 挑战赛列表
     */
    public List<Challenge> getAllChallenges() {
        return challengeRepository.findAll();
    }
    
    /**
     * 获取挑战赛详情
     * @param challengeId 挑战赛ID
     * @return 挑战赛详情VO
     */
    public ChallengeVO getChallengeDetail(Long challengeId) {
        Challenge challenge = challengeRepository.findById(challengeId).orElse(null);
        if (challenge == null) {
            return null;
        }
        
        ChallengeVO vo = new ChallengeVO();
        vo.setId(challenge.getId());
        vo.setChallengeName(challenge.getChallengeName());
        vo.setDescription(challenge.getDescription());
        vo.setStartTime(challenge.getStartTime());
        vo.setEndTime(challenge.getEndTime());
        vo.setChallengeType(challenge.getChallengeType());
        vo.setStatus(challenge.getStatus());
        vo.setTotalPoints(challenge.getTotalPoints());
        
        // 获取题目数量
        long questionCount = questionRepository.countByChallengeId(challengeId);
        vo.setQuestionCount((int) questionCount);
        
        // 获取参与人数
        long participantCount = participantRepository.countByChallengeId(challengeId);
        vo.setParticipantCount((int) participantCount);
        
        return vo;
    }
    
    /**
     * 用户加入挑战赛
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @param communityId 社区ID（社区赛时必填）
     */
    @Transactional
    public void joinChallenge(Long challengeId, Long userId, Long communityId) {
        Challenge challenge = challengeRepository.findById(challengeId)
            .orElseThrow(() -> new RuntimeException("挑战赛不存在"));
        
        // 检查挑战赛状态
        if (challenge.getStatus() != 1) {
            throw new RuntimeException("挑战赛未开始或已结束");
        }
        
        // 检查是否已参与
        if (participantRepository.existsByChallengeIdAndUserId(challengeId, userId)) {
            throw new RuntimeException("您已参与该挑战赛");
        }
        
        // 如果是社区赛，检查社区ID
        if (challenge.getChallengeType() == 1 && communityId == null) {
            throw new RuntimeException("社区赛需要选择所属社区");
        }
        
        ChallengeParticipant participant = new ChallengeParticipant();
        participant.setChallengeId(challengeId);
        participant.setUserId(userId);
        participant.setCommunityId(communityId);
        participant.setTotalScore(0);
        participant.setCorrectCount(0);
        participant.setWrongCount(0);
        participant.setJoinedAt(LocalDateTime.now());
        participant.setLastUpdated(LocalDateTime.now());
        
        participantRepository.save(participant);
        log.info("用户 {} 加入挑战赛 {}", userId, challengeId);
    }
    
    /**
     * 获取挑战赛的题目列表
     * @param challengeId 挑战赛ID
     * @return 题目列表
     */
    public List<ChallengeQuestion> getChallengeQuestions(Long challengeId) {
        return questionRepository.findByChallengeIdOrderBySortOrderAsc(challengeId);
    }
    
    /**
     * 提交答案
     * @param challengeId 挑战赛ID
     * @param questionId 题目ID
     * @param userId 用户ID
     * @param userAnswer 用户答案
     * @param answerTime 答题用时（秒）
     * @return 答题结果
     */
    @Transactional
    public Map<String, Object> submitAnswer(Long challengeId, Long questionId, 
                                          Long userId, String userAnswer, Integer answerTime) {
        // 获取题目信息
        ChallengeQuestion question = questionRepository.findById(questionId)
            .orElseThrow(() -> new RuntimeException("题目不存在"));
        
        // 获取用户参与记录
        ChallengeParticipant participant = participantRepository
            .findByChallengeIdAndUserId(challengeId, userId)
            .orElseThrow(() -> new RuntimeException("您未参与该挑战赛"));
        
        // 检查是否已回答过该题
        if (answerRecordRepository.existsByChallengeIdAndUserIdAndQuestionId(challengeId, userId, questionId)) {
            throw new RuntimeException("您已回答过该题目");
        }
        
        // 判断答案是否正确
        boolean isCorrect = question.getCorrectAnswer().equalsIgnoreCase(userAnswer);
        int earnedPoints = isCorrect ? question.getPoints() : 0;
        
        // 保存答题记录
        ChallengeAnswerRecord record = new ChallengeAnswerRecord();
        record.setChallengeId(challengeId);
        record.setQuestionId(questionId);
        record.setUserId(userId);
        record.setUserAnswer(userAnswer);
        record.setIsCorrect(isCorrect ? 1 : 0);
        record.setEarnedPoints(earnedPoints);
        record.setAnswerTime(answerTime);
        record.setAnsweredAt(LocalDateTime.now());
        answerRecordRepository.save(record);
        
        // 更新用户成绩
        participant.setTotalScore(participant.getTotalScore() + earnedPoints);
        if (isCorrect) {
            participant.setCorrectCount(participant.getCorrectCount() + 1);
        } else {
            participant.setWrongCount(participant.getWrongCount() + 1);
        }
        participant.setLastUpdated(LocalDateTime.now());
        participantRepository.save(participant);
        
        // 更新排名
        updateUserRank(challengeId, userId);
        
        log.info("用户 {} 在挑战赛 {} 中答题 {}, 结果: {}", 
                userId, challengeId, questionId, isCorrect ? "正确" : "错误");
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("isCorrect", isCorrect);
        result.put("earnedPoints", earnedPoints);
        result.put("correctAnswer", question.getCorrectAnswer());
        result.put("totalScore", participant.getTotalScore());
        
        return result;
    }
    
    /**
     * 更新用户排名
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     */
    private void updateUserRank(Long challengeId, Long userId) {
        Integer rank = participantRepository.findUserRankPosition(challengeId, userId);
        if (rank != null) {
            ChallengeParticipant participant = participantRepository
                .findByChallengeIdAndUserId(challengeId, userId).orElse(null);
            if (participant != null) {
                participant.setRankPosition(rank);
                participantRepository.save(participant);
            }
        }
    }
    
    /**
     * 获取挑战赛个人排名
     * @param challengeId 挑战赛ID
     * @param limit 限制数量
     * @return 排名列表
     */
    public List<ChallengeRankingVO> getChallengeRanking(Long challengeId, int limit) {
        List<ChallengeParticipant> participants = participantRepository
            .findByChallengeIdOrderByTotalScoreDesc(challengeId);
        
        List<ChallengeRankingVO> rankings = new ArrayList<>();
        int rank = 1;
        for (ChallengeParticipant participant : participants) {
            if (rank > limit) break;
            
            User user = userRepository.findById(participant.getUserId()).orElse(null);
            Community community = participant.getCommunityId() != null ? 
                communityRepository.findById(participant.getCommunityId()).orElse(null) : null;
            
            ChallengeRankingVO vo = new ChallengeRankingVO();
            vo.setId(participant.getUserId());
            vo.setName(user != null ? user.getUsername() : "未知用户");
            vo.setCommunityName(community != null ? community.getCommunityName() : null);
            vo.setTotalScore(participant.getTotalScore());
            vo.setCorrectCount(participant.getCorrectCount());
            vo.setWrongCount(participant.getWrongCount());
            vo.setRankPosition(rank);
            
            int total = participant.getCorrectCount() + participant.getWrongCount();
            vo.setAccuracyRate(total > 0 ? (double) participant.getCorrectCount() / total * 100 : 0.0);
            
            rankings.add(vo);
            rank++;
        }
        
        return rankings;
    }
    
    /**
     * 获取社区排名
     * @param challengeId 挑战赛ID
     * @return 社区排名列表
     */
    public List<ChallengeRankingVO> getCommunityRanking(Long challengeId) {
        Challenge challenge = challengeRepository.findById(challengeId).orElse(null);
        if (challenge == null || challenge.getChallengeType() != 1) {
            return new ArrayList<>();
        }
        
        // 获取所有参与者的社区ID
        List<ChallengeParticipant> participants = participantRepository
            .findByChallengeIdOrderByTotalScoreDesc(challengeId);
        
        Map<Long, ChallengeRankingVO> communityMap = new HashMap<>();
        
        for (ChallengeParticipant participant : participants) {
            if (participant.getCommunityId() == null) continue;
            
            Long communityId = participant.getCommunityId();
            ChallengeRankingVO vo = communityMap.get(communityId);
            
            if (vo == null) {
                Community community = communityRepository.findById(communityId).orElse(null);
                if (community == null) continue;
                
                vo = new ChallengeRankingVO();
                vo.setId(communityId);
                vo.setName(community.getCommunityName());
                vo.setParticipantCount(0);
                vo.setTotalScore(0);
                vo.setCorrectCount(0);
                vo.setWrongCount(0);
                communityMap.put(communityId, vo);
            }
            
            vo.setParticipantCount(vo.getParticipantCount() + 1);
            vo.setTotalScore(vo.getTotalScore() + participant.getTotalScore());
            vo.setCorrectCount(vo.getCorrectCount() + participant.getCorrectCount());
            vo.setWrongCount(vo.getWrongCount() + participant.getWrongCount());
        }
        
        List<ChallengeRankingVO> rankings = new ArrayList<>(communityMap.values());
        rankings.sort((a, b) -> b.getTotalScore().compareTo(a.getTotalScore()));
        
        int rank = 1;
        for (ChallengeRankingVO vo : rankings) {
            vo.setRankPosition(rank++);
            int total = vo.getCorrectCount() + vo.getWrongCount();
            vo.setAccuracyRate(total > 0 ? (double) vo.getCorrectCount() / total * 100 : 0.0);
        }
        
        return rankings;
    }
    
    /**
     * 获取用户的挑战赛成绩
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 成绩信息
     */
    public Map<String, Object> getUserChallengeResult(Long challengeId, Long userId) {
        ChallengeParticipant participant = participantRepository
            .findByChallengeIdAndUserId(challengeId, userId)
            .orElse(null);
        
        if (participant == null) {
            return null;
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalScore", participant.getTotalScore());
        result.put("correctCount", participant.getCorrectCount());
        result.put("wrongCount", participant.getWrongCount());
        result.put("rankPosition", participant.getRankPosition());
        
        int total = participant.getCorrectCount() + participant.getWrongCount();
        result.put("accuracyRate", total > 0 ? (double) participant.getCorrectCount() / total * 100 : 0.0);
        
        // 获取答题记录
        List<ChallengeAnswerRecord> records = answerRecordRepository
            .findByChallengeIdAndUserIdOrderByAnsweredAtAsc(challengeId, userId);
        result.put("answeredCount", records.size());
        
        // 获取总题数
        long totalQuestions = questionRepository.countByChallengeId(challengeId);
        result.put("totalQuestions", totalQuestions);
        
        return result;
    }
    
    /**
     * 结束挑战赛并发放奖励
     * @param challengeId 挑战赛ID
     */
    @Transactional
    public void endChallenge(Long challengeId) {
        Challenge challenge = challengeRepository.findById(challengeId)
            .orElseThrow(() -> new RuntimeException("挑战赛不存在"));
        
        challenge.setStatus(2);
        challengeRepository.save(challenge);
        
        // 获取前10名发放奖励
        List<ChallengeRankingVO> rankings = getChallengeRanking(challengeId, 10);
        
        for (int i = 0; i < rankings.size(); i++) {
            ChallengeRankingVO ranking = rankings.get(i);
            int rank = i + 1;
            int rewardPoints = calculateRewardPoints(rank, challenge.getTotalPoints());
            
            if (rewardPoints > 0) {
                walletService.addBalance(ranking.getId(), rewardPoints);
                log.info("用户 {} 获得挑战赛 {} 第{}名奖励 {} 环保币",
                        ranking.getId(), challengeId, rank, rewardPoints);
            }
        }
        
        log.info("挑战赛 {} 已结束，奖励发放完成", challengeId);
    }
    
    /**
     * 计算奖励积分
     * @param rank 排名
     * @param totalPoints 总积分池
     * @return 奖励积分
     */
    private int calculateRewardPoints(int rank, int totalPoints) {
        if (rank == 1) return (int) (totalPoints * 0.30);
        if (rank == 2) return (int) (totalPoints * 0.20);
        if (rank == 3) return (int) (totalPoints * 0.10);
        if (rank <= 5) return (int) (totalPoints * 0.05);
        if (rank <= 10) return (int) (totalPoints * 0.02);
        return 0;
    }
    
    /**
     * 检查用户是否已参与挑战赛
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 是否已参与
     */
    public boolean hasJoinedChallenge(Long challengeId, Long userId) {
        return participantRepository.existsByChallengeIdAndUserId(challengeId, userId);
    }
    
    /**
     * 添加题目到挑战赛
     * @param question 题目信息
     * @return 添加后的题目
     */
    @Transactional
    public ChallengeQuestion addQuestion(ChallengeQuestion question) {
        question.setCreatedAt(LocalDateTime.now());
        ChallengeQuestion saved = questionRepository.save(question);
        log.info("为挑战赛 {} 添加题目 {}", question.getChallengeId(), saved.getId());
        return saved;
    }
}
