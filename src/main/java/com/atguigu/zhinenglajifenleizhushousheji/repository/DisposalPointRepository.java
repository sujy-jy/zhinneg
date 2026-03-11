package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisposalPointRepository extends JpaRepository<DisposalPoint, Long> {
    
    List<DisposalPoint> findByRegionId(Long regionId);
    
    List<DisposalPoint> findByRegionIdAndStatus(Long regionId, Integer status);
    
    List<DisposalPoint> findByCommunityId(Long communityId);
    
    List<DisposalPoint> findByCommunityIdAndStatus(Long communityId, Integer status);
    
    Page<DisposalPoint> findByRegionIdOrderByCreatedAtDesc(Long regionId, Pageable pageable);
    
    Page<DisposalPoint> findByCommunityIdOrderByCreatedAtDesc(Long communityId, Pageable pageable);
    
    @Query("SELECT dp FROM DisposalPoint dp WHERE dp.latitude BETWEEN :minLat AND :maxLat AND dp.longitude BETWEEN :minLng AND :maxLng")
    List<DisposalPoint> findNearbyDisposalPoints(@Param("minLat") Double minLat, 
                                               @Param("maxLat") Double maxLat,
                                               @Param("minLng") Double minLng,
                                               @Param("maxLng") Double maxLng);
    
    @Query("SELECT dp FROM DisposalPoint dp WHERE dp.regionId = :regionId AND dp.status = 1")
    List<DisposalPoint> findActiveByRegionId(@Param("regionId") Long regionId);
    
    @Query("SELECT dp FROM DisposalPoint dp WHERE dp.communityId = :communityId AND dp.status = 1")
    List<DisposalPoint> findActiveByCommunityId(@Param("communityId") Long communityId);
    
    @Modifying
    @Query("UPDATE DisposalPoint dp SET dp.currentLoad = dp.currentLoad + :weight WHERE dp.id = :id")
    int updateCurrentLoad(@Param("id") Long id, @Param("weight") Double weight);
    
    @Query("SELECT COUNT(dp) FROM DisposalPoint dp WHERE dp.regionId = :regionId AND dp.status = 1")
    Long countActiveByRegionId(@Param("regionId") Long regionId);
    
    @Query("SELECT COUNT(dp) FROM DisposalPoint dp WHERE dp.communityId = :communityId AND dp.status = 1")
    Long countActiveByCommunityId(@Param("communityId") Long communityId);
}
