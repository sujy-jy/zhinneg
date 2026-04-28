package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// 社区仓库接口，处理社区数据的CRUD操作
@Repository
public interface CommunityRepository extends JpaRepository<Community, Long> {
    // 根据社区名称查询社区
    // 注意：可能返回多个结果，因为社区名称可能重复
    List<Community> findByCommunityName(String communityName);
    
    // 根据状态统计社区数量
    // 用于后台管理统计
    long countByStatus(String status);
    
    // 分页模糊查询社区
    // 用于后台管理的社区列表搜索
    Page<Community> findByCommunityNameContaining(String name, Pageable pageable);
}