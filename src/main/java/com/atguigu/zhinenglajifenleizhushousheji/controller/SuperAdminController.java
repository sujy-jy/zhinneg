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

    // 检查是否为超级管理员 (已废弃，改用JWT拦截器)
    private void checkSuperAdmin(HttpSession session) {
        // Interceptor handles auth
    }

    // 获取社区列表
    @GetMapping("/communities")
    public Page<Community> getCommunities(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return superAdminService.getCommunities(name, page, size);
    }

    // 创建/更新社区
    @PostMapping("/community")
    public Community saveCommunity(@RequestBody Community community) {
        return superAdminService.saveCommunity(community);
    }

    // 批量重置五个社区密码为明文
    @PostMapping("/reset-target-passwords")
    public ResponseEntity<?> resetTargetPasswords() {
        superAdminService.resetAllCommunityPasswordsToPlaintext();
        return ResponseEntity.ok(Map.of("success", true, "message", "已重置铜锣湾等五个社区密码为明文"));
    }

    // 分配社区管理员
    @PostMapping("/assign-admin")
    public ResponseEntity<?> assignCommunityAdmin(@RequestBody Map<String, Object> body) {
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
            @RequestParam(defaultValue = "10") int size) {
        return superAdminService.getGarbageStandards(page, size);
    }

    // 保存垃圾分类标准
    @PostMapping("/standard")
    public GarbageInfo saveGarbageStandard(@RequestBody GarbageInfo info) {
        return superAdminService.saveGarbageStandard(info);
    }

    // 删除垃圾分类标准
    @DeleteMapping("/standard/{id}")
    public void deleteGarbageStandard(@PathVariable Long id) {
        superAdminService.deleteGarbageStandard(id);
    }

    // 获取全局统计
    @GetMapping("/stats")
    public Map<String, Object> getGlobalStats() {
        return superAdminService.getGlobalStats();
    }

    // 获取AI模型配置
    @GetMapping("/ai-config")
    public Map<String, Object> getAiConfig() {
        return superAdminService.getAiConfig();
    }

    // 更新AI模型配置
    @PostMapping("/ai-config")
    public ResponseEntity<?> updateAiConfig(@RequestBody Map<String, Object> config) {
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
    public Map<String, Object> getHeatmapData() {
        return superAdminService.getHeatmapData();
    }
    
    // 初始化特定社区管理员
    @PostMapping("/init-admins")
    public Map<String, String> initCommunityAdmins() {
        return superAdminService.initCommunityAdmins();
    }
    
    // 获取图表数据
    @GetMapping("/stats/chart")
    public Map<String, Object> getGarbageRecordChartData(@RequestParam(defaultValue = "day") String type) {
        return superAdminService.getGarbageRecordChartData(type);
    }
    
    // 重置密码
    @PostMapping("/admin/reset-password")
    public Map<String, Object> resetPassword(@RequestBody Map<String, Long> body) {
        String newPassword = superAdminService.resetPassword(body.get("userId"));
        return Map.of("success", true, "newPassword", newPassword);
    }

    // 更新状态
    @PostMapping("/admin/status")
    public ResponseEntity<?> updateUserStatus(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        Integer status = Integer.valueOf(body.get("status").toString());
        superAdminService.updateUserStatus(userId, status);
        return ResponseEntity.ok(Map.of("success", true));
    }

    // 解绑社区
    @PostMapping("/admin/unbind")
    public ResponseEntity<?> unbindCommunity(@RequestBody Map<String, Long> body) {
        superAdminService.unbindCommunity(body.get("userId"));
        return ResponseEntity.ok(Map.of("success", true));
    }

    // ==================== 社区成员统计 ====================

    /**
     * 获取指定社区的成员列表
     */
    @GetMapping("/community/{communityId}/members")
    public ResponseEntity<?> getCommunityMembers(
            @PathVariable Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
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
    public ResponseEntity<?> getCommunityMemberStats() {
        try {
            return ResponseEntity.ok(superAdminService.getAllCommunityMemberStats());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
