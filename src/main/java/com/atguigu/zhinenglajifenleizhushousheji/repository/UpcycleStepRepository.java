package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UpcycleStepRepository extends JpaRepository<UpcycleStep, Long> {
    List<UpcycleStep> findByProjectIdOrderByStepOrderAsc(Long projectId);
    void deleteByProjectId(Long projectId);
}
