package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RecyclingReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecyclingReceiptRepository extends JpaRepository<RecyclingReceipt, Long> {
    List<RecyclingReceipt> findByUserIdOrderByCreateTimeDesc(Long userId);
    List<RecyclingReceipt> findByUserIdAndStatusOrderByCreateTimeDesc(Long userId, String status);
}