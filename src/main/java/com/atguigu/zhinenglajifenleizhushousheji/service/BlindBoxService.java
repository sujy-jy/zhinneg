package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.BlindBoxQuestion;
import com.atguigu.zhinenglajifenleizhushousheji.entity.UserBadge;
import com.atguigu.zhinenglajifenleizhushousheji.entity.UserWrongAnswer;
import com.atguigu.zhinenglajifenleizhushousheji.repository.BlindBoxQuestionRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserBadgeRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserWrongAnswerRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 垃圾盲盒游戏服务类
 */
@Service
public class BlindBoxService {
    
    private static final Logger log = LoggerFactory.getLogger(BlindBoxService.class);
    
    // 徽章定义
    private static final int[] BADGE_THRESHOLDS = {5, 10, 20, 50}; // 徽章解锁阈值
    private static final String[] BADGE_NAMES = {"分类新手", "分类能手", "分类达人", "分类专家"};
    private static final String[] BADGE_DESCRIPTIONS = {
        "完成5道垃圾分类题", 
        "完成10道垃圾分类题", 
        "完成20道垃圾分类题", 
        "完成50道垃圾分类题"
    };
    
    @Autowired
    private BlindBoxQuestionRepository blindBoxQuestionRepository;
    
    @Autowired
    private UserBadgeRepository userBadgeRepository;
    
    @Autowired
    private UserWrongAnswerRepository userWrongAnswerRepository;
    
    /**
     * 开始游戏
     * 
     * @param userId 用户ID
     * @param difficulty 难度等级
     * @return 游戏数据
     */
    public BlindBoxVO startGame(String userId, Integer difficulty) {
        try {
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(true);
            
            // 获取随机题目
            List<BlindBoxQuestion> questions = blindBoxQuestionRepository.findRandomByDifficulty(difficulty, PageRequest.of(0, 10));
            
            if (questions.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMsg("暂无题目");
                return result;
            }
            
            // 转换为VO对象
            List<com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO.BlindBoxQuestion> voQuestions = 
                questions.stream().map(q -> new com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO.BlindBoxQuestion(
                    q.getId(), q.getQuestion(), q.getCategory(), q.getTip(), q.getDifficulty()
                )).collect(Collectors.toList());
            
            result.setQuestions(voQuestions);
            result.setTotalQuestions(questions.size());
            result.setAnsweredQuestions(0);
            result.setScore(0);
            
            // 获取用户徽章
            List<UserBadge> badges = userBadgeRepository.findByUserId(userId);
            List<com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO.UserBadge> voBadges = 
                badges.stream().map(b -> new com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO.UserBadge(
                    b.getId(), b.getUserId(), b.getBadgeName(), b.getBadgeDescription(), b.getQuestionCount()
                )).collect(Collectors.toList());
            result.setBadges(voBadges);
            
            return result;
        } catch (Exception e) {
            log.error("开始游戏失败", e);
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(false);
            result.setErrorMsg("开始游戏失败: " + e.getMessage());
            return result;
        }
    }
    
    /**
     * 回答问题
     * 
     * @param userId 用户ID
     * @param questionId 题目ID
     * @param answer 用户答案
     * @return 回答结果
     */
    public BlindBoxVO answerQuestion(String userId, Long questionId, String answer) {
        try {
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(true);
            
            // 获取题目
            BlindBoxQuestion question = blindBoxQuestionRepository.findById(questionId).orElse(null);
            if (question == null) {
                result.setSuccess(false);
                result.setErrorMsg("题目不存在");
                return result;
            }
            
            // 判断答案是否正确
            boolean isCorrect = question.getCategory().equals(answer);
            result.setCorrect(isCorrect);
            result.setTip(question.getTip());
            
            // 如果答错，记录错题
            if (!isCorrect) {
                UserWrongAnswer wrongAnswer = userWrongAnswerRepository.findByUserIdAndQuestionId(userId, questionId);
                if (wrongAnswer == null) {
                    wrongAnswer = new UserWrongAnswer();
                    wrongAnswer.setUserId(userId);
                    wrongAnswer.setQuestionId(questionId);
                    wrongAnswer.setUserAnswer(answer);
                    wrongAnswer.setWrongTime(LocalDateTime.now());
                    wrongAnswer.setWrongCount(1);
                } else {
                    wrongAnswer.setWrongCount(wrongAnswer.getWrongCount() + 1);
                    wrongAnswer.setWrongTime(LocalDateTime.now());
                }
                userWrongAnswerRepository.save(wrongAnswer);
            }
            
            // 检查是否需要解锁徽章
            checkAndUnlockBadges(userId);
            
            return result;
        } catch (Exception e) {
            log.error("回答问题失败", e);
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(false);
            result.setErrorMsg("回答问题失败: " + e.getMessage());
            return result;
        }
    }
    
    /**
     * 检查并解锁徽章
     * 
     * @param userId 用户ID
     */
    private void checkAndUnlockBadges(String userId) {
        try {
            // 获取用户答题总数
            List<Long> answeredQuestionIds = userWrongAnswerRepository.findWrongQuestionIdsByUserId(userId);
            long totalAnswered = answeredQuestionIds.size();
            
            // 获取用户已有的徽章
            List<UserBadge> existingBadges = userBadgeRepository.findByUserId(userId);
            
            // 检查是否可以解锁新徽章
            for (int i = 0; i < BADGE_THRESHOLDS.length; i++) {
                int threshold = BADGE_THRESHOLDS[i];
                String badgeName = BADGE_NAMES[i];
                // 如果答题数达到阈值且还没有该徽章，则解锁
                if (totalAnswered >= threshold && 
                    existingBadges.stream().noneMatch(badge -> badge.getBadgeName().equals(badgeName))) {
                    
                    UserBadge newBadge = new UserBadge();
                    newBadge.setUserId(userId);
                    newBadge.setBadgeName(badgeName);
                    newBadge.setBadgeDescription(BADGE_DESCRIPTIONS[i]);
                    newBadge.setAcquireTime(LocalDateTime.now());
                    newBadge.setQuestionCount(threshold);
                    userBadgeRepository.save(newBadge);
                    
                    log.info("用户 {} 解锁新徽章: {}", userId, badgeName);
                }
            }
        } catch (Exception e) {
            log.error("检查并解锁徽章失败", e);
        }
    }
    
    /**
     * 获取用户徽章
     * 
     * @param userId 用户ID
     * @return 徽章列表
     */
    public BlindBoxVO getUserBadges(String userId) {
        try {
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(true);
            
            List<UserBadge> badges = userBadgeRepository.findByUserId(userId);
            List<com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO.UserBadge> voBadges = 
                badges.stream().map(b -> new com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO.UserBadge(
                    b.getId(), b.getUserId(), b.getBadgeName(), b.getBadgeDescription(), b.getQuestionCount()
                )).collect(Collectors.toList());
            result.setBadges(voBadges);
            
            return result;
        } catch (Exception e) {
            log.error("获取用户徽章失败", e);
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(false);
            result.setErrorMsg("获取用户徽章失败: " + e.getMessage());
            return result;
        }
    }
    
    /**
     * 获取错题本
     * 
     * @param userId 用户ID
     * @return 错题列表
     */
    public BlindBoxVO getWrongAnswers(String userId) {
        try {
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(true);
            
            // 获取用户错题ID列表
            List<Long> wrongQuestionIds = userWrongAnswerRepository.findWrongQuestionIdsByUserId(userId);
            
            if (!wrongQuestionIds.isEmpty()) {
                // 获取错题详情
                List<BlindBoxQuestion> wrongQuestions = blindBoxQuestionRepository.findByIdIn(wrongQuestionIds);
                
                // 转换为VO对象
                List<com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO.BlindBoxQuestion> voQuestions = 
                    wrongQuestions.stream().map(q -> new com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO.BlindBoxQuestion(
                        q.getId(), q.getQuestion(), q.getCategory(), q.getTip(), q.getDifficulty()
                    )).collect(Collectors.toList());
                
                result.setQuestions(voQuestions);
            }
            
            return result;
        } catch (Exception e) {
            log.error("获取错题本失败", e);
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(false);
            result.setErrorMsg("获取错题本失败: " + e.getMessage());
            return result;
        }
    }
}