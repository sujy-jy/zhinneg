package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RegionPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegionPolicyRepository extends JpaRepository<RegionPolicy, Long> {
    
    List<RegionPolicy> findByRegionIdOrderBySortOrderAsc(Long regionId);
    
    List<RegionPolicy> findByRegionIdAndIsActiveOrderBySortOrderAsc(Long regionId, Integer isActive);
    
    void deleteByRegionId(Long regionId);
    
    @Query("SELECT rp FROM RegionPolicy rp WHERE rp.regionId = :regionId AND rp.categoryName = :categoryName")
    RegionPolicy findByRegionIdAndCategoryName(@Param("regionId") Long regionId, @Param("categoryName") String categoryName);
}
