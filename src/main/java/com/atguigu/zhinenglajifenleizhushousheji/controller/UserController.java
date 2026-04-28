package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityMember;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Family;
import com.atguigu.zhinenglajifenleizhushousheji.service.CommunityAdminService;
import com.atguigu.zhinenglajifenleizhushousheji.service.UserService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.Optional;

import com.atguigu.zhinenglajifenleizhushousheji.utils.JwtUtil;

// 用户相关接口，处理注册、登录、家庭管理和社区成员管理
@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CommunityAdminService communityAdminService;

    @Autowired
    private JwtUtil jwtUtil;
    
    // 用户注册
    // 注意：社区ID为可选，如果不传则用户未绑定社区
    @PostMapping("/register")
    public UserVO register(@RequestBody UserVO userVO) {
        try {
            User user = userService.registerUser(userVO.getUsername(), userVO.getPassword(), userVO.getCommunityId());
            userVO.setSuccess(true);
            userVO.setUserId(user.getId());
            userVO.setRole(user.getRole());
            userVO.setCommunityId(user.getCommunityId());
            
            // 生成JWT Token - 前端需要这个来保持登录状态
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            userVO.setToken(token);

            userVO.setErrorMsg(null);
            return userVO;
        } catch (Exception e) {
            UserVO result = new UserVO();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }
    
    // 用户登录
    // 同时更新session和生成token，兼容前后端不同的认证方式
    @PostMapping("/login")
    public UserVO login(@RequestBody UserVO userVO, HttpSession session) {
        try {
            User user = userService.loginUser(userVO.getUsername(), userVO.getPassword());
            // 将用户信息存储在会话中 - 用于后端接口权限校验
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            session.setAttribute("communityId", user.getCommunityId());
            
            userVO.setSuccess(true);
            userVO.setUserId(user.getId());
            userVO.setRole(user.getRole());
            userVO.setCommunityId(user.getCommunityId());

            // 生成JWT Token - 前端存储，用于后续请求
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            userVO.setToken(token);

            userVO.setErrorMsg(null);
            return userVO;
        } catch (Exception e) {
            UserVO result = new UserVO();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }
    
    // 用户登出
    // 直接使session失效，前端需要自行清除token
    @PostMapping("/logout")
    public UserVO logout(HttpSession session) {
        session.invalidate();
        UserVO result = new UserVO();
        result.setSuccess(true);
        return result;
    }
    
    // 检查登录状态
    // 前端通过这个接口判断用户是否已登录
    @GetMapping("/status")
    public UserVO status(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");
        Long communityId = (Long) session.getAttribute("communityId");
        
        UserVO result = new UserVO();
        if (userId != null && username != null) {
            result.setSuccess(true);
            result.setUserId(userId);
            result.setUsername(username);
            result.setRole(role);
            result.setCommunityId(communityId);
        } else {
            result.setSuccess(false);
        }
        return result;
    }
    
    // 创建家庭账户
    // 注意：创建者会自动成为家庭成员
    @PostMapping("/family/create")
    public UserVO createFamily(@RequestBody UserVO userVO, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                throw new RuntimeException("用户未登录");
            }
            
            Family family = userService.createFamily(userVO.getFamilyName());
            
            // 将创建者添加到家庭中 - 这里必须同步执行，否则创建者不在家庭里
            userService.addUserToFamily(userId, family.getId());
            
            userVO.setSuccess(true);
            userVO.setFamilyId(family.getId());
            userVO.setErrorMsg(null);
            return userVO;
        } catch (Exception e) {
            UserVO result = new UserVO();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }
    
    // 加入家庭账户
    // 注意：一个用户只能加入一个家庭
    @PostMapping("/family/join")
    public UserVO joinFamily(@RequestBody UserVO userVO, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                throw new RuntimeException("用户未登录");
            }

            User user = userService.addUserToFamily(userId, userVO.getFamilyId());

            userVO.setSuccess(true);
            userVO.setFamilyId(user.getFamilyId());
            userVO.setErrorMsg(null);
            return userVO;
        } catch (Exception e) {
            UserVO result = new UserVO();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }

    // ==================== 社区成员管理 ====================

    // 用户申请加入社区
    // 支持同时更新用户的真实姓名和手机号
    @PostMapping("/apply-community")
    public ResponseEntity<?> applyJoinCommunity(@RequestBody Map<String, Object> body, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录"));
        }

        Long communityId = Long.valueOf(body.get("communityId").toString());
        String remark = (String) body.get("remark");

        // 如果包含真实姓名或手机号，更新用户信息
        // 这里做是因为前端申请社区时通常会要求填写这些信息
        String realName = (String) body.get("name");
        String phone = (String) body.get("phone");
        
        if (realName != null || phone != null) {
            User user = userService.getUserById(userId);
            if (realName != null) user.setRealName(realName);
            if (phone != null) user.setPhoneNumber(phone);
            userService.updateProfile(userId, user);
        }

        try {
            communityAdminService.applyJoinCommunity(userId, communityId, remark);
            return ResponseEntity.ok(Map.of("success", true, "message", "申请已提交，请等待审核"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 查询用户社区状态
    // 这里逻辑比较复杂，处理了多种边界情况和数据不一致的问题
    @GetMapping("/community-status")
    public ResponseEntity<?> getCommunityStatus(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录"));
        }

        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "用户不存在"));
            }

            // 如果用户已有社区ID，查询成员状态
            if (user.getCommunityId() != null) {
                Optional<CommunityMember> memberOpt = communityAdminService.findMemberByUserAndCommunity(userId, user.getCommunityId());
                if (memberOpt.isPresent()) {
                    CommunityMember member = memberOpt.get();
                    return ResponseEntity.ok(Map.of(
                        "success", true,
                        "hasCommunity", true,
                        "communityId", user.getCommunityId(),
                        "status", member.getStatus(),
                        "statusText", member.getStatusText(),
                        "auditRemark", member.getAuditRemark() != null ? member.getAuditRemark() : ""
                    ));
                } else {
                    // 数据不一致：用户表有ID但成员表无记录
                    // 自动修复：清除用户表的 communityId
                    // 这种情况可能是因为手动修改数据库导致的
                    user.setCommunityId(null);
                    userService.updateProfile(userId, user);
                    session.setAttribute("communityId", null);
                    // 继续向下执行，视为未加入
                }
            }

            // 自动修复：检查是否有已通过的社区成员记录
            // 这种情况可能是因为审核通过后用户表未更新
            Optional<CommunityMember> approvedMember = communityAdminService.findApprovedMemberByUserId(userId);
            if (approvedMember.isPresent()) {
                CommunityMember member = approvedMember.get();
                // 同步用户信息
                userService.updateUserCommunity(userId, member.getCommunityId());
                // 更新session
                session.setAttribute("communityId", member.getCommunityId());
                
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "hasCommunity", true,
                    "communityId", member.getCommunityId(),
                    "status", member.getStatus(),
                    "statusText", member.getStatusText(),
                    "auditRemark", member.getAuditRemark() != null ? member.getAuditRemark() : ""
                ));
            }

            // 查询是否有待审核的申请
            Optional<CommunityMember> pendingMember = communityAdminService.findPendingMemberByUserId(userId);
            if (pendingMember.isPresent()) {
                CommunityMember member = pendingMember.get();
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "hasCommunity", false,
                    "pendingCommunityId", member.getCommunityId(),
                    "status", member.getStatus(),
                    "statusText", member.getStatusText()
                ));
            }

            // 查询是否有其他状态的记录（如已拒绝）
            Optional<CommunityMember> anyMember = communityAdminService.findAnyMemberByUserId(userId);
            if (anyMember.isPresent()) {
                CommunityMember member = anyMember.get();
                // 如果是已拒绝，返回状态让前端显示
                if (member.getStatus() == CommunityMember.STATUS_REJECTED) {
                     return ResponseEntity.ok(Map.of(
                        "success", true,
                        "hasCommunity", false,
                        "status", member.getStatus(),
                        "statusText", member.getStatusText(),
                        "auditRemark", member.getAuditRemark() != null ? member.getAuditRemark() : "您的申请未通过"
                    ));
                }
            }

            // 没有社区关联
            return ResponseEntity.ok(Map.of(
                "success", true,
                "hasCommunity", false,
                "statusText", "未加入社区"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 用户退出社区
    // 注意：退出后需要更新session中的社区ID
    @PostMapping("/leave-community")
    public ResponseEntity<?> leaveCommunity(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "请先登录"));
        }

        try {
            User user = userService.getUserById(userId);
            if (user == null || user.getCommunityId() == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "您未加入任何社区"));
            }

            Long communityId = user.getCommunityId();
            communityAdminService.removeMember(communityId, userId);

            // 更新session - 否则用户刷新后可能还会看到旧的社区信息
            session.setAttribute("communityId", null);

            return ResponseEntity.ok(Map.of("success", true, "message", "已退出社区"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
