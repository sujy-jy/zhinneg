package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Appointment;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Region;
import com.atguigu.zhinenglajifenleizhushousheji.repository.AppointmentRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.DisposalPointRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RegionRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.AppointmentVO;
import com.atguigu.zhinenglajifenleizhushousheji.vo.RegionalVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RegionalService {
    
    private static final Logger log = LoggerFactory.getLogger(RegionalService.class);
    
    @Autowired
    private RegionRepository regionRepository;
    
    @Autowired
    private DisposalPointRepository disposalPointRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    /**
     * 根据区域名称获取区域化垃圾分类信息
     * 
     * @param regionName 区域名称
     * @param userId 用户ID
     * @return 区域化信息
     */
    public RegionalVO getRegionalInfo(String regionName, String userId) {
        RegionalVO regionalVO = new RegionalVO();
        
        try {
            // 获取区域信息
            Optional<Region> regionOptional = regionRepository.findByRegionName(regionName);
            if (!regionOptional.isPresent()) {
                regionalVO.setSuccess(false);
                regionalVO.setErrorMsg("未找到指定区域信息");
                return regionalVO;
            }
            
            Region region = regionOptional.get();
            regionalVO.setSuccess(true);
            regionalVO.setRegionName(region.getRegionName());
            regionalVO.setClassificationRule(region.getClassificationRule());
            
            // 获取该区域的投放点信息
            List<DisposalPoint> disposalPoints = disposalPointRepository.findByRegionId(region.getId());
            regionalVO.setDisposalPoints(disposalPoints);
            
            // 获取用户的预约信息
            List<Appointment> appointments = appointmentRepository.findByUserIdAndStatus(userId, "PENDING");
            List<AppointmentVO> appointmentVOs = appointments.stream().map(appointment -> {
                AppointmentVO vo = new AppointmentVO();
                vo.setId(appointment.getId());
                vo.setDisposalPointId(appointment.getDisposalPointId());
                // 这里可以进一步查询投放点名称
                vo.setAppointmentTime(appointment.getAppointmentTime());
                vo.setGarbageType(appointment.getGarbageType());
                vo.setStatus(appointment.getStatus());
                vo.setCreatedAt(appointment.getCreatedAt());
                return vo;
            }).collect(Collectors.toList());
            regionalVO.setAppointments(appointmentVOs);
            
        } catch (Exception e) {
            log.error("获取区域化信息失败", e);
            regionalVO.setSuccess(false);
            regionalVO.setErrorMsg("获取区域化信息失败: " + e.getMessage());
        }
        
        return regionalVO;
    }
    
    /**
     * 创建预约
     * 
     * @param userId 用户ID
     * @param disposalPointId 投放点ID
     * @param appointmentTime 预约时间
     * @param garbageType 垃圾类型
     * @return 预约结果
     */
    public boolean createAppointment(String userId, Long disposalPointId, LocalDateTime appointmentTime, String garbageType) {
        try {
            Appointment appointment = new Appointment();
            appointment.setUserId(userId);
            appointment.setDisposalPointId(disposalPointId);
            appointment.setAppointmentTime(appointmentTime);
            appointment.setGarbageType(garbageType);
            appointment.setStatus("PENDING");
            appointment.setCreatedAt(LocalDateTime.now());
            
            appointmentRepository.save(appointment);
            return true;
        } catch (Exception e) {
            log.error("创建预约失败", e);
            return false;
        }
    }
    
    /**
     * 取消预约
     * 
     * @param appointmentId 预约ID
     * @return 是否成功
     */
    public boolean cancelAppointment(Long appointmentId) {
        try {
            Optional<Appointment> appointmentOptional = appointmentRepository.findById(appointmentId);
            if (appointmentOptional.isPresent()) {
                Appointment appointment = appointmentOptional.get();
                appointment.setStatus("CANCELLED");
                appointmentRepository.save(appointment);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("取消预约失败", e);
            return false;
        }
    }
}