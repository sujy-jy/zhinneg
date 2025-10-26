package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface VirtualWalletRepository extends JpaRepository<VirtualWallet, Long> {
    
    /**
     * 根据用户ID查找虚拟钱包
     * @param userId 用户ID
     * @return 虚拟钱包
     */
    Optional<VirtualWallet> findByUserId(Long userId);
    
    /**
     * 扣除用户环保币
     * @param userId 用户ID
     * @param amount 扣除金额
     * @return 更新记录数
     */
    @Modifying
    @Transactional
    @Query("UPDATE VirtualWallet w SET w.balance = w.balance - :amount, w.updatedAt = CURRENT_TIMESTAMP WHERE w.userId = :userId AND w.balance >= :amount")
    int deductBalance(@Param("userId") Long userId, @Param("amount") Integer amount);
    
    /**
     * 增加用户环保币
     * @param userId 用户ID
     * @param amount 增加金额
     * @return 更新记录数
     */
    @Modifying
    @Transactional
    @Query("UPDATE VirtualWallet w SET w.balance = w.balance + :amount, w.updatedAt = CURRENT_TIMESTAMP WHERE w.userId = :userId")
    int addBalance(@Param("userId") Long userId, @Param("amount") Integer amount);
}