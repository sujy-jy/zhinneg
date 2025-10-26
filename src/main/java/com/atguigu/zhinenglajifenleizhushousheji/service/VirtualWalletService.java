package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualWallet;
import com.atguigu.zhinenglajifenleizhushousheji.repository.VirtualWalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class VirtualWalletService {
    
    private static final Logger log = LoggerFactory.getLogger(VirtualWalletService.class);
    
    @Autowired
    private VirtualWalletRepository virtualWalletRepository;
    
    /**
     * 获取用户虚拟钱包，如果不存在则创建
     * @param userId 用户ID
     * @return 虚拟钱包
     */
    public VirtualWallet getOrCreateWallet(Long userId) {
        try {
            Optional<VirtualWallet> walletOptional = virtualWalletRepository.findByUserId(userId);
            if (walletOptional.isPresent()) {
                return walletOptional.get();
            } else {
                // 创建新钱包，默认1000环保币
                VirtualWallet wallet = new VirtualWallet(userId);
                return virtualWalletRepository.save(wallet);
            }
        } catch (Exception e) {
            log.error("获取或创建用户 {} 的虚拟钱包失败", userId, e);
            return null;
        }
    }
    
    /**
     * 扣除用户环保币
     * @param userId 用户ID
     * @param amount 扣除金额
     * @return 是否成功
     */
    public boolean deductBalance(Long userId, Integer amount) {
        try {
            int updated = virtualWalletRepository.deductBalance(userId, amount);
            return updated > 0;
        } catch (Exception e) {
            log.error("扣除用户 {} 的环保币失败，金额: {}", userId, amount, e);
            return false;
        }
    }
    
    /**
     * 增加用户环保币
     * @param userId 用户ID
     * @param amount 增加金额
     * @return 是否成功
     */
    public boolean addBalance(Long userId, Integer amount) {
        try {
            int updated = virtualWalletRepository.addBalance(userId, amount);
            return updated > 0;
        } catch (Exception e) {
            log.error("增加用户 {} 的环保币失败，金额: {}", userId, amount, e);
            return false;
        }
    }
    
    /**
     * 获取用户余额
     * @param userId 用户ID
     * @return 余额
     */
    public Integer getBalance(Long userId) {
        VirtualWallet wallet = getOrCreateWallet(userId);
        return wallet != null ? wallet.getBalance() : 0;
    }
}