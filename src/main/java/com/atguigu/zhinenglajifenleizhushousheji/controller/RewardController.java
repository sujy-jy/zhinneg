package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RewardExchange;
import com.atguigu.zhinenglajifenleizhushousheji.service.RewardService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.RewardExchangeResultVO;
import com.atguigu.zhinenglajifenleizhushousheji.vo.RewardVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * 权益商品控制器
 * 处理商品兑换相关的API请求
 */
@RestController
@RequestMapping("/api/rewards")
@CrossOrigin
public class RewardController {

    private static final Logger log = LoggerFactory.getLogger(RewardController.class);

    @Autowired
    private RewardService rewardService;

    /**
     * 获取所有可用商品
     * @return 商品列表
     */
    @GetMapping("/list")
    public List<RewardVO> getAllRewards() {
        return rewardService.getAllAvailableRewards();
    }

    /**
     * 分页获取所有可用商品
     * @param page 页码
     * @param size 每页大小
     * @return 分页商品
     */
    @GetMapping("/list/page")
    public Page<RewardVO> getAllRewardsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return rewardService.getAllAvailableRewards(pageable);
    }

    /**
     * 获取用户可兑换的商品列表
     * @param session HTTP会话
     * @return 商品列表
     */
    @GetMapping("/available")
    public List<RewardVO> getAvailableRewards(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return rewardService.getAvailableRewardsForUser(userId);
    }

    /**
     * 分页获取用户可兑换的商品
     * @param page 页码
     * @param size 每页大小
     * @param session HTTP会话
     * @return 分页商品
     */
    @GetMapping("/available/page")
    public Page<RewardVO> getAvailableRewardsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        Pageable pageable = PageRequest.of(page, size);
        return rewardService.getAvailableRewardsForUser(userId, pageable);
    }

    /**
     * 根据类型获取商品
     * @param type 商品类型
     * @return 商品列表
     */
    @GetMapping("/type/{type}")
    public List<RewardVO> getRewardsByType(@PathVariable String type) {
        return rewardService.getRewardsByType(type.toUpperCase());
    }

    /**
     * 根据类型获取用户可兑换的商品
     * @param type 商品类型
     * @param session HTTP会话
     * @return 商品列表
     */
    @GetMapping("/type/{type}/available")
    public List<RewardVO> getRewardsByTypeForUser(@PathVariable String type, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return rewardService.getAvailableRewardsForUserByType(userId, type.toUpperCase());
    }

    /**
     * 获取商品详情
     * @param rewardId 商品ID
     * @return 商品详情
     */
    @GetMapping("/{rewardId}")
    public RewardVO getRewardDetail(@PathVariable Long rewardId) {
        return rewardService.getRewardDetail(rewardId);
    }

    /**
     * 获取商品详情（带用户状态）
     * @param rewardId 商品ID
     * @param session HTTP会话
     * @return 商品详情
     */
    @GetMapping("/{rewardId}/detail")
    public RewardVO getRewardDetailForUser(@PathVariable Long rewardId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return rewardService.getRewardDetailForUser(rewardId, userId);
    }

    /**
     * 兑换商品
     * @param rewardId 商品ID
     * @param session HTTP会话
     * @return 兑换结果
     */
    @PostMapping("/{rewardId}/exchange")
    public RewardExchangeResultVO exchangeReward(@PathVariable Long rewardId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return rewardService.exchangeReward(userId, rewardId);
    }

    /**
     * 检查是否可以兑换商品
     * @param rewardId 商品ID
     * @param session HTTP会话
     * @return 检查结果
     */
    @GetMapping("/{rewardId}/check")
    public RewardExchangeResultVO checkCanExchange(@PathVariable Long rewardId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return rewardService.checkCanExchange(userId, rewardId);
    }

    /**
     * 获取用户的兑换记录
     * @param session HTTP会话
     * @return 兑换记录列表
     */
    @GetMapping("/exchanges")
    public List<RewardExchange> getUserExchangeRecords(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return rewardService.getUserExchangeRecords(userId);
    }

    /**
     * 分页获取用户的兑换记录
     * @param page 页码
     * @param size 每页大小
     * @param session HTTP会话
     * @return 分页兑换记录
     */
    @GetMapping("/exchanges/page")
    public Page<RewardExchange> getUserExchangeRecordsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        Pageable pageable = PageRequest.of(page, size);
        return rewardService.getUserExchangeRecords(userId, pageable);
    }

    /**
     * 初始化默认商品（管理员接口）
     * @return 初始化结果
     */
    @PostMapping("/init-defaults")
    public String initDefaultRewards() {
        rewardService.initDefaultRewards();
        return "默认商品初始化完成";
    }
}
