package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisposalPointRepository extends JpaRepository<DisposalPoint, Long> {
    List<DisposalPoint> findByRegionId(Long regionId);
    
    List<DisposalPoint> findByCommunityId(Long communityId);
    
    @Query("SELECT dp FROM DisposalPoint dp WHERE dp.latitude BETWEEN :minLat AND :maxLat AND dp.longitude BETWEEN :minLng AND :maxLng")
    List<DisposalPoint> findNearbyDisposalPoints(@Param("minLat") Double minLat, 
                                               @Param("maxLat") Double maxLat,
                                               @Param("minLng") Double minLng,
                                               @Param("maxLng") Double maxLng);
}