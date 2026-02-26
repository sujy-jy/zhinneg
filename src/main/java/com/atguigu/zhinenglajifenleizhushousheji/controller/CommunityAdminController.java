package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Activity;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Announcement;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenProduct;
import com.atguigu.zhinenglajifenleizhushousheji.service.CommunityAdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/community/admin")
@CrossOrigin
public class CommunityAdminController {

    @Autowired
    private CommunityAdminService communityAdminService;

    // 获取待审核记录
    @GetMapping("/records")
    public Page<GarbageRecord> getPendingRecords(
            @RequestParam Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        // TODO: 校验当前用户是否为该社区管理员
        return communityAdminService.getPendingRecords(communityId, page, size);
    }

    // 审核记录
    @PostMapping("/audit")
    public ResponseEntity<?> auditRecord(@RequestBody Map<String, Object> body, HttpSession session) {
        Long recordId = Long.valueOf(body.get("recordId").toString());
        boolean approved = (boolean) body.get("approved");
        String reason = (String) body.get("reason");
        String correctedCategory = (String) body.get("correctedCategory");
        String correctedName = (String) body.get("correctedName");
        
        Long auditorId = (Long) session.getAttribute("userId");
        if (auditorId == null) {
            return ResponseEntity.status(401).body("请先登录");
        }

        try {
            communityAdminService.auditRecord(recordId, auditorId, approved, reason, correctedCategory, correctedName);
            return ResponseEntity.ok().body(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 发布公告
    @PostMapping("/announcement")
    public Announcement createAnnouncement(@RequestBody Map<String, Object> body) {
        Long communityId = Long.valueOf(body.get("communityId").toString());
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        boolean isTop = body.containsKey("isTop") && (boolean) body.get("isTop");
        
        return communityAdminService.createAnnouncement(communityId, title, content, isTop);
    }

    // 获取公告列表
    @GetMapping("/announcements")
    public Page<Announcement> getAnnouncements(
            @RequestParam Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return communityAdminService.getAnnouncements(communityId, page, size);
    }

    @DeleteMapping("/announcement/{id}")
    public ResponseEntity<?> deleteAnnouncement(
            @PathVariable Long id,
            @RequestParam Long communityId) {
        try {
            communityAdminService.deleteAnnouncement(communityId, id);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/clear-data")
    public ResponseEntity<?> clearData() {
        communityAdminService.clearActivitiesAndAnnouncements();
        return ResponseEntity.ok(Map.of("success", true, "message", "数据已清除"));
    }

    // 发布活动
    @PostMapping("/activity")
    public Activity createActivity(@RequestBody Activity activity) {
        return communityAdminService.createActivity(activity);
    }

    // 获取活动列表
    @GetMapping("/activities")
    public Page<Activity> getActivities(
            @RequestParam Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return communityAdminService.getActivities(communityId, page, size);
    }

    @DeleteMapping("/activity/{id}")
    public ResponseEntity<?> deleteActivity(
            @PathVariable Long id,
            @RequestParam Long communityId) {
        try {
            communityAdminService.deleteActivity(communityId, id);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/activity/{id}")
    public ResponseEntity<?> updateActivity(
            @PathVariable Long id,
            @RequestBody Activity activity) {
        try {
            Long communityId = activity.getCommunityId();
            if (communityId == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "缺少社区ID"));
            }
            Activity updated = communityAdminService.updateActivity(communityId, id, activity);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 获取待审核的活动打卡
    @GetMapping("/activity/check-ins")
    public ResponseEntity<?> getPendingActivityCheckIns(@RequestParam Long communityId) {
        try {
            return ResponseEntity.ok(communityAdminService.getPendingActivityCheckIns(communityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 审核活动打卡
    @PostMapping("/activity/check-in/audit")
    public ResponseEntity<?> auditActivityCheckIn(@RequestBody Map<String, Object> body) {
        try {
            Long signupId = Long.valueOf(body.get("signupId").toString());
            boolean approved = (boolean) body.get("approved");
            String rejectReason = (String) body.get("rejectReason");
            
            communityAdminService.auditActivityCheckIn(signupId, approved, rejectReason);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // --- 积分商品管理 ---
    @PostMapping("/product")
    public GreenProduct createProduct(@RequestBody GreenProduct product) {
        return communityAdminService.createProduct(product);
    }

    @PutMapping("/product/{id}")
    public GreenProduct updateProduct(@PathVariable Long id, @RequestBody GreenProduct product) {
        return communityAdminService.updateProduct(id, product);
    }

    @DeleteMapping("/product/{id}")
    public void deleteProduct(@PathVariable Long id) {
        communityAdminService.deleteProduct(id);
    }

    @GetMapping("/products")
    public Page<GreenProduct> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return communityAdminService.getProducts(page, size);
    }

    // --- 设备管理 ---
    @PostMapping("/device")
    public DisposalPoint createDevice(@RequestBody DisposalPoint point) {
        return communityAdminService.createDisposalPoint(point);
    }

    @PutMapping("/device/{id}")
    public DisposalPoint updateDevice(@PathVariable Long id, @RequestBody DisposalPoint point) {
        return communityAdminService.updateDisposalPoint(id, point);
    }

    @DeleteMapping("/device/{id}")
    public void deleteDevice(@PathVariable Long id) {
        communityAdminService.deleteDisposalPoint(id);
    }

    @GetMapping("/devices")
    public List<DisposalPoint> getDevices(@RequestParam Long communityId) {
        return communityAdminService.getDisposalPointsByCommunity(communityId);
    }

    // --- 成员管理 ---

    /**
     * 获取社区成员列表
     */
    @GetMapping("/members")
    public ResponseEntity<?> getCommunityMembers(
            @RequestParam Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            return ResponseEntity.ok(communityAdminService.getCommunityMembers(communityId, page, size));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * 获取待审核成员列表
     */
    @GetMapping("/members/pending")
    public ResponseEntity<?> getPendingMembers(@RequestParam Long communityId) {
        try {
            return ResponseEntity.ok(communityAdminService.getPendingMembers(communityId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * 审核成员申请
     */
    @PostMapping("/members/audit")
    public ResponseEntity<?> auditMember(@RequestBody Map<String, Object> body) {
        try {
            Long memberId = Long.valueOf(body.get("memberId").toString());
            boolean approved = (boolean) body.get("approved");
            String remark = (String) body.get("remark");

            communityAdminService.auditMember(memberId, approved, remark);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * 移除社区成员
     */
    @DeleteMapping("/members/{userId}")
    public ResponseEntity<?> removeMember(
            @PathVariable Long userId,
            @RequestParam Long communityId) {
        try {
            communityAdminService.removeMember(communityId, userId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    /**
     * 获取待审核成员数量
     */
    @GetMapping("/members/pending-count")
    public ResponseEntity<?> getPendingMemberCount(@RequestParam Long communityId) {
        try {
            Long count = communityAdminService.getPendingMemberCount(communityId);
            return ResponseEntity.ok(Map.of("success", true, "count", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
