package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Appointment;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.repository.AppointmentRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.DisposalPointRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private DisposalPointRepository disposalPointRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DisposalPointService disposalPointService;
    
    public List<Appointment> getAppointmentsByUserId(String userId) {
        List<Appointment> appointments = appointmentRepository.findByUserIdOrderByCreatedAtDesc(userId, Pageable.unpaged()).getContent();
        enrichAppointments(appointments);
        return appointments;
    }
    
    public Page<Appointment> getAppointmentsByUserId(String userId, Pageable pageable) {
        Page<Appointment> appointments = appointmentRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        enrichAppointments(appointments.getContent());
        return appointments;
    }
    
    public List<Appointment> getAppointmentsByCommunityId(Long communityId) {
        List<Appointment> appointments = appointmentRepository.findByCommunityIdOrderByAppointmentTimeDesc(communityId);
        enrichAppointments(appointments);
        return appointments;
    }
    
    public Page<Appointment> getAppointmentsByCommunityId(Long communityId, Pageable pageable) {
        Page<Appointment> appointments = appointmentRepository.findByCommunityIdOrderByAppointmentTimeDesc(communityId, pageable);
        enrichAppointments(appointments.getContent());
        return appointments;
    }
    
    public List<Appointment> getPendingAppointmentsByCommunityId(Long communityId) {
        List<Appointment> appointments = appointmentRepository.findByCommunityIdAndStatusIn(
            communityId, Arrays.asList("PENDING", "CONFIRMED"));
        enrichAppointments(appointments);
        return appointments;
    }
    
    public Page<Appointment> getPendingAppointmentsByCommunityId(Long communityId, Pageable pageable) {
        Page<Appointment> appointments = appointmentRepository.findByCommunityIdAndStatusIn(
            communityId, Arrays.asList("PENDING", "CONFIRMED"), pageable);
        enrichAppointments(appointments.getContent());
        return appointments;
    }
    
    public List<Appointment> getAppointmentsByRegionId(Long regionId) {
        List<Appointment> appointments = appointmentRepository.findByRegionId(regionId);
        enrichAppointments(appointments);
        return appointments;
    }
    
    public Page<Appointment> getAppointmentsByRegionId(Long regionId, Pageable pageable) {
        Page<Appointment> appointments = appointmentRepository.findByRegionId(regionId, pageable);
        enrichAppointments(appointments.getContent());
        return appointments;
    }
    
    public Optional<Appointment> getAppointmentById(Long id) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        appointmentOpt.ifPresent(this::enrichAppointment);
        return appointmentOpt;
    }
    
    @Transactional
    public Appointment createAppointment(Appointment appointment) {
        DisposalPoint point = disposalPointRepository.findById(appointment.getDisposalPointId())
            .orElseThrow(() -> new RuntimeException("投放点不存在"));
        
        appointment.setCommunityId(point.getCommunityId());
        appointment.setStatus("PENDING");
        appointment.setCreatedAt(LocalDateTime.now());
        
        Appointment saved = appointmentRepository.save(appointment);
        enrichAppointment(saved);
        return saved;
    }
    
    @Transactional
    public Appointment confirmAppointment(Long id, Long confirmedBy) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("预约不存在"));
        
        if (!"PENDING".equals(appointment.getStatus())) {
            throw new RuntimeException("只能确认待处理的预约");
        }
        
        appointmentRepository.updateStatusAndConfirmedBy(id, "CONFIRMED", confirmedBy);
        
        Appointment saved = appointmentRepository.findById(id).orElseThrow();
        enrichAppointment(saved);
        return saved;
    }
    
    @Transactional
    public Appointment completeAppointment(Long id, Double actualWeight) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("预约不存在"));
        
        if (!"CONFIRMED".equals(appointment.getStatus())) {
            throw new RuntimeException("只能完成已确认的预约");
        }
        
        appointmentRepository.completeAppointment(id, "COMPLETED", actualWeight);
        
        if (actualWeight != null && actualWeight > 0) {
            disposalPointService.updateCurrentLoad(
                appointment.getDisposalPointId(), 
                appointment.getGarbageType(), 
                actualWeight
            );
        }
        
        Appointment saved = appointmentRepository.findById(id).orElseThrow();
        enrichAppointment(saved);
        return saved;
    }
    
    @Transactional
    public Appointment cancelAppointment(Long id, String userId) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("预约不存在"));
        
        if (!appointment.getUserId().equals(userId)) {
            throw new RuntimeException("无权取消此预约");
        }
        
        if ("COMPLETED".equals(appointment.getStatus()) || "CANCELLED".equals(appointment.getStatus())) {
            throw new RuntimeException("该预约已完成或已取消");
        }
        
        appointment.setStatus("CANCELLED");
        Appointment saved = appointmentRepository.save(appointment);
        enrichAppointment(saved);
        return saved;
    }
    
    @Transactional
    public Appointment adminCancelAppointment(Long id, Long operatorId) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("预约不存在"));
        
        if ("COMPLETED".equals(appointment.getStatus())) {
            throw new RuntimeException("已完成的预约不能取消");
        }
        
        appointment.setStatus("CANCELLED");
        Appointment saved = appointmentRepository.save(appointment);
        enrichAppointment(saved);
        return saved;
    }
    
    public Long countByCommunityIdAndStatus(Long communityId, String status) {
        return appointmentRepository.countByCommunityIdAndStatus(communityId, status);
    }
    
    public Long countTodayByCommunityId(Long communityId) {
        return appointmentRepository.countByCommunityIdAndDate(communityId, LocalDate.now());
    }
    
    public Double sumTodayWeightByCommunityId(Long communityId) {
        Double weight = appointmentRepository.sumWeightByCommunityIdAndDate(communityId, LocalDate.now());
        return weight != null ? weight : 0.0;
    }
    
    private void enrichAppointments(List<Appointment> appointments) {
        for (Appointment appointment : appointments) {
            enrichAppointment(appointment);
        }
    }
    
    private void enrichAppointment(Appointment appointment) {
        if (appointment.getDisposalPointId() != null) {
            disposalPointRepository.findById(appointment.getDisposalPointId())
                .ifPresent(point -> appointment.setDisposalPointName(point.getPointName()));
        }
        
        if (appointment.getUserId() != null) {
            try {
                Long userId = Long.parseLong(appointment.getUserId());
                userRepository.findById(userId)
                    .ifPresent(user -> appointment.setUserName(user.getUsername()));
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
