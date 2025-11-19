package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UpcycleLikeRepository extends JpaRepository<UpcycleLike, Long> {
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
    Optional<UpcycleLike> findByProjectIdAndUserId(Long projectId, Long userId);
    int countByProjectId(Long projectId);
}