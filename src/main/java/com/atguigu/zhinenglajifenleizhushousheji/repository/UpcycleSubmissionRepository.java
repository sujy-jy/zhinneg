package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UpcycleSubmissionRepository extends JpaRepository<UpcycleSubmission, Long> {
    org.springframework.data.domain.Page<UpcycleSubmission> findByProjectId(Long projectId, org.springframework.data.domain.Pageable pageable);
}