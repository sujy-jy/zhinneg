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

@RestController
@RequestMapping("/api/community")
@CrossOrigin
public class CommunityController {
    
    private static final Logger log = LoggerFactory.getLogger(CommunityController.class);
    
    @Autowired
    private CommunityService communityService;

    /**
     * 获取所有社区列表（用于注册选择）
     */
    @GetMapping("/list")
    public List<Community> getAllCommunities() {
        System.out.println("[CommunityController] Received request for /api/community/list");
        List<Community> communities = communityService.getAllCommunities();
        System.out.println("[CommunityController] Returning " + (communities != null ? communities.size() : 0) + " communities");
        return communities;
    }
    
    /**
     * 获取社区信息和统计数据
     * 
     * @param communityName 社区名称
     * @return 社区信息
     */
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
    
    /**
     * 获取社区环保排名
     * 
     * @param month 月份
     * @return 排名列表
     */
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

    /**
     * 根据ID获取社区详情
     *
     * @param id 社区ID
     * @return 社区详情
     */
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

    @GetMapping("/activities")
    public Page<Activity> getCommunityActivities(
            @RequestParam Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        Long userCommunityId = (Long) session.getAttribute("communityId");
        // 严格隔离：只有本社区成员可以查看
        if (userCommunityId == null || !userCommunityId.equals(communityId)) {
             throw new RuntimeException("您不是该社区成员，无法查看活动");
        }
        return communityService.getActivities(communityId, page, size);
    }

    @GetMapping("/announcements")
    public Page<Announcement> getCommunityAnnouncements(
            @RequestParam Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        Long userCommunityId = (Long) session.getAttribute("communityId");
        // 严格隔离：只有本社区成员可以查看
        if (userCommunityId == null || !userCommunityId.equals(communityId)) {
             throw new RuntimeException("您不是该社区成员，无法查看公告");
        }
        return communityService.getAnnouncements(communityId, page, size);
    }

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

    @GetMapping("/latest-announcement")
    public ResponseEntity<?> getLatestAnnouncement(HttpSession session) {
        Long communityId = (Long) session.getAttribute("communityId");
        // 如果用户未登录或未加入社区，也可以尝试返回空或特定信息
        // 题目要求：若用户未加入任何社区，公告卡片显示“暂无公告”占位文本，不触发接口请求。
        // 所以前端会控制，如果调用了，说明用户有 communityId (from session or frontend state)
        // 但为了安全，我们检查一下
        
        // 如果 session 中没有 communityId，尝试从 URL 参数获取？不，题目说是“用户所在社区”
        if (communityId == null) {
            return ResponseEntity.ok(Map.of("success", true, "data", null));
        }
        
        try {
            Announcement announcement = communityService.getLatestAnnouncement(communityId);
            if (announcement != null) {
                // 填充发布人昵称（这里假设 adminUsername 就是昵称，或者需要查询 User 表）
                // 简单起见，返回公告实体，前端处理
                return ResponseEntity.ok(Map.of("success", true, "data", announcement));
            } else {
                return ResponseEntity.ok(Map.of("success", true, "data", null));
            }
        } catch (Exception e) {
             return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
