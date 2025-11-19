package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UpcycleCollectionRepository extends JpaRepository<UpcycleCollection, Long> {
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
    Optional<UpcycleCollection> findByProjectIdAndUserId(Long projectId, Long userId);
}