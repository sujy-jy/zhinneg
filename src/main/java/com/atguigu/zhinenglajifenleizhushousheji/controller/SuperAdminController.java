package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.service.SuperAdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/super/admin")
@CrossOrigin
public class SuperAdminController {

    @Autowired
    private SuperAdminService superAdminService;

    // 检查是否为超级管理员
    private void checkSuperAdmin(HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (!"SUPER_ADMIN".equals(role)) {
            throw new RuntimeException("无权访问");
        }
    }

    // 获取社区列表
    @GetMapping("/communities")
    public Page<Community> getCommunities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        checkSuperAdmin(session);
        return superAdminService.getCommunities(page, size);
    }

    // 创建/更新社区
    @PostMapping("/community")
    public Community saveCommunity(@RequestBody Community community, HttpSession session) {
        checkSuperAdmin(session);
        return superAdminService.saveCommunity(community);
    }

    // 分配社区管理员
    @PostMapping("/assign-admin")
    public ResponseEntity<?> assignCommunityAdmin(@RequestBody Map<String, Object> body, HttpSession session) {
        checkSuperAdmin(session);
        Long communityId = Long.valueOf(body.get("communityId").toString());
        String username = (String) body.get("username");
        String password = (String) body.get("password");
        String phone = (String) body.get("phone");
        
        try {
            superAdminService.assignCommunityAdmin(communityId, username, password, phone);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 获取垃圾分类标准
    @GetMapping("/standards")
    public Page<GarbageInfo> getGarbageStandards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        checkSuperAdmin(session);
        return superAdminService.getGarbageStandards(page, size);
    }

    // 保存垃圾分类标准
    @PostMapping("/standard")
    public GarbageInfo saveGarbageStandard(@RequestBody GarbageInfo info, HttpSession session) {
        checkSuperAdmin(session);
        return superAdminService.saveGarbageStandard(info);
    }

    // 删除垃圾分类标准
    @DeleteMapping("/standard/{id}")
    public void deleteGarbageStandard(@PathVariable Long id, HttpSession session) {
        checkSuperAdmin(session);
        superAdminService.deleteGarbageStandard(id);
    }

    // 获取全局统计
    @GetMapping("/stats")
    public Map<String, Object> getGlobalStats(HttpSession session) {
        checkSuperAdmin(session);
        return superAdminService.getGlobalStats();
    }

    // 获取AI模型配置
    @GetMapping("/ai-config")
    public Map<String, Object> getAiConfig(HttpSession session) {
        checkSuperAdmin(session);
        return superAdminService.getAiConfig();
    }

    // 更新AI模型配置
    @PostMapping("/ai-config")
    public ResponseEntity<?> updateAiConfig(@RequestBody Map<String, Object> config, HttpSession session) {
        checkSuperAdmin(session);
        try {
            Double threshold = config.get("threshold") != null ? Double.valueOf(config.get("threshold").toString()) : null;
            Integer maxResults = config.get("maxResults") != null ? Integer.valueOf(config.get("maxResults").toString()) : null;
            Boolean autoModelSelection = config.get("autoModelSelection") != null ? (Boolean) config.get("autoModelSelection") : null;
            
            superAdminService.updateAiConfig(threshold, maxResults, autoModelSelection);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 获取热力图数据
    @GetMapping("/heatmap-data")
    public Map<String, Object> getHeatmapData(HttpSession session) {
        checkSuperAdmin(session);
        return superAdminService.getHeatmapData();
    }

    // ==================== 社区成员统计 ====================

    /**
     * 获取指定社区的成员列表
     */
    @GetMapping("/community/{communityId}/members")
    public ResponseEntity<?> getCommunityMembers(
            @PathVariable Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        checkSuperAdmin(session);
        try {
            return ResponseEntity.ok(superAdminService.getCommunityMembers(communityId, page, size));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * 获取所有社区的成员统计
     */
    @GetMapping("/community/member-stats")
    public ResponseEntity<?> getCommunityMemberStats(HttpSession session) {
        checkSuperAdmin(session);
        try {
            return ResponseEntity.ok(superAdminService.getAllCommunityMemberStats());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
