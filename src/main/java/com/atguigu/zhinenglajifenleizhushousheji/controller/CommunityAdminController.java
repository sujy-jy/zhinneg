package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Activity;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Announcement;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Appointment;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Region;
import com.atguigu.zhinenglajifenleizhushousheji.entity.RegionPolicy;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.service.AppointmentService;
import com.atguigu.zhinenglajifenleizhushousheji.service.CommunityService;
import com.atguigu.zhinenglajifenleizhushousheji.service.DisposalPointService;
import com.atguigu.zhinenglajifenleizhushousheji.service.RegionService;
import com.atguigu.zhinenglajifenleizhushousheji.service.RegionStatisticsService;
import com.atguigu.zhinenglajifenleizhushousheji.repository.ActivityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.AnnouncementRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/community")
@CrossOrigin
public class CommunityAdminController {
    
    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DisposalPointService disposalPointService;

    @Autowired
    private RegionService regionService;

    @Autowired
    private RegionStatisticsService regionStatisticsService;

    @Autowired
    private CommunityService communityService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;
    
    private User getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return null;
        return userRepository.findById(userId).orElse(null);
    }
    
    private boolean checkCommunityAdmin(HttpSession session) {
        User user = getCurrentUser(session);
        return user != null && ("COMMUNITY_ADMIN".equals(user.getRole()) || "SUPER_ADMIN".equals(user.getRole()));
    }
    
    private Long getCommunityId(HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return null;
        
        if ("SUPER_ADMIN".equals(user.getRole())) {
            return null;
        }
        
        return user.getCommunityId();
    }
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }
        
        Map<String, Object> dashboard = regionStatisticsService.getDashboardData(communityId);
        dashboard.put("disposalPointCount", disposalPointService.countActiveByCommunityId(communityId));
        
        return ResponseEntity.ok(Map.of("success", true, "data", dashboard));
    }
    
    @GetMapping("/disposal-points")
    public ResponseEntity<?> getDisposalPoints(HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }
        
        List<?> points = disposalPointService.getDisposalPointsByCommunityId(communityId);
        return ResponseEntity.ok(Map.of("success", true, "data", points));
    }
    
    @PostMapping("/disposal-points")
    public ResponseEntity<?> createDisposalPoint(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }
        
        try {
            User user = getCurrentUser(session);
            
            DisposalPoint point = new DisposalPoint();
            point.setPointName((String) body.get("pointName"));
            point.setAddress((String) body.get("address"));
            point.setLongitude(body.get("longitude") != null ? Double.valueOf(body.get("longitude").toString()) : null);
            point.setLatitude(body.get("latitude") != null ? Double.valueOf(body.get("latitude").toString()) : null);
            point.setRegionId(body.get("regionId") != null ? Long.valueOf(body.get("regionId").toString()) : null);
            point.setCommunityId(communityId);
            point.setOperatingHours((String) body.get("operatingHours"));
            point.setManagerName((String) body.get("managerName"));
            point.setManagerPhone((String) body.get("managerPhone"));
            point.setCapacity(body.get("capacity") != null ? Double.valueOf(body.get("capacity").toString()) : null);
            
            com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint saved = 
                disposalPointService.createDisposalPoint(point, null, user.getId(), user.getUsername());
            
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "创建成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/appointments")
    public ResponseEntity<?> getAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Appointment> appointments;
        
        if ("pending".equals(status)) {
            appointments = appointmentService.getPendingAppointmentsByCommunityId(communityId, pageable);
        } else {
            appointments = appointmentService.getAppointmentsByCommunityId(communityId, pageable);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", appointments.getContent());
        result.put("totalElements", appointments.getTotalElements());
        result.put("totalPages", appointments.getTotalPages());
        result.put("currentPage", page);
        
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }
    
    @PutMapping("/appointments/{id}/confirm")
    public ResponseEntity<?> confirmAppointment(@PathVariable Long id, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            User user = getCurrentUser(session);
            Appointment saved = appointmentService.confirmAppointment(id, user.getId());
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "确认成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/appointments/{id}/complete")
    public ResponseEntity<?> completeAppointment(@PathVariable Long id, @RequestBody Map<String, Double> body, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            Double actualWeight = body.get("actualWeight");
            Appointment saved = appointmentService.completeAppointment(id, actualWeight);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "完成成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            User user = getCurrentUser(session);
            Appointment saved = appointmentService.adminCancelAppointment(id, user.getId());
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "取消成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics(
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }
        
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();
        
        Map<String, Object> summary = regionStatisticsService.getStatisticsSummary(null, communityId, startDate, endDate);
        return ResponseEntity.ok(Map.of("success", true, "data", summary));
    }
    
    @GetMapping("/my-community")
    public ResponseEntity<?> getCommunityInfo(HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "未登录"));
        }
        
        Long communityId = user.getCommunityId();
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", true, "data", null));
        }
        
        Community community = communityRepository.findById(communityId).orElse(null);
        return ResponseEntity.ok(Map.of("success", true, "data", community));
    }
    
    // ==================== 区域政策管理API ====================
    
    @GetMapping("/regions")
    public ResponseEntity<?> getRegions(HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        List<Region> regions = regionService.getAllActiveRegions();
        return ResponseEntity.ok(Map.of("success", true, "data", regions));
    }
    
    @GetMapping("/regions/{id}")
    public ResponseEntity<?> getRegionById(@PathVariable Long id, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        return regionService.getRegionById(id)
            .map(region -> ResponseEntity.ok(Map.of("success", true, "data", region)))
            .orElse(ResponseEntity.ok(Map.of("success", false, "message", "区域不存在")));
    }
    
    @GetMapping("/regions/{id}/policies")
    public ResponseEntity<?> getRegionPolicies(@PathVariable Long id, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        List<RegionPolicy> policies = regionService.getRegionPolicies(id);
        return ResponseEntity.ok(Map.of("success", true, "data", policies));
    }
    
    @PostMapping("/regions")
    public ResponseEntity<?> createRegion(@RequestBody Region region, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            Region saved = regionService.createRegion(region);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "创建成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/regions/{id}")
    public ResponseEntity<?> updateRegion(@PathVariable Long id, @RequestBody Region region, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            Region saved = regionService.updateRegion(id, region);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/regions/{id}/status")
    public ResponseEntity<?> updateRegionStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            Integer status = body.get("status");
            Region saved = regionService.updateRegionStatus(id, status);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "状态更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PostMapping("/regions/{id}/policies")
    public ResponseEntity<?> saveRegionPolicies(@PathVariable Long id, @RequestBody List<RegionPolicy> policies, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            regionService.saveRegionPolicies(id, policies);
            return ResponseEntity.ok(Map.of("success", true, "message", "政策保存成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // ==================== 投放点状态更新API ====================
    
    @PutMapping("/disposal-points/{id}/status")
    public ResponseEntity<?> updateDisposalPointStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }
        
        try {
            User user = getCurrentUser(session);
            Integer status = body.get("status");
            com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint saved = 
                disposalPointService.updateDisposalPointStatus(id, status, user.getId(), user.getUsername());
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "状态更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== 活动管理API ====================

    @GetMapping("/admin/activities")
    public ResponseEntity<?> getAdminActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }

        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }

        try {
            org.springframework.data.domain.Page<Activity> activities = communityService.getActivities(communityId, page, size);
            return ResponseEntity.ok(Map.of("success", true, "data", activities));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/admin/activity")
    public ResponseEntity<?> createActivity(@RequestBody Activity activity, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }

        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }

        try {
            activity.setCommunityId(communityId);
            Activity saved = activityRepository.save(activity);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "活动创建成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/admin/activity/{id}")
    public ResponseEntity<?> updateActivity(@PathVariable Long id, @RequestBody Activity activity, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }

        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }

        try {
            Activity existing = activityRepository.findById(id).orElse(null);
            if (existing == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "活动不存在"));
            }
            if (!existing.getCommunityId().equals(communityId)) {
                return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权操作其他社区的活动"));
            }

            activity.setId(id);
            activity.setCommunityId(communityId);
            Activity saved = activityRepository.save(activity);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "活动更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/admin/activity/{id}")
    public ResponseEntity<?> deleteActivity(@PathVariable Long id, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }

        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }

        try {
            Activity existing = activityRepository.findById(id).orElse(null);
            if (existing == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "活动不存在"));
            }
            if (!existing.getCommunityId().equals(communityId)) {
                return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权操作其他社区的活动"));
            }

            activityRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "活动删除成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ==================== 公告管理API ====================

    @GetMapping("/admin/announcements")
    public ResponseEntity<?> getAdminAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }

        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }

        try {
            org.springframework.data.domain.Page<Announcement> announcements = communityService.getAnnouncements(communityId, page, size);
            return ResponseEntity.ok(Map.of("success", true, "data", announcements));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/admin/announcement")
    public ResponseEntity<?> createAnnouncement(@RequestBody Announcement announcement, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }

        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }

        try {
            announcement.setCommunityId(communityId);
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            announcement.setCreatedAt(now);
            announcement.setPublishTime(now);
            Announcement saved = announcementRepository.save(announcement);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "公告发布成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/admin/announcement/{id}")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Long id, HttpSession session) {
        if (!checkCommunityAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }

        Long communityId = getCommunityId(session);
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "未关联社区"));
        }

        try {
            Announcement existing = announcementRepository.findById(id).orElse(null);
            if (existing == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "公告不存在"));
            }
            if (!existing.getCommunityId().equals(communityId)) {
                return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权操作其他社区的公告"));
            }

            announcementRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "公告删除成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
