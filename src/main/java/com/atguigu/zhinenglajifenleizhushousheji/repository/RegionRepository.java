package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {
    
    Optional<Region> findByRegionName(String regionName);
    
    List<Region> findByStatusOrderByCreatedAtDesc(Integer status);
    
    @Query("SELECT r FROM Region r WHERE r.status = 1 ORDER BY r.createdAt DESC")
    List<Region> findAllActive();
    
    boolean existsByRegionName(String regionName);
}
