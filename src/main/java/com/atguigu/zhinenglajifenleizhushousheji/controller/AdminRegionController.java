package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Region;
import com.atguigu.zhinenglajifenleizhushousheji.entity.RegionPolicy;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.service.RegionService;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/regions")
@CrossOrigin
public class AdminRegionController {
    
    @Autowired
    private RegionService regionService;
    
    @Autowired
    private UserRepository userRepository;
    
    private boolean checkSuperAdmin(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return false;
        
        User user = userRepository.findById(userId).orElse(null);
        return user != null && "SUPER_ADMIN".equals(user.getRole());
    }
    
    @GetMapping
    public ResponseEntity<?> getAllRegions(HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        List<Region> regions = regionService.getAllRegions();
        return ResponseEntity.ok(Map.of("success", true, "data", regions));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getRegionById(@PathVariable Long id, HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        return regionService.getRegionById(id)
            .map(region -> ResponseEntity.ok(Map.of("success", true, "data", region)))
            .orElse(ResponseEntity.ok(Map.of("success", false, "message", "区域不存在")));
    }
    
    @PostMapping
    public ResponseEntity<?> createRegion(@RequestBody Region region, HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            Region saved = regionService.createRegion(region);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "创建成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRegion(@PathVariable Long id, @RequestBody Region region, HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            Region saved = regionService.updateRegion(id, region);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRegion(@PathVariable Long id, HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            regionService.deleteRegion(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateRegionStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body, HttpSession session) {
        if (!checkSuperAdmin(session)) {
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
    
    @GetMapping("/{id}/policies")
    public ResponseEntity<?> getRegionPolicies(@PathVariable Long id, HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        List<RegionPolicy> policies = regionService.getRegionPolicies(id);
        return ResponseEntity.ok(Map.of("success", true, "data", policies));
    }
    
    @PostMapping("/{id}/policies")
    public ResponseEntity<?> saveRegionPolicies(@PathVariable Long id, @RequestBody List<RegionPolicy> policies, HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            regionService.saveRegionPolicies(id, policies);
            return ResponseEntity.ok(Map.of("success", true, "message", "政策保存成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/policy-document")
    public ResponseEntity<?> updatePolicyDocument(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        if (!checkSuperAdmin(session)) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "无权限访问"));
        }
        
        try {
            Long userId = (Long) session.getAttribute("userId");
            String policyDocument = body.get("policyDocument");
            String policyVersion = body.get("policyVersion");
            
            Region saved = regionService.updateRegionPolicy(id, policyDocument, policyVersion, userId);
            return ResponseEntity.ok(Map.of("success", true, "data", saved, "message", "政策文档更新成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
