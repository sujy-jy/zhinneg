package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualTransaction;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.VirtualTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// 记录服务，处理垃圾记录和积分管理
@Service
public class RecordService {

    private static final Logger log = LoggerFactory.getLogger(RecordService.class);

    @Autowired
    private GarbageRecordRepository garbageRecordRepository;

    @Autowired
    private VirtualTransactionRepository virtualTransactionRepository;
    
    // 保存垃圾分类记录
    // 注意：方法和状态为空时设置默认值
    public GarbageRecord saveRecord(GarbageRecord record) {
        if (record.getMethod() == null) {
            record.setMethod("throw"); // 默认丢弃方式
        }
        if (record.getStatus() == null) {
            record.setStatus(0); // 默认待处理状态
        }
        record.setCreateTime(LocalDateTime.now());
        return garbageRecordRepository.save(record);
    }
    
    // 为用户增加积分
    // 通过创建虚拟交易记录来实现积分增加
    public void addPointsToUser(Long userId, Integer points) {
        try {
            // 创建虚拟交易记录来增加积分
            VirtualTransaction transaction = new VirtualTransaction();
            transaction.setUserId(userId);
            transaction.setProductId(0L); // 系统奖励，使用0作为产品ID
            transaction.setProductName("游戏/活动奖励");
            transaction.setAmount(0); // 不消耗环保币
            transaction.setPointsEarned(points);
            transaction.setCarbonReduction(0.0);
            transaction.setTransactionTime(LocalDateTime.now());
            transaction.setStatus("SUCCESS");

            // 保存交易记录
            virtualTransactionRepository.save(transaction);

            log.info("为用户 {} 增加 {} 积分", userId, points);
        } catch (Exception e) {
            log.error("为用户 {} 增加积分失败", userId, e);
        }
    }
    
    // 分页查询用户记录
    // 注意：userId 是字符串类型，与其他地方的 Long 类型不一致，需要统一
    public Page<GarbageRecord> findRecordsByUserId(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return garbageRecordRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable);
    }
    
    // 查询用户所有记录
    public List<GarbageRecord> findAllRecordsByUserId(String userId) {
        return garbageRecordRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
    
    // 根据ID删除记录
    public void deleteRecordById(Long id) {
        garbageRecordRepository.deleteById(id);
    }
    
    // 清空指定时间之前的记录
    // 注意：这个操作会直接删除数据库记录，建议先备份
    public void cleanRecordsBeforeDays(int days) {
        try {
            LocalDateTime threshold = LocalDateTime.now().minusDays(days);
            garbageRecordRepository.deleteByCreateTimeBefore(threshold);
            log.info("已清理 {} 天之前的垃圾记录", days);
        } catch (Exception e) {
            log.error("清理历史记录失败", e);
            throw e;
        }
    }
}