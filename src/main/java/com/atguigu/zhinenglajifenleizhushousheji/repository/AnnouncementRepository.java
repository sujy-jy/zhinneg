package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    
    /**
     * 分页查询社区公告，按置顶和发布时间排序
     */
    Page<Announcement> findByCommunityIdOrderByIsTopDescPublishTimeDesc(Long communityId, Pageable pageable);
    
    /**
     * 查询社区最新公告（用于轮播）
     */
    List<Announcement> findByCommunityIdAndIsTopTrueOrderByPublishTimeDesc(Long communityId);

    /**
     * 查询社区最新一条公告
     */
    Announcement findFirstByCommunityIdOrderByPublishTimeDesc(Long communityId);
}
