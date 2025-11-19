package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UpcycleProject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UpcycleProjectRepository extends JpaRepository<UpcycleProject, Long> {
    Page<UpcycleProject> findByStatus(String status, Pageable pageable);
    Page<UpcycleProject> findByStatusAndCategoryContainingAndTitleContaining(String status, String category, String title, Pageable pageable);
}