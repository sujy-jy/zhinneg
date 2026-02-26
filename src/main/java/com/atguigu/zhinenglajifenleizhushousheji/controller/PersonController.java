package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.PersonService;
import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityMember;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Room;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/person")
@CrossOrigin
public class PersonController {

    @Autowired
    private PersonService personService;

    // 获取当前用户ID和角色校验
    private Long getUserId(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("请先登录");
        }
        return userId;
    }

    private void checkCommunityAdmin(HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (!"COMMUNITY_ADMIN".equals(role)) {
            throw new RuntimeException("无权访问");
        }
    }

    // --- 审核相关 ---

    @GetMapping("/audit/pending")
    public ResponseEntity<?> getPendingMembers(
            @RequestParam Long communityId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        checkCommunityAdmin(session);
        return ResponseEntity.ok(personService.getPendingMembers(communityId, keyword, page, size));
    }

    @PostMapping("/audit")
    public ResponseEntity<?> auditMember(@RequestBody Map<String, Object> body, HttpSession session) {
        checkCommunityAdmin(session);
        Long operatorId = getUserId(session);
        String operatorName = (String) session.getAttribute("username");
        
        Long memberId = Long.valueOf(body.get("memberId").toString());
        boolean approved = (Boolean) body.get("approved");
        String remark = (String) body.get("remark");
        Long roomId = body.get("roomId") != null ? Long.valueOf(body.get("roomId").toString()) : null;

        personService.auditMember(memberId, approved, remark, roomId, operatorId, operatorName);
        return ResponseEntity.ok(Map.of("success", true));
    }

    // --- 成员管理 ---

    @GetMapping("/members")
    public ResponseEntity<?> getMembers(
            @RequestParam Long communityId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        checkCommunityAdmin(session);
        return ResponseEntity.ok(personService.getMembers(communityId, keyword, status, roomId, page, size));
    }

    @PutMapping("/member")
    public ResponseEntity<?> updateMember(@RequestBody Map<String, Object> body, HttpSession session) {
        checkCommunityAdmin(session);
        Long operatorId = getUserId(session);
        String operatorName = (String) session.getAttribute("username");
        
        personService.updateMember(body, operatorId, operatorName);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/member/change-room")
    public ResponseEntity<?> changeRoom(@RequestBody Map<String, Object> body, HttpSession session) {
        checkCommunityAdmin(session);
        Long operatorId = getUserId(session);
        String operatorName = (String) session.getAttribute("username");
        
        Long memberId = Long.valueOf(body.get("memberId").toString());
        Long newRoomId = Long.valueOf(body.get("newRoomId").toString());
        
        personService.changeRoom(memberId, newRoomId, operatorId, operatorName);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/member/check-out")
    public ResponseEntity<?> checkOut(@RequestBody Map<String, Object> body, HttpSession session) {
        checkCommunityAdmin(session);
        Long operatorId = getUserId(session);
        String operatorName = (String) session.getAttribute("username");
        
        Long memberId = Long.valueOf(body.get("memberId").toString());
        
        personService.checkOut(memberId, operatorId, operatorName);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/member/freeze")
    public ResponseEntity<?> freezeMember(@RequestBody Map<String, Object> body, HttpSession session) {
        checkCommunityAdmin(session);
        Long operatorId = getUserId(session);
        String operatorName = (String) session.getAttribute("username");
        
        Long memberId = Long.valueOf(body.get("memberId").toString());
        boolean freeze = (Boolean) body.get("freeze");
        
        personService.freezeMember(memberId, freeze, operatorId, operatorName);
        return ResponseEntity.ok(Map.of("success", true));
    }
    
    // --- 房间相关 ---
    
    @GetMapping("/rooms")
    public List<Room> getRooms(@RequestParam Long communityId, @RequestParam(required = false) Integer status, HttpSession session) {
        checkCommunityAdmin(session);
        return personService.getRooms(communityId, status);
    }
    
    // 初始化房间（临时接口，方便测试）
    @PostMapping("/rooms/init")
    public ResponseEntity<?> initRooms(@RequestParam Long communityId, HttpSession session) {
        checkCommunityAdmin(session);
        personService.initRooms(communityId);
        return ResponseEntity.ok("初始化成功");
    }
}
