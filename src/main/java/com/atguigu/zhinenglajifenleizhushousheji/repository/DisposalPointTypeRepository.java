package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPointType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisposalPointTypeRepository extends JpaRepository<DisposalPointType, Long> {
    
    List<DisposalPointType> findByPointId(Long pointId);
    
    List<DisposalPointType> findByPointIdAndIsActive(Long pointId, Integer isActive);
    
    void deleteByPointId(Long pointId);
    
    @Modifying
    @Query("UPDATE DisposalPointType dpt SET dpt.currentLoad = dpt.currentLoad + :weight WHERE dpt.pointId = :pointId AND dpt.garbageType = :garbageType")
    int updateCurrentLoad(@Param("pointId") Long pointId, @Param("garbageType") String garbageType, @Param("weight") Double weight);
}
