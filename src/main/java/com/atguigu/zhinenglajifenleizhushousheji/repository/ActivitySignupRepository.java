package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.ActivitySignup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActivitySignupRepository extends JpaRepository<ActivitySignup, Long> {
    
    /**
     * 查询用户是否已报名某活动
     */
    Optional<ActivitySignup> findByActivityIdAndUserId(Long activityId, Long userId);
    
    /**
     * 查询活动的所有报名记录
     */
    List<ActivitySignup> findByActivityId(Long activityId);
    
    /**
     * 统计活动报名人数
     */
    long countByActivityId(Long activityId);
}
