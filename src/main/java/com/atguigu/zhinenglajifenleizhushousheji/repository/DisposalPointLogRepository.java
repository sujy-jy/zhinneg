package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPointLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisposalPointLogRepository extends JpaRepository<DisposalPointLog, Long> {
    
    List<DisposalPointLog> findByPointIdOrderByCreatedAtDesc(Long pointId);
    
    List<DisposalPointLog> findByOperatorIdOrderByCreatedAtDesc(Long operatorId);
}
