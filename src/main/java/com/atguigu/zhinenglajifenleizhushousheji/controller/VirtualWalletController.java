package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualWallet;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenProduct;
import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualTransaction;
import com.atguigu.zhinenglajifenleizhushousheji.service.VirtualWalletService;
import com.atguigu.zhinenglajifenleizhushousheji.service.GreenProductService;
import com.atguigu.zhinenglajifenleizhushousheji.service.VirtualTransactionService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GreenConsumptionRankingVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/virtual-wallet")
@CrossOrigin
public class VirtualWalletController {
    
    @Autowired
    private VirtualWalletService virtualWalletService;
    
    @Autowired
    private GreenProductService greenProductService;
    
    @Autowired
    private VirtualTransactionService virtualTransactionService;
    
    /**
     * 获取用户虚拟钱包信息
     * @param session HTTP会话
     * @return 虚拟钱包信息
     */
    @GetMapping("/wallet")
    public VirtualWallet getWallet(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }
        
        return virtualWalletService.getOrCreateWallet(userId);
    }
    
    /**
     * 增加用户环保币
     * @param amount 增加的环保币数量
     * @param session HTTP会话
     * @return 更新后的虚拟钱包信息
     */
    @PostMapping("/add-balance")
    public VirtualWallet addBalance(@RequestParam Integer amount, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }
        
        boolean success = virtualWalletService.addBalance(userId, amount);
        if (success) {
            return virtualWalletService.getOrCreateWallet(userId);
        } else {
            throw new RuntimeException("增加环保币失败");
        }
    }
    
    /**
     * 获取所有绿色商品
     * @return 商品列表
     */
    @GetMapping("/products")
    public List<GreenProduct> getAllProducts() {
        return greenProductService.getAllProducts();
    }
    
    /**
     * 虚拟购买商品
     * @param productId 商品ID
     * @param session HTTP会话
     * @return 交易结果
     */
    @PostMapping("/purchase/{productId}")
    public VirtualTransaction purchaseProduct(@PathVariable Long productId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }
        
        return virtualTransactionService.purchaseProduct(userId, productId);
    }
    
    /**
     * 获取用户交易记录
     * @param page 页码
     * @param size 每页大小
     * @param session HTTP会话
     * @return 交易记录列表
     */
    @GetMapping("/transactions")
    public Page<VirtualTransaction> getUserTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }
        
        return virtualTransactionService.getUserTransactions(userId, page, size);
    }
    
    /**
     * 获取绿色消费排行榜
     * @param limit 限制数量
     * @return 排行榜列表
     */
    @GetMapping("/ranking")
    public List<GreenConsumptionRankingVO> getGreenConsumptionRanking(
            @RequestParam(defaultValue = "10") int limit) {
        return virtualTransactionService.getGreenConsumptionRanking(limit);
    }
    
    /**
     * 获取用户总消费积分
     * @param session HTTP会话
     * @return 总积分
     */
    @GetMapping("/total-points")
    public Integer getTotalPoints(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }
        
        return virtualTransactionService.getTotalPointsByUserId(userId);
    }
    
    /**
     * 获取用户总减碳量
     * @param session HTTP会话
     * @return 总减碳量
     */
    @GetMapping("/total-carbon-reduction")
    public Double getTotalCarbonReduction(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }
        
        return virtualTransactionService.getTotalCarbonReductionByUserId(userId);
    }

    /**
     * 积分兑换环保币
     * @param points 消耗的积分
     * @param session HTTP会话
     * @return 交易结果
     */
    @PostMapping("/exchange-points")
    public VirtualTransaction exchangePoints(@RequestParam Integer points, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }
        
        return virtualTransactionService.exchangePointsToCoins(userId, points);
    }
}