package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VirtualTransactionRepository extends JpaRepository<VirtualTransaction, Long> {
    
    /**
     * 根据用户ID查找交易记录
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 交易记录列表
     */
    Page<VirtualTransaction> findByUserIdOrderByTransactionTimeDesc(Long userId, Pageable pageable);
    
    /**
     * 查找所有成功交易记录
     * @param pageable 分页参数
     * @return 交易记录列表
     */
    Page<VirtualTransaction> findByStatusOrderByTransactionTimeDesc(String status, Pageable pageable);
    
    /**
     * 统计用户总消费积分
     * @param userId 用户ID
     * @return 总积分
     */
    @Query("SELECT COALESCE(SUM(t.pointsEarned), 0) FROM VirtualTransaction t WHERE t.userId = :userId AND t.status = 'SUCCESS'")
    Integer sumPointsByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户总减碳量
     * @param userId 用户ID
     * @return 总减碳量
     */
    @Query("SELECT COALESCE(SUM(t.carbonReduction), 0) FROM VirtualTransaction t WHERE t.userId = :userId AND t.status = 'SUCCESS'")
    Double sumCarbonReductionByUserId(@Param("userId") Long userId);
    
    /**
     * 获取绿色消费排行榜
     * @return 用户消费积分统计列表
     */
    @Query("SELECT t.userId, SUM(t.pointsEarned), SUM(t.carbonReduction) FROM VirtualTransaction t " +
           "WHERE t.status = 'SUCCESS' " +
           "GROUP BY t.userId " +
           "ORDER BY SUM(t.pointsEarned) DESC")
    List<Object[]> getGreenConsumptionRanking();
}