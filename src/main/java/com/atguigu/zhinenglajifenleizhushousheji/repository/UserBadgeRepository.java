package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {
    
    /**
     * 根据用户ID获取徽章列表
     * 
     * @param userId 用户ID
     * @return 徽章列表
     */
    List<UserBadge> findByUserId(String userId);
}