package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.ScienceInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScienceInfoRepository extends JpaRepository<ScienceInfo, Long> {
    
    /**
     * 根据分类查询科普信息
     *
     * @param category 分类
     * @return 科普信息列表
     */
    List<ScienceInfo> findByCategory(String category);
    
    /**
     * 根据地区查询科普信息
     *
     * @param region 地区
     * @return 科普信息列表
     */
    List<ScienceInfo> findByRegion(String region);
    
    /**
     * 获取最新的科普信息
     *
     * @return 科普信息列表
     */
    @Query(value = "SELECT * FROM science_info ORDER BY publish_time DESC LIMIT 5", nativeQuery = true)
    List<ScienceInfo> findLatestScienceInfo();
    
    @Query(value = "SELECT * FROM science_info WHERE (title LIKE CONCAT('%', ?1, '%') OR content LIKE CONCAT('%', ?1, '%') OR tags LIKE CONCAT('%', ?1, '%')) ORDER BY publish_time DESC", nativeQuery = true)
    List<ScienceInfo> searchByKeyword(String keyword);
    
    @Query(value = "SELECT * FROM science_info ORDER BY views DESC, likes DESC LIMIT 10", nativeQuery = true)
    List<ScienceInfo> findTrending();
}