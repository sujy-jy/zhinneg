package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPointType;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.service.DisposalPointService;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/disposal-points")
@CrossOrigin
public class AdminDisposalPointController {
    
    @Autowired
    private DisposalPointService disposalPointService;
    
    @Autowired
    private UserRepository userRepository;
    
    private boolean checkAdmin(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return false;
        
        User user = userRepository.findById(userId).orElse(null);
        return user != null && ("SUPER_ADMIN".equals(user.getRole()) || "COMMUNITY_ADMIN".equals(user.getRole()));
    }
    
    private boolean checkSuperAdmin(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return false;
        
        User user = userRepository.findById(userId).orElse(null);
        return user != null && "SUPER_ADMIN".equals(user.getRole());
    }
    
    private User getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return null;
        return userRepository.findById(userId).orElse(null);
    }
    
    @GetMapping
    public ResponseEntity<?> getAllDisposalPoints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        if (!checkAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<DisposalPoint> points = disposalPointService.getAllDisposalPoints(pageable);
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", points.getContent());
        result.put("totalElements", points.getTotalElements());
        result.put("totalPages", points.getTotalPages());
        result.put("currentPage", page);
        
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getDisposalPointById(@PathVariable Long id, HttpSession session) {
        if (!checkAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        return disposalPointService.getDisposalPointById(id)
            .map(point -> ResponseEntity.ok(Map.of("success", true, "data", point)))
            .orElse(ResponseEntity.ok(Map.of("success", false, "message", "投放点不存在")));
    }
    
    @GetMapping("/region/{regionId}")
    public ResponseEntity<?> getDisposalPointsByRegionId(@PathVariable Long regionId, HttpSession session) {
        if (!checkAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        List<DisposalPoint> points = disposalPointService.getDisposalPointsByRegionId(regionId);
        return ResponseEntity.ok(Map.of("success", true, "data", points));
    }
    
    @PostMapping
    public ResponseEntity<?> createDisposalPoint(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!checkAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            User user = getCurrentUser(session);
            
            DisposalPoint point = new DisposalPoint();
            point.setPointName((String) body.get("pointName"));
            point.setAddress((String) body.get("address"));
            point.setLongitude(body.get("longitude") != null ? Double.valueOf(body.get("longitude").toString()) : null);
            point.setLatitude(body.get("latitude") != null ? Double.valueOf(body.get("latitude").toString()) : null);
            point.setRegionId(body.get("regionId") != null ? Long.valueOf(body.get("regionId").toString()) : null);
            point.setCommunityId(body.get("communityId") != null ? Long.valueOf(body.get("communityId").toString()) : null);
            point.setOperatingHours((String) body.get("operatingHours"));
            point.setManagerName((String) body.get("managerName"));
            point.setManagerPhone((String) body.get("managerPhone"));
            point.setCapacity(body.get("capacity") != null ? Double.valueOf(body.get("capacity").toString()) : null);
            point.setImageUrl((String) body.get("imageUrl"));
            
            List<DisposalPointType> types = null;
            if (body.get("garbageTypes") != null) {
                types = com.fasterxml.jackson.databind.ObjectMapper
                    .class.cast(new com.fasterxml.jackson.databind.ObjectMapper())
                    .convertValue(body.get("garbageTypes"), 
                        new com.fasterxml.jackson.core.type.TypeReference<List<DisposalPointType>>() {});
            }
            
            DisposalPoint saved = disposalPointService.createDisposalPoint(point, types, user.getId(), user.getUsername());
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "创建成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDisposalPoint(@PathVariable Long id, @RequestBody DisposalPoint point, HttpSession session) {
        if (!checkAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            User user = getCurrentUser(session);
            DisposalPoint saved = disposalPointService.updateDisposalPoint(id, point, user.getId(), user.getUsername());
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDisposalPoint(@PathVariable Long id, HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "只有超级管理员可以删除投放点"));
        }
        
        try {
            User user = getCurrentUser(session);
            disposalPointService.deleteDisposalPoint(id, user.getId(), user.getUsername());
            return ResponseEntity.ok(Map.of("success", true, "message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateDisposalPointStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body, HttpSession session) {
        if (!checkAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            User user = getCurrentUser(session);
            Integer status = body.get("status");
            DisposalPoint saved = disposalPointService.updateDisposalPointStatus(id, status, user.getId(), user.getUsername());
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "状态更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/types")
    public ResponseEntity<?> updateDisposalPointTypes(@PathVariable Long id, @RequestBody List<DisposalPointType> types, HttpSession session) {
        if (!checkAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            disposalPointService.updateDisposalPointTypes(id, types);
            return ResponseEntity.ok(Map.of("success", true, "message", "垃圾类型更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/{id}/logs")
    public ResponseEntity<?> getDisposalPointLogs(@PathVariable Long id, HttpSession session) {
        if (!checkAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        return ResponseEntity.ok(Map.of("success", true, "data", disposalPointService.getDisposalPointLogs(id)));
    }
}
