package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Activity;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Announcement;
import com.atguigu.zhinenglajifenleizhushousheji.service.CommunityService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.CommunityVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpSession;

// 社区相关接口，处理社区信息、活动、公告等操作
@RestController
@RequestMapping("/api/community")
@CrossOrigin
public class CommunityController {
    
    private static final Logger log = LoggerFactory.getLogger(CommunityController.class);
    
    @Autowired
    private CommunityService communityService;

    // 获取所有社区列表（用于注册选择）
    @GetMapping("/list")
    public List<Community> getAllCommunities() {
        // 临时调试用的日志，上线前要去掉 - 之前前端说社区列表不显示，加了这个来排查
        System.out.println("[CommunityController] Received request for /api/community/list");
        List<Community> communities = communityService.getAllCommunities();
        System.out.println("[CommunityController] Returning " + (communities != null ? communities.size() : 0) + " communities");
        return communities;
    }
    
    // 获取社区信息和统计数据
    // 前端注册时通过社区名称查询详细信息
    @GetMapping("/info")
    public CommunityVO getCommunityInfo(@RequestParam String communityName) {
        try {
            log.info("获取社区 {} 的信息", communityName);
            return communityService.getCommunityInfo(communityName);
        } catch (Exception e) {
            log.error("获取社区信息失败", e);
            CommunityVO errorResult = new CommunityVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("获取社区信息失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    // 获取当前用户绑定的社区信息
    @GetMapping("/my")
    public CommunityVO getMyCommunity(HttpSession session) {
        Long communityId = (Long) session.getAttribute("communityId");
        if (communityId == null) {
            CommunityVO errorResult = new CommunityVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("未登录或未绑定社区");
            return errorResult;
        }
        try {
            return communityService.getCommunityInfoById(communityId);
        } catch (Exception e) {
            CommunityVO errorResult = new CommunityVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("获取我的社区信息失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    // 获取社区环保排名
    // 月份格式：yyyy-MM，例如 "2024-01"
    @GetMapping("/ranking")
    public Object getCommunityRanking(@RequestParam String month) {
        try {
            log.info("获取 {} 月份的社区环保排名", month);
            return communityService.generateCommunityRanking(month);
        } catch (Exception e) {
            log.error("获取社区排名失败", e);
            return "获取社区排名失败: " + e.getMessage();
        }
    }

    // 根据ID获取社区详情
    // 这个接口主要用于管理员查看社区详细信息
    @GetMapping("/{id}")
    public Community getCommunityById(@PathVariable Long id) {
        try {
            log.info("获取社区 {} 的详情", id);
            return communityService.getCommunityById(id);
        } catch (Exception e) {
            log.error("获取社区详情失败", e);
            return null;
        }
    }

    // 获取社区活动列表
    // 严格隔离：只有本社区成员可以查看
    @GetMapping("/activities")
    public Page<Activity> getCommunityActivities(
            @RequestParam Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        Long userCommunityId = (Long) session.getAttribute("communityId");
        // 这里直接抛异常是临时做法，后续应该统一异常处理 - 前端说要明确的错误提示
        if (userCommunityId == null || !userCommunityId.equals(communityId)) {
             throw new RuntimeException("您不是该社区成员，无法查看活动");
        }
        return communityService.getActivities(communityId, page, size);
    }

    // 获取社区公告列表
    // 严格隔离：只有本社区成员可以查看
    @GetMapping("/announcements")
    public Page<Announcement> getCommunityAnnouncements(
            @RequestParam Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        Long userCommunityId = (Long) session.getAttribute("communityId");
        if (userCommunityId == null || !userCommunityId.equals(communityId)) {
             throw new RuntimeException("您不是该社区成员，无法查看公告");
        }
        return communityService.getAnnouncements(communityId, page, size);
    }

    // 报名社区活动
    @PostMapping("/activity/signup")
    public Map<String, Object> signupActivity(@RequestParam Long activityId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        try {
            return communityService.signupActivity(userId, activityId);
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    // 活动打卡
    // proofUrl：打卡凭证图片URL，可选
    @PostMapping("/activity/check-in")
    public Map<String, Object> checkInActivity(
            @RequestParam Long activityId,
            @RequestParam(required = false) String proofUrl,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        try {
            communityService.checkInActivity(userId, activityId, proofUrl);
            return Map.of("success", true, "message", "打卡成功，等待审核");
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    // 取消活动报名
    @DeleteMapping("/activity/signup/{activityId}")
    public Map<String, Object> cancelSignup(@PathVariable Long activityId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        try {
            return communityService.cancelSignup(userId, activityId);
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    // 获取活动报名状态
    @GetMapping("/activity/signup-status")
    public Map<String, Object> getSignupStatus(@RequestParam Long activityId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Map.of("success", false, "message", "请先登录");
        }
        try {
            return communityService.getSignupStatus(userId, activityId);
        } catch (Exception e) {
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    // 获取最新公告
    // 前端应该控制未加入社区时不调用这个接口
    @GetMapping("/latest-announcement")
    public ResponseEntity<?> getLatestAnnouncement(HttpSession session) {
        Long communityId = (Long) session.getAttribute("communityId");
        // 做个兜底检查，防止直接访问
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", true));
        }
                
        try {
            Announcement announcement = communityService.getLatestAnnouncement(communityId);
            if (announcement != null) {
                // 发布人昵称这里没处理，暂时直接返回实体
                // TODO: 后续需要关联用户表获取真实昵称
                return ResponseEntity.ok(Map.of("success", true, "data", announcement));
            } else {
                return ResponseEntity.ok(Map.of("success", true));
            }
        } catch (Exception e) {
             // 这里直接返回错误信息，前端会显示提示
             // 之前试过统一异常处理，但前端说这样更直观
             return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
