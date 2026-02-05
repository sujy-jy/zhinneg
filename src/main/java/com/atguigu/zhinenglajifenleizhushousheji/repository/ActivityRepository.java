package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    
    /**
     * 分页查询社区活动
     */
    Page<Activity> findByCommunityIdOrderByStartTimeDesc(Long communityId, Pageable pageable);
    
    /**
     * 查询状态为“报名中”或“进行中”的活动
     */
    List<Activity> findByCommunityIdAndStatusInOrderByStartTimeAsc(Long communityId, List<Integer> statuses);
}
