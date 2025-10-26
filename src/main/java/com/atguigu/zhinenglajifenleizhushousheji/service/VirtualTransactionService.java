package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenProduct;
import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualTransaction;
import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualWallet;
import com.atguigu.zhinenglajifenleizhushousheji.repository.VirtualTransactionRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.GreenConsumptionRankingVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VirtualTransactionService {
    
    private static final Logger log = LoggerFactory.getLogger(VirtualTransactionService.class);
    
    @Autowired
    private VirtualTransactionRepository virtualTransactionRepository;
    
    @Autowired
    private VirtualWalletService virtualWalletService;
    
    @Autowired
    private GreenProductService greenProductService;
    
    @Autowired
    private RecordService recordService;
    
    /**
     * 获取用户交易记录
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 交易记录列表
     */
    public Page<VirtualTransaction> getUserTransactions(Long userId, int page, int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            return virtualTransactionRepository.findByUserIdOrderByTransactionTimeDesc(userId, pageable);
        } catch (Exception e) {
            log.error("获取用户 {} 的交易记录失败", userId, e);
            return Page.empty();
        }
    }
    
    /**
     * 虚拟购买商品
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 交易结果
     */
    @Transactional
    public VirtualTransaction purchaseProduct(Long userId, Long productId) {
        try {
            // 获取商品信息
            GreenProduct product = greenProductService.getProductById(productId);
            if (product == null) {
                log.warn("商品 {} 不存在", productId);
                return null;
            }
            
            // 检查用户余额
            Integer balance = virtualWalletService.getBalance(userId);
            if (balance < product.getPrice()) {
                log.warn("用户 {} 余额不足，当前余额: {}，商品价格: {}", userId, balance, product.getPrice());
                return null;
            }
            
            // 扣除环保币
            boolean deductionSuccess = virtualWalletService.deductBalance(userId, product.getPrice());
            if (!deductionSuccess) {
                log.warn("扣除用户 {} 环保币失败", userId);
                return null;
            }
            
            // 计算获得积分
            Integer pointsEarned = product.calculatePoints();
            
            // 增加用户积分
            recordService.addPointsToUser(userId, pointsEarned);
            
            // 创建交易记录
            VirtualTransaction transaction = new VirtualTransaction(
                userId, 
                productId, 
                product.getName(), 
                product.getPrice(), 
                pointsEarned, 
                product.getCarbonReduction()
            );
            
            // 保存交易记录
            VirtualTransaction savedTransaction = virtualTransactionRepository.save(transaction);
            
            log.info("用户 {} 购买商品 {} 成功，消费 {} 环保币，获得 {} 积分", 
                    userId, productId, product.getPrice(), pointsEarned);
            
            return savedTransaction;
        } catch (Exception e) {
            log.error("用户 {} 购买商品 {} 失败", userId, productId, e);
            // 回滚操作（如果需要的话）
            return null;
        }
    }
    
    /**
     * 获取绿色消费排行榜
     * @param limit 限制数量
     * @return 排行榜列表
     */
    public List<GreenConsumptionRankingVO> getGreenConsumptionRanking(int limit) {
        try {
            List<Object[]> rankingData = virtualTransactionRepository.getGreenConsumptionRanking();
            
            return rankingData.stream()
                    .limit(limit)
                    .map(data -> {
                        GreenConsumptionRankingVO vo = new GreenConsumptionRankingVO();
                        vo.setUserId((Long) data[0]);
                        vo.setTotalPoints(((Number) data[1]).intValue());
                        vo.setTotalCarbonReduction(((Number) data[2]).doubleValue());
                        return vo;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取绿色消费排行榜失败", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 统计用户总消费积分
     * @param userId 用户ID
     * @return 总积分
     */
    public Integer getTotalPointsByUserId(Long userId) {
        try {
            return virtualTransactionRepository.sumPointsByUserId(userId);
        } catch (Exception e) {
            log.error("统计用户 {} 总消费积分失败", userId, e);
            return 0;
        }
    }
    
    /**
     * 统计用户总减碳量
     * @param userId 用户ID
     * @return 总减碳量
     */
    public Double getTotalCarbonReductionByUserId(Long userId) {
        try {
            return virtualTransactionRepository.sumCarbonReductionByUserId(userId);
        } catch (Exception e) {
            log.error("统计用户 {} 总减碳量失败", userId, e);
            return 0.0;
        }
    }
}