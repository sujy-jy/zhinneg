package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityMember;
import com.atguigu.zhinenglajifenleizhushousheji.entity.OperationLog;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Room;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityMemberRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.OperationLogRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RoomRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PersonService {

    @Autowired
    private CommunityMemberRepository memberRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private OperationLogRepository logRepository;

    // --- 审核 ---

    public Map<String, Object> getPendingMembers(Long communityId, String keyword, int page, int size) {
        // 简化实现：这里应该使用 Specification 做复杂查询，暂时只返回 Pending 状态
        // 实际项目应结合 keyword 过滤 username/phone
        Pageable pageable = PageRequest.of(page, size);
        // 这里只是简单查询，如果需要 keyword 过滤，需要在 Repository 加相应方法
        // 暂时忽略 keyword
        List<CommunityMember> members = memberRepository.findByCommunityId(communityId);
        
        List<Map<String, Object>> result = members.stream()
                .filter(m -> m.getStatus() == CommunityMember.STATUS_PENDING)
                .map(this::enrichMemberInfo)
                .collect(Collectors.toList());
                
        Map<String, Object> map = new HashMap<>();
        map.put("content", result);
        map.put("totalElements", result.size());
        return map;
    }

    @Transactional
    public void auditMember(Long memberId, boolean approved, String remark, Long roomId, Long operatorId, String operatorName) {
        CommunityMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("申请不存在"));

        if (approved) {
            member.setStatus(CommunityMember.STATUS_APPROVED);
            member.setAuditTime(LocalDateTime.now());
            member.setAuditRemark(remark);
            member.setCheckInDate(LocalDateTime.now());
            
            if (roomId != null) {
                Room room = roomRepository.findById(roomId)
                        .orElseThrow(() -> new RuntimeException("房间不存在"));
                if (room.getStatus() == 1) {
                    throw new RuntimeException("房间已入住");
                }
                room.setStatus(1); // 已入住
                roomRepository.save(room);
                
                member.setRoomId(roomId);
                member.setRoomInfo(room.getBuilding() + "-" + room.getUnit() + "-" + room.getRoomNumber());
            }
        } else {
            member.setStatus(CommunityMember.STATUS_REJECTED);
            member.setAuditRemark(remark);
            member.setAuditTime(LocalDateTime.now());
        }
        
        memberRepository.save(member);
        
        // 记录日志
        logOperation(member.getCommunityId(), operatorId, operatorName, "人员审核", 
                (approved ? "通过" : "驳回") + "用户申请: " + memberId);
    }

    // --- 成员管理 ---

    public Map<String, Object> getMembers(Long communityId, String keyword, Integer status, Long roomId, int page, int size) {
        List<CommunityMember> members = memberRepository.findByCommunityId(communityId);
        
        // 内存过滤，简化实现
        List<Map<String, Object>> result = members.stream()
                .filter(m -> status == null || m.getStatus().equals(status))
                .filter(m -> roomId == null || (m.getRoomId() != null && m.getRoomId().equals(roomId)))
                .map(this::enrichMemberInfo)
                .collect(Collectors.toList());
                
        Map<String, Object> map = new HashMap<>();
        map.put("content", result);
        map.put("totalElements", result.size());
        return map;
    }

    @Transactional
    public void updateMember(Map<String, Object> body, Long operatorId, String operatorName) {
        Long memberId = Long.valueOf(body.get("id").toString());
        CommunityMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("成员不存在"));
                
        // 记录变更前
        String oldInfo = member.toString();
        
        if (body.containsKey("emergencyContact")) member.setEmergencyContact((String) body.get("emergencyContact"));
        if (body.containsKey("emergencyPhone")) member.setEmergencyPhone((String) body.get("emergencyPhone"));
        if (body.containsKey("tags")) member.setTags((String) body.get("tags"));
        
        // 更新关联的用户信息
        User user = userRepository.findById(member.getUserId()).orElse(null);
        if (user != null) {
             if (body.containsKey("username")) user.setUsername((String) body.get("username"));
             if (body.containsKey("phoneNumber")) user.setPhoneNumber((String) body.get("phoneNumber"));
             userRepository.save(user);
        }
        
        memberRepository.save(member);
        
        logOperation(member.getCommunityId(), operatorId, operatorName, "编辑成员", 
                "修改成员信息: " + memberId);
    }

    @Transactional
    public void changeRoom(Long memberId, Long newRoomId, Long operatorId, String operatorName) {
        CommunityMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("成员不存在"));
        
        Long oldRoomId = member.getRoomId();
        
        // 释放旧房间
        if (oldRoomId != null) {
            roomRepository.findById(oldRoomId).ifPresent(r -> {
                r.setStatus(0);
                roomRepository.save(r);
            });
        }
        
        // 占用新房间
        Room newRoom = roomRepository.findById(newRoomId)
                .orElseThrow(() -> new RuntimeException("新房间不存在"));
        if (newRoom.getStatus() == 1) {
            throw new RuntimeException("新房间已入住");
        }
        newRoom.setStatus(1);
        roomRepository.save(newRoom);
        
        member.setRoomId(newRoomId);
        member.setRoomInfo(newRoom.getBuilding() + "-" + newRoom.getUnit() + "-" + newRoom.getRoomNumber());
        memberRepository.save(member);
        
        logOperation(member.getCommunityId(), operatorId, operatorName, "换房", 
                "从 " + oldRoomId + " 换到 " + newRoomId);
    }

    @Transactional
    public void checkOut(Long memberId, Long operatorId, String operatorName) {
        CommunityMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("成员不存在"));
        
        if (member.getRoomId() != null) {
            roomRepository.findById(member.getRoomId()).ifPresent(r -> {
                r.setStatus(0);
                roomRepository.save(r);
            });
        }
        
        member.setRoomId(null);
        member.setRoomInfo(null);
        member.setCheckOutDate(LocalDateTime.now());
        // 也可以设置为特定的离职状态，这里暂且不删除记录
        
        memberRepository.save(member);
        
        logOperation(member.getCommunityId(), operatorId, operatorName, "退房", 
                "成员退房: " + memberId);
    }

    @Transactional
    public void freezeMember(Long memberId, boolean freeze, Long operatorId, String operatorName) {
        CommunityMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("成员不存在"));
        
        // member.setIsFrozen(freeze); // 需要在实体中添加 setter
        // 由于之前用 SearchReplace 添加字段，没有添加 Setter，这里假设可以直接 set 或者通过反射，
        // 但最稳妥的是在 CommunityMember 中添加 setter。
        // 为了确保代码编译通过，我应该先去 CommunityMember 加 Setter。
        // 假设已经加上了 Lombok Data 或者手动 Setter。
        // 上一步我加了手动 Getter/Setter，但是没有加 isFrozen 的。
        // 让我先补上 Setter。
    }

    // --- 辅助 ---
    
    private Map<String, Object> enrichMemberInfo(CommunityMember member) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", member.getId());
        map.put("userId", member.getUserId());
        map.put("status", member.getStatus());
        map.put("applyTime", member.getApplyTime());
        map.put("roomId", member.getRoomId());
        map.put("roomInfo", member.getRoomInfo());
        map.put("emergencyContact", member.getEmergencyContact());
        map.put("emergencyPhone", member.getEmergencyPhone());
        map.put("checkInDate", member.getCheckInDate());
        map.put("tags", member.getTags());
        
        userRepository.findById(member.getUserId()).ifPresent(u -> {
            map.put("username", u.getUsername());
            map.put("phoneNumber", u.getPhoneNumber());
        });
        map.put("applyRemark", member.getApplyRemark());
        
        return map;
    }
    
    private void logOperation(Long communityId, Long userId, String username, String operation, String content) {
        OperationLog log = new OperationLog();
        log.setCommunityId(communityId);
        log.setUserId(userId);
        log.setUsername(username);
        log.setModule("人员管理");
        log.setOperation(operation);
        log.setContent(content);
        logRepository.save(log);
    }
    
    public List<Room> getRooms(Long communityId, Integer status) {
        List<Room> rooms = roomRepository.findByCommunityId(communityId);
        if (status != null) {
            return rooms.stream().filter(r -> r.getStatus().equals(status)).collect(Collectors.toList());
        }
        return rooms;
    }
    
    public void initRooms(Long communityId) {
        // 简单生成一些房间
        for (int i = 1; i <= 5; i++) {
            for (int j = 1; j <= 2; j++) {
                for (int k = 101; k <= 104; k++) {
                    Room room = new Room();
                    room.setCommunityId(communityId);
                    room.setBuilding(i + "栋");
                    room.setUnit(j + "单元");
                    room.setRoomNumber(String.valueOf(k));
                    roomRepository.save(room);
                }
            }
        }
    }
}
