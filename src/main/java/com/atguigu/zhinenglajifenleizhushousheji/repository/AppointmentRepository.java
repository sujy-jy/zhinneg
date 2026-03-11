package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByUserId(String userId);
    
    List<Appointment> findByUserIdAndStatus(String userId, String status);
    
    List<Appointment> findByStatus(String status);
    
    List<Appointment> findByStatusIn(List<String> statuses);
    
    List<Appointment> findByDisposalPointIdAndAppointmentTimeBetween(
        Long disposalPointId, 
        LocalDateTime startTime, 
        LocalDateTime endTime);
    
    Page<Appointment> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
    
    List<Appointment> findByCommunityIdOrderByAppointmentTimeDesc(Long communityId);
    
    Page<Appointment> findByCommunityIdOrderByAppointmentTimeDesc(Long communityId, Pageable pageable);
    
    List<Appointment> findByCommunityIdAndStatusIn(Long communityId, List<String> statuses);
    
    Page<Appointment> findByCommunityIdAndStatusIn(Long communityId, List<String> statuses, Pageable pageable);
    
    @Query("SELECT a FROM Appointment a WHERE a.communityId = :communityId AND DATE(a.appointmentTime) = :date ORDER BY a.appointmentTime ASC")
    List<Appointment> findByCommunityIdAndDate(@Param("communityId") Long communityId, @Param("date") LocalDate date);
    
    @Query("SELECT a FROM Appointment a JOIN DisposalPoint dp ON a.disposalPointId = dp.id WHERE dp.regionId = :regionId ORDER BY a.appointmentTime DESC")
    List<Appointment> findByRegionId(@Param("regionId") Long regionId);
    
    @Query("SELECT a FROM Appointment a JOIN DisposalPoint dp ON a.disposalPointId = dp.id WHERE dp.regionId = :regionId ORDER BY a.appointmentTime DESC")
    Page<Appointment> findByRegionId(@Param("regionId") Long regionId, Pageable pageable);
    
    @Modifying
    @Query("UPDATE Appointment a SET a.status = :status, a.confirmedBy = :confirmedBy, a.confirmedAt = CURRENT_TIMESTAMP WHERE a.id = :id")
    int updateStatusAndConfirmedBy(@Param("id") Long id, @Param("status") String status, @Param("confirmedBy") Long confirmedBy);
    
    @Modifying
    @Query("UPDATE Appointment a SET a.status = :status, a.completedAt = CURRENT_TIMESTAMP, a.actualWeight = :weight WHERE a.id = :id")
    int completeAppointment(@Param("id") Long id, @Param("status") String status, @Param("weight") Double weight);
    
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.communityId = :communityId AND a.status = :status")
    Long countByCommunityIdAndStatus(@Param("communityId") Long communityId, @Param("status") String status);
    
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.communityId = :communityId AND DATE(a.createdAt) = :date")
    Long countByCommunityIdAndDate(@Param("communityId") Long communityId, @Param("date") LocalDate date);
    
    @Query("SELECT COALESCE(SUM(a.actualWeight), 0) FROM Appointment a WHERE a.communityId = :communityId AND a.status = 'COMPLETED' AND DATE(a.completedAt) = :date")
    Double sumWeightByCommunityIdAndDate(@Param("communityId") Long communityId, @Param("date") LocalDate date);
}
