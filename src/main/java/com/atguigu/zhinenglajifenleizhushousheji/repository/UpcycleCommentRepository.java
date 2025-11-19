package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UpcycleCommentRepository extends JpaRepository<UpcycleComment, Long> {
    List<UpcycleComment> findByProjectIdOrderByCreatedAtDesc(Long projectId);
    org.springframework.data.domain.Page<UpcycleComment> findByProjectId(Long projectId, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<UpcycleComment> findByContentContainingIgnoreCase(String q, org.springframework.data.domain.Pageable pageable);
}