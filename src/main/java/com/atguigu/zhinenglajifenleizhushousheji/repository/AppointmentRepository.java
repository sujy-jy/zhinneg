package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}
