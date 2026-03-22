package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Challenge;
import com.atguigu.zhinenglajifenleizhushousheji.entity.ChallengeQuestion;
import com.atguigu.zhinenglajifenleizhushousheji.service.ChallengeService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.ChallengeRankingVO;
import com.atguigu.zhinenglajifenleizhushousheji.vo.ChallengeVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 挑战赛控制器
 * 处理挑战赛相关的HTTP请求
 */
@RestController
@RequestMapping("/api/challenge")
@CrossOrigin
public class ChallengeController {
    
    private static final Logger log = LoggerFactory.getLogger(ChallengeController.class);
    
    @Autowired
    private ChallengeService challengeService;
    
    /**
     * 获取进行中的挑战赛列表
     * @return 挑战赛列表
     */
    @GetMapping("/active")
    public Map<String, Object> getActiveChallenges() {
        try {
            List<Challenge> challenges = challengeService.getActiveChallenges();
            return createSuccessResponse("获取成功", challenges);
        } catch (Exception e) {
            log.error("获取进行中的挑战赛失败", e);
            return createErrorResponse("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有挑战赛
     * @return 挑战赛列表
     */
    @GetMapping("/list")
    public Map<String, Object> getAllChallenges() {
        try {
            List<Challenge> challenges = challengeService.getAllChallenges();
            return createSuccessResponse("获取成功", challenges);
        } catch (Exception e) {
            log.error("获取挑战赛列表失败", e);
            return createErrorResponse("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取挑战赛详情
     * @param challengeId 挑战赛ID
     * @return 挑战赛详情
     */
    @GetMapping("/{challengeId}")
    public Map<String, Object> getChallengeDetail(@PathVariable Long challengeId) {
        try {
            ChallengeVO challenge = challengeService.getChallengeDetail(challengeId);
            if (challenge == null) {
                return createErrorResponse("挑战赛不存在");
            }
            return createSuccessResponse("获取成功", challenge);
        } catch (Exception e) {
            log.error("获取挑战赛详情失败", e);
            return createErrorResponse("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建挑战赛（管理员）
     * @param challenge 挑战赛信息
     * @return 创建结果
     */
    @PostMapping("/create")
    public Map<String, Object> createChallenge(@RequestBody Challenge challenge) {
        try {
            Challenge created = challengeService.createChallenge(challenge);
            return createSuccessResponse("创建成功", created);
        } catch (Exception e) {
            log.error("创建挑战赛失败", e);
            return createErrorResponse("创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 用户加入挑战赛
     * @param challengeId 挑战赛ID
     * @param params 请求参数
     * @return 加入结果
     */
    @PostMapping("/{challengeId}/join")
    public Map<String, Object> joinChallenge(@PathVariable Long challengeId, 
                                            @RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.valueOf(params.get("userId").toString());
            Long communityId = params.get("communityId") != null ? 
                Long.valueOf(params.get("communityId").toString()) : null;
            
            challengeService.joinChallenge(challengeId, userId, communityId);
            return createSuccessResponse("加入成功", null);
        } catch (Exception e) {
            log.error("加入挑战赛失败", e);
            return createErrorResponse("加入失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查用户是否已参与挑战赛
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 检查结果
     */
    @GetMapping("/{challengeId}/check-joined")
    public Map<String, Object> checkJoined(@PathVariable Long challengeId, 
                                          @RequestParam Long userId) {
        try {
            boolean hasJoined = challengeService.hasJoinedChallenge(challengeId, userId);
            Map<String, Object> data = new HashMap<>();
            data.put("hasJoined", hasJoined);
            return createSuccessResponse("查询成功", data);
        } catch (Exception e) {
            log.error("检查参与状态失败", e);
            return createErrorResponse("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取挑战赛的题目列表
     * @param challengeId 挑战赛ID
     * @return 题目列表
     */
    @GetMapping("/{challengeId}/questions")
    public Map<String, Object> getChallengeQuestions(@PathVariable Long challengeId) {
        try {
            List<ChallengeQuestion> questions = challengeService.getChallengeQuestions(challengeId);
            return createSuccessResponse("获取成功", questions);
        } catch (Exception e) {
            log.error("获取题目列表失败", e);
            return createErrorResponse("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 提交答案
     * @param challengeId 挑战赛ID
     * @param params 答案信息
     * @return 答题结果
     */
    @PostMapping("/{challengeId}/answer")
    public Map<String, Object> submitAnswer(@PathVariable Long challengeId, 
                                           @RequestBody Map<String, Object> params) {
        try {
            Long questionId = Long.valueOf(params.get("questionId").toString());
            Long userId = Long.valueOf(params.get("userId").toString());
            String userAnswer = (String) params.get("userAnswer");
            Integer answerTime = params.get("answerTime") != null ? 
                Integer.valueOf(params.get("answerTime").toString()) : 0;
            
            Map<String, Object> result = challengeService.submitAnswer(
                challengeId, questionId, userId, userAnswer, answerTime);
            return createSuccessResponse("提交成功", result);
        } catch (Exception e) {
            log.error("提交答案失败", e);
            return createErrorResponse("提交失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取挑战赛个人排名
     * @param challengeId 挑战赛ID
     * @param limit 限制数量（默认10）
     * @return 排名列表
     */
    @GetMapping("/{challengeId}/ranking")
    public Map<String, Object> getChallengeRanking(@PathVariable Long challengeId,
                                                  @RequestParam(defaultValue = "10") int limit) {
        try {
            List<ChallengeRankingVO> rankings = challengeService.getChallengeRanking(challengeId, limit);
            return createSuccessResponse("获取成功", rankings);
        } catch (Exception e) {
            log.error("获取排名失败", e);
            return createErrorResponse("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取社区排名
     * @param challengeId 挑战赛ID
     * @return 社区排名列表
     */
    @GetMapping("/{challengeId}/community-ranking")
    public Map<String, Object> getCommunityRanking(@PathVariable Long challengeId) {
        try {
            List<ChallengeRankingVO> rankings = challengeService.getCommunityRanking(challengeId);
            return createSuccessResponse("获取成功", rankings);
        } catch (Exception e) {
            log.error("获取社区排名失败", e);
            return createErrorResponse("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户的挑战赛成绩
     * @param challengeId 挑战赛ID
     * @param userId 用户ID
     * @return 成绩信息
     */
    @GetMapping("/{challengeId}/result")
    public Map<String, Object> getUserChallengeResult(@PathVariable Long challengeId,
                                                     @RequestParam Long userId) {
        try {
            Map<String, Object> result = challengeService.getUserChallengeResult(challengeId, userId);
            if (result == null) {
                return createErrorResponse("未找到参与记录");
            }
            return createSuccessResponse("获取成功", result);
        } catch (Exception e) {
            log.error("获取用户成绩失败", e);
            return createErrorResponse("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 结束挑战赛并发放奖励（管理员）
     * @param challengeId 挑战赛ID
     * @return 操作结果
     */
    @PostMapping("/{challengeId}/end")
    public Map<String, Object> endChallenge(@PathVariable Long challengeId) {
        try {
            challengeService.endChallenge(challengeId);
            return createSuccessResponse("挑战赛已结束，奖励已发放", null);
        } catch (Exception e) {
            log.error("结束挑战赛失败", e);
            return createErrorResponse("操作失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加题目到挑战赛（管理员）
     * @param challengeId 挑战赛ID
     * @param question 题目信息
     * @return 添加结果
     */
    @PostMapping("/{challengeId}/questions")
    public Map<String, Object> addQuestion(@PathVariable Long challengeId, 
                                          @RequestBody ChallengeQuestion question) {
        try {
            question.setChallengeId(challengeId);
            ChallengeQuestion added = challengeService.addQuestion(question);
            return createSuccessResponse("添加成功", added);
        } catch (Exception e) {
            log.error("添加题目失败", e);
            return createErrorResponse("添加失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建成功响应
     */
    private Map<String, Object> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        return response;
    }
    
    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}
