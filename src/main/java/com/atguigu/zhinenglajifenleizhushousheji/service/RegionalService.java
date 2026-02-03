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
    
    @Autowired
    private com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository userRepository;
    
    @Autowired
    private com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityRepository communityRepository;
    
    @Autowired
    private com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository garbageRecordRepository;
    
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
                try {
                    disposalPointRepository.findById(appointment.getDisposalPointId())
                        .ifPresent(point -> vo.setDisposalPointName(point.getPointName()));
                } catch (Exception ignore) {}
                vo.setAppointmentTime(appointment.getAppointmentTime());
                vo.setGarbageType(appointment.getGarbageType());
                vo.setStatus(appointment.getStatus());
                vo.setCreatedAt(appointment.getCreatedAt());
                vo.setUserId(appointment.getUserId());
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
    
    /**
     * 管理员获取本社区待处理预约
     */
    public java.util.List<com.atguigu.zhinenglajifenleizhushousheji.vo.AppointmentVO> getPendingAppointmentsForCommunityAdmin(Long adminUserId) {
        try {
            if (adminUserId == null) return java.util.Collections.emptyList();
            com.atguigu.zhinenglajifenleizhushousheji.entity.User admin = userRepository.findById(adminUserId).orElse(null);
            if (admin == null) return java.util.Collections.emptyList();
            Long communityId = admin.getCommunityId();
            java.util.List<Appointment> pending = appointmentRepository.findByStatusIn(java.util.List.of("PENDING", "CONFIRMED"));
            java.util.List<com.atguigu.zhinenglajifenleizhushousheji.vo.AppointmentVO> list = new java.util.ArrayList<>();
            for (Appointment ap : pending) {
                // 通过用户社区过滤
                try {
                    if (!"anonymous".equals(ap.getUserId())) {
                        Long uid = Long.valueOf(ap.getUserId());
                        com.atguigu.zhinenglajifenleizhushousheji.entity.User u = userRepository.findById(uid).orElse(null);
                        if (u != null && communityId != null && communityId.equals(u.getCommunityId())) {
                            com.atguigu.zhinenglajifenleizhushousheji.vo.AppointmentVO vo = new com.atguigu.zhinenglajifenleizhushousheji.vo.AppointmentVO();
                            vo.setId(ap.getId());
                            vo.setDisposalPointId(ap.getDisposalPointId());
                            vo.setUserId(ap.getUserId());
                            vo.setUsername(u.getUsername());
                            vo.setCommunityId(u.getCommunityId());
                            try {
                                if (u.getCommunityId() != null) {
                                    com.atguigu.zhinenglajifenleizhushousheji.entity.Community community = communityRepository.findById(u.getCommunityId()).orElse(null);
                                    if (community != null) {
                                        vo.setCommunityName(community.getCommunityName());
                                    }
                                }
                            } catch (Exception ignore) {}
                            try {
                                disposalPointRepository.findById(ap.getDisposalPointId())
                                    .ifPresent(point -> vo.setDisposalPointName(point.getPointName()));
                            } catch (Exception ignore) {}
                            vo.setAppointmentTime(ap.getAppointmentTime());
                            vo.setGarbageType(ap.getGarbageType());
                            vo.setStatus(ap.getStatus());
                            vo.setCreatedAt(ap.getCreatedAt());
                            list.add(vo);
                        }
                    }
                } catch (Exception ignore) {}
            }
            return list;
        } catch (Exception e) {
            log.error("获取管理员待处理预约失败", e);
            return java.util.Collections.emptyList();
        }
    }
    
    /** 审批通过 */
    public boolean approveAppointment(Long adminUserId, Long appointmentId) {
        try {
            java.util.Optional<Appointment> opt = appointmentRepository.findById(appointmentId);
            if (!opt.isPresent()) return false;
            Appointment ap = opt.get();
            ap.setStatus("CONFIRMED");
            appointmentRepository.save(ap);
            return true;
        } catch (Exception e) {
            log.error("审批通过失败", e);
            return false;
        }
    }
    
    /** 审批拒绝 */
    public boolean rejectAppointment(Long adminUserId, Long appointmentId) {
        try {
            java.util.Optional<Appointment> opt = appointmentRepository.findById(appointmentId);
            if (!opt.isPresent()) return false;
            Appointment ap = opt.get();
            ap.setStatus("CANCELLED");
            appointmentRepository.save(ap);
            return true;
        } catch (Exception e) {
            log.error("审批拒绝失败", e);
            return false;
        }
    }
    
    /** 完成投放：写入记录以便社区统计 */
    public boolean completeAppointment(Long adminUserId, Long appointmentId) {
        try {
            java.util.Optional<Appointment> opt = appointmentRepository.findById(appointmentId);
            if (!opt.isPresent()) return false;
            Appointment ap = opt.get();
            ap.setStatus("COMPLETED");
            appointmentRepository.save(ap);
            // 写入记录
            com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord record = new com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord();
            record.setUserId(ap.getUserId());
            record.setGarbageName(ap.getGarbageType());
            record.setCategory(ap.getGarbageType());
            record.setMethod("throw");
            record.setCreateTime(LocalDateTime.now());
            // 估算碳减排：简单示例，按类别设置固定系数；可结合 GarbageInfoService 增强
            Double carbon = 0.0;
            if (ap.getGarbageType() != null) {
                if (ap.getGarbageType().contains("可回收")) carbon = 0.3;
                else if (ap.getGarbageType().contains("厨余")) carbon = 0.1;
                else if (ap.getGarbageType().contains("有害")) carbon = 0.05;
                else carbon = 0.02;
            }
            record.setCarbonReduction(carbon);
            try {
                if (!"anonymous".equals(ap.getUserId())) {
                    Long uid = Long.valueOf(ap.getUserId());
                    com.atguigu.zhinenglajifenleizhushousheji.entity.User u = userRepository.findById(uid).orElse(null);
                    if (u != null) record.setCommunityId(u.getCommunityId());
                }
            } catch (Exception ignore) {}
            garbageRecordRepository.save(record);
            return true;
        } catch (Exception e) {
            log.error("完成预约生成记录失败", e);
            return false;
        }
    }
}
