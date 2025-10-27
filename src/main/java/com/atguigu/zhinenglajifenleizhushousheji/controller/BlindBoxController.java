package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.BlindBoxService;
import com.atguigu.zhinenglajifenleizhushousheji.service.VirtualWalletService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.BlindBoxVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

/**
 * 垃圾盲盒游戏控制器
 */
@RestController
@RequestMapping("/api/blindbox")
@CrossOrigin
public class BlindBoxController {
    
    private static final Logger log = LoggerFactory.getLogger(BlindBoxController.class);
    
    @Autowired
    private BlindBoxService blindBoxService;
    
    @Autowired
    private VirtualWalletService virtualWalletService;
    
    /**
     * 开始游戏
     * 
     * @param userId 用户ID
     * @param difficulty 难度等级
     * @return 游戏数据
     */
    @GetMapping("/start")
    public BlindBoxVO startGame(@RequestParam String userId, 
                               @RequestParam(defaultValue = "1") Integer difficulty) {
        try {
            log.info("用户 {} 开始垃圾盲盒游戏，难度等级: {}", userId, difficulty);
            return blindBoxService.startGame(userId, difficulty);
        } catch (Exception e) {
            log.error("用户 {} 开始垃圾盲盒游戏失败", userId, e);
            throw e;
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
    @PostMapping("/answer")
    public BlindBoxVO answerQuestion(@RequestParam String userId,
                                    @RequestParam Long questionId,
                                    @RequestParam String answer) {
        try {
            log.info("用户 {} 回答问题 {}，答案: {}", userId, questionId, answer);
            return blindBoxService.answerQuestion(userId, questionId, answer);
        } catch (Exception e) {
            log.error("用户 {} 回答问题 {} 失败", userId, questionId, e);
            throw e;
        }
    }
    
    /**
     * 获取用户徽章
     * 
     * @param userId 用户ID
     * @return 徽章列表
     */
    @GetMapping("/badges")
    public BlindBoxVO getUserBadges(@RequestParam String userId) {
        try {
            log.info("获取用户 {} 的徽章", userId);
            return blindBoxService.getUserBadges(userId);
        } catch (Exception e) {
            log.error("获取用户 {} 的徽章失败", userId, e);
            throw e;
        }
    }
    
    /**
     * 获取错题本
     * 
     * @param userId 用户ID
     * @return 错题列表
     */
    @GetMapping("/wrong-answers")
    public BlindBoxVO getWrongAnswers(@RequestParam String userId) {
        try {
            log.info("获取用户 {} 的错题本", userId);
            return blindBoxService.getWrongAnswers(userId);
        } catch (Exception e) {
            log.error("获取用户 {} 的错题本失败", userId, e);
            throw e;
        }
    }
    
    /**
     * 为用户增加环保币
     * 
     * @param userId 用户ID
     * @param coins 增加的环保币数量
     * @param session HTTP会话
     * @return 是否成功
     */
    @PostMapping("/add-eco-coins")
    public BlindBoxVO addEcoCoins(@RequestParam String userId,
                                 @RequestParam Integer coins,
                                 HttpSession session) {
        try {
            log.info("为用户 {} 增加 {} 环保币", userId, coins);
            
            // 获取当前登录用户ID
            Long currentUserId = (Long) session.getAttribute("userId");
            if (currentUserId == null) {
                throw new IllegalStateException("用户未登录");
            }
            
            // 增加环保币
            boolean success = virtualWalletService.addBalance(currentUserId, coins);
            
            BlindBoxVO result = new BlindBoxVO();
            result.setSuccess(success);
            if (success) {
                result.setErrorMsg("成功增加 " + coins + " 环保币");
            } else {
                result.setErrorMsg("增加环保币失败");
            }
            
            return result;
        } catch (Exception e) {
            log.error("为用户 {} 增加 {} 环保币失败", userId, coins, e);
            throw e;
        }
    }
}