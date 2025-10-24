package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GarbageRecordRepository extends JpaRepository<GarbageRecord, Long> {
    
    /**
     * 根据用户ID查询垃圾分类记录
     *
     * @param userId 用户ID
     * @return 记录列表
     */
    List<GarbageRecord> findByUserIdOrderByCreateTimeDesc(String userId);
    
    /**
     * 根据用户ID查询垃圾分类记录（分页）
     *
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 记录分页数据
     */
    Page<GarbageRecord> findByUserIdOrderByCreateTimeDesc(String userId, Pageable pageable);
    
    /**
     * 根据分类查询记录
     *
     * @param category 分类
     * @return 记录列表
     */
    List<GarbageRecord> findByCategory(String category);
    
    /**
     * 根据用户ID和垃圾名称查询记录
     *
     * @param userId 用户ID
     * @param name   垃圾名称
     * @return 记录列表
     */
    List<GarbageRecord> findByUserIdAndGarbageNameContainingIgnoreCase(String userId, String name);
    
    /**
     * 根据分类查询记录
     *
     * @param category 分类
     * @return 记录列表
     */
    List<GarbageRecord> findByCategoryOrderByCreateTimeDesc(String category);
}