package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.RecyclingReceipt;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RecyclingReceiptRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.VirtualTransactionRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.VirtualWalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RecyclingService {
    
    private static final Logger log = LoggerFactory.getLogger(RecyclingService.class);
    
    @Autowired
    private GarbageInfoRepository garbageInfoRepository;
    
    @Autowired
    private RecyclingReceiptRepository recyclingReceiptRepository;
    
    @Autowired
    private VirtualWalletRepository virtualWalletRepository;
    
    @Autowired
    private VirtualTransactionRepository virtualTransactionRepository;
    
    /**
     * 根据垃圾名称获取回收信息
     * @param garbageName 垃圾名称
     * @return 垃圾信息
     */
    public GarbageInfo getGarbageInfoByName(String garbageName) {
        try {
            Optional<GarbageInfo> garbageInfoOptional = garbageInfoRepository.findByName(garbageName);
            return garbageInfoOptional.orElse(null);
        } catch (Exception e) {
            log.error("获取垃圾 {} 信息失败", garbageName, e);
            return null;
        }
    }
    
    /**
     * 提交回收凭证
     * @param receipt 回收凭证
     * @return 提交后的凭证
     */
    @Transactional
    public RecyclingReceipt submitRecyclingReceipt(RecyclingReceipt receipt) {
        try {
            log.info("开始处理回收凭证提交: {}", receipt);
            
            // 设置创建时间
            if (receipt.getCreateTime() == null) {
                receipt.setCreateTime(java.time.LocalDateTime.now());
                log.info("设置创建时间: {}", receipt.getCreateTime());
            }
            
            // 设置默认状态
            if (receipt.getStatus() == null || receipt.getStatus().isEmpty()) {
                receipt.setStatus("待审核");
                log.info("设置默认状态为: {}", receipt.getStatus());
            }
            
            // 计算积分和碳减排量
            GarbageInfo garbageInfo = getGarbageInfoByName(receipt.getGarbageName());
            log.info("获取垃圾信息: {}", garbageInfo);
            if (garbageInfo != null && receipt.getWeight() != null) {
                // 积分规则：1kg 可回收物 = 5 积分 + 碳排减免 0.2kg
                int points = (int) Math.round(receipt.getWeight() * 5);
                double carbonReduction = receipt.getWeight() * 0.2;
                
                receipt.setPointsEarned(points);
                receipt.setCarbonReduction(carbonReduction);
                log.info("计算积分: {}, 碳减排量: {}", points, carbonReduction);
            }
            
            // 保存凭证
            log.info("准备保存凭证");
            RecyclingReceipt savedReceipt = recyclingReceiptRepository.save(receipt);
            log.info("保存后的凭证: {}", savedReceipt);
            
            return savedReceipt;
        } catch (Exception e) {
            log.error("提交回收凭证失败: {}", receipt, e);
            return null;
        }
    }
    
    /**
     * 获取用户回收凭证列表
     * @param userId 用户ID
     * @return 回收凭证列表
     */
    public List<RecyclingReceipt> getUserRecyclingReceipts(Long userId) {
        try {
            return recyclingReceiptRepository.findByUserIdOrderByCreateTimeDesc(userId);
        } catch (Exception e) {
            log.error("获取用户 {} 回收凭证列表失败", userId, e);
            return List.of();
        }
    }
    
    /**
     * 获取用户待审核的回收凭证列表
     * @param userId 用户ID
     * @return 待审核的回收凭证列表
     */
    public List<RecyclingReceipt> getPendingRecyclingReceipts(Long userId) {
        try {
            return recyclingReceiptRepository.findByUserIdAndStatusOrderByCreateTimeDesc(userId, "待审核");
        } catch (Exception e) {
            log.error("获取用户 {} 待审核回收凭证列表失败", userId, e);
            return List.of();
        }
    }
    
    /**
     * 审核回收凭证
     * @param receiptId 凭证ID
     * @param approved 是否通过
     * @return 审核后的凭证
     */
    @Transactional
    public RecyclingReceipt auditRecyclingReceipt(Long receiptId, boolean approved) {
        try {
            Optional<RecyclingReceipt> receiptOptional = recyclingReceiptRepository.findById(receiptId);
            if (receiptOptional.isPresent()) {
                RecyclingReceipt receipt = receiptOptional.get();
                receipt.setStatus(approved ? "已通过" : "已拒绝");
                receipt.setAuditTime(java.time.LocalDateTime.now());
                
                // 如果审核通过，增加用户积分
                if (approved && receipt.getUserId() != null && receipt.getPointsEarned() != null) {
                    // 这里可以调用虚拟钱包服务增加积分
                }
                
                return recyclingReceiptRepository.save(receipt);
            }
            return null;
        } catch (Exception e) {
            log.error("审核回收凭证 {} 失败", receiptId, e);
            return null;
        }
    }
}