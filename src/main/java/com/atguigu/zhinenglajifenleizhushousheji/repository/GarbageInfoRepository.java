package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GarbageInfoRepository extends JpaRepository<GarbageInfo, Long> {
    
    /**
     * 根据垃圾名称精确查询
     *
     * @param name 垃圾名称
     * @return 垃圾信息
     */
    Optional<GarbageInfo> findByName(String name);
    
    /**
     * 根据垃圾名称模糊查询
     *
     * @param name 垃圾名称
     * @return 匹配的垃圾信息列表
     */
    List<GarbageInfo> findByNameContainingIgnoreCase(String name);
    
    /**
     * 根据分类查询垃圾信息
     *
     * @param category 分类
     * @return 垃圾信息列表
     */
    List<GarbageInfo> findByCategory(String category);
    
    /**
     * 根据分类和关键词查询
     *
     * @param category 分类
     * @param keyword  关键词
     * @return 垃圾信息列表
     */
    List<GarbageInfo> findByCategoryAndNameContainingIgnoreCase(String category, String keyword);
    
    /**
     * 查询热门垃圾信息
     *
     * @return 垃圾信息列表
     */
    @Query(value = "SELECT * FROM garbage_info ORDER BY id DESC LIMIT 10", nativeQuery = true)
    List<GarbageInfo> findPopularGarbage();
}