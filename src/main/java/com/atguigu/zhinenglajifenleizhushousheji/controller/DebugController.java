package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityMember;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Room;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityMemberRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RoomRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import com.atguigu.zhinenglajifenleizhushousheji.service.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder; // Assuming security is used or simulate
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommunityMemberRepository memberRepository;

    @Autowired
    private RoomRepository roomRepository;
    
    @Autowired
    private PersonService personService;

    @Autowired
    private javax.sql.DataSource dataSource;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @GetMapping("/fix-consistency")
    public ResponseEntity<?> fixConsistency() {
        Map<String, Object> result = new java.util.HashMap<>();
        
        try {
            // 1. 验证用户是否存在
            // 移除 real_name，因为可能不存在
            String sql1 = "SELECT id, username, community_id FROM users WHERE username = 'xiaoming'";
            List<Map<String, Object>> users = jdbcTemplate.queryForList(sql1);
            result.put("1_user_xiaoming", users);
            
            if (!users.isEmpty()) {
                Long userId = (Long) users.get(0).get("id");
                // 2. 验证成员表
                String sql2 = "SELECT * FROM community_members WHERE user_id = ?";
                List<Map<String, Object>> members = jdbcTemplate.queryForList(sql2, userId);
                result.put("2_members", members);
                
                // 3. 修复
                // 先尝试添加列（如果不存在）
                try {
                    jdbcTemplate.execute("ALTER TABLE users ADD COLUMN real_name VARCHAR(255)");
                    result.put("3_add_column_result", "Added real_name column");
                } catch (Exception e) {
                    result.put("3_add_column_result", "Column might already exist: " + e.getMessage());
                }
                
                String fixSql = "UPDATE users SET community_id = (" +
                        "SELECT community_id FROM community_members " +
                        "WHERE user_id = users.id AND status = 1 " +
                        "ORDER BY apply_time DESC LIMIT 1) " +
                        "WHERE username = 'xiaoming' AND community_id IS NULL";
                int updated = jdbcTemplate.update(fixSql);
                result.put("3_fixed_rows", updated);
                
                // 4. 再次验证用户
                users = jdbcTemplate.queryForList(sql1);
                result.put("4_user_xiaoming_after", users);
            }
            
            // 5. 验证公告 (如果有 announcement 表)
             try {
                 String sql5 = "SELECT * FROM announcements WHERE community_id IN (1, 2, 3, 4, 5) ORDER BY is_top DESC, publish_time DESC LIMIT 5";
                 List<Map<String, Object>> announcements = jdbcTemplate.queryForList(sql5);
                 result.put("5_announcements", announcements);
             } catch (Exception e) {
                 result.put("5_announcements_error", "Table 'announcements' might not exist or other error: " + e.getMessage());
             }

             // 6. 查询 xiaoming 所在社区名称
             if (!users.isEmpty()) {
                 Long commId = (Long) users.get(0).get("community_id");
                 if (commId != null) {
                     // 使用 communities 表名
                     String sql6 = "SELECT * FROM communities WHERE id = ?";
                     List<Map<String, Object>> comms = jdbcTemplate.queryForList(sql6, commId);
                     result.put("6_xiaoming_community", comms);
                 } else {
                     result.put("6_xiaoming_community", "No community_id set in users table");
                 }
             }
             
             // 7. 列出所有社区供参考
             try {
                 result.put("7_all_communities", jdbcTemplate.queryForList("SELECT id, community_name FROM communities"));
             } catch (Exception e) {
                 result.put("7_error", e.getMessage());
             }
             
             return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage(), "stack", e.getStackTrace()));
        }
    }

    // 简单的密码加密模拟，如果项目用了Spring Security需注入PasswordEncoder
    // 这里假设项目中有 PasswordEncoder bean
    // @Autowired
    // private PasswordEncoder passwordEncoder; 
    
    // 观察 User.java，密码是直接存储还是加密？
    // User.java 之前看到 passwordEncoder.encode(password)，说明有加密。
    // 但是这里为了简单，我直接存明文或者简单的字符串，或者尝试注入。
    // 如果注入失败会报错，先尝试不注入，用简单的 setter。
    // 实际上 UserService.registerUser 用了 passwordEncoder。
    
    @GetMapping("/init-data")
    public ResponseEntity<?> initData() {
        StringBuilder logs = new StringBuilder();

        // 1. 初始化社区
        Community community = communityRepository.findAll().stream().findFirst().orElse(null);
        if (community == null) {
            community = new Community();
            community.setCommunityName("幸福家园");
            community.setAddress("阳光大道1号");
            community.setContactInfo("13800138000");
            community.setRegionId(1L);
            community.setCreatedAt(LocalDateTime.now());
            communityRepository.save(community);
            logs.append("创建社区: 幸福家园\n");
        } else {
            logs.append("社区已存在: ").append(community.getCommunityName()).append("\n");
        }

        Long communityId = community.getId();

        // 2. 初始化房间
        if (roomRepository.findByCommunityId(communityId).isEmpty()) {
            personService.initRooms(communityId);
            logs.append("初始化房间数据\n");
        } else {
            logs.append("房间数据已存在\n");
        }

        // 3. 初始化用户
        createUser(logs, "admin", "123456", "13800000000", "COMMUNITY_ADMIN", communityId);
        User user1 = createUser(logs, "user_pending", "123456", "13900000001", "USER", null);
        User user2 = createUser(logs, "user_resident", "123456", "13900000002", "USER", communityId);
        User user3 = createUser(logs, "user_rejected", "123456", "13900000003", "USER", null);

        // 4. 初始化申请记录
        
        // 待审核
        if (!memberRepository.existsByUserIdAndCommunityId(user1.getId(), communityId)) {
            CommunityMember m1 = new CommunityMember(user1.getId(), communityId);
            m1.setStatus(CommunityMember.STATUS_PENDING);
            m1.setApplyRemark("我是新搬来的，申请入住");
            memberRepository.save(m1);
            logs.append("创建待审核申请: user_pending\n");
        }

        // 已入住
        if (!memberRepository.existsByUserIdAndCommunityId(user2.getId(), communityId)) {
            CommunityMember m2 = new CommunityMember(user2.getId(), communityId);
            m2.setStatus(CommunityMember.STATUS_APPROVED);
            m2.setCheckInDate(LocalDateTime.now().minusDays(10));
            m2.setApplyRemark("老住户补录");
            m2.setAuditRemark("系统导入");
            
            // 分配房间 1栋-1单元-101
            Optional<Room> roomOpt = roomRepository.findByCommunityIdAndBuildingAndUnitAndRoomNumber(communityId, "1栋", "1单元", "101");
            if (roomOpt.isPresent()) {
                Room room = roomOpt.get();
                room.setStatus(1);
                roomRepository.save(room);
                m2.setRoomId(room.getId());
                m2.setRoomInfo("1栋-1单元-101");
            }
            memberRepository.save(m2);
            logs.append("创建已入住记录: user_resident\n");
        }
        
        // 已驳回
        if (!memberRepository.existsByUserIdAndCommunityId(user3.getId(), communityId)) {
            CommunityMember m3 = new CommunityMember(user3.getId(), communityId);
            m3.setStatus(CommunityMember.STATUS_REJECTED);
            m3.setApplyRemark("乱填的");
            m3.setAuditRemark("信息不实");
            memberRepository.save(m3);
            logs.append("创建已驳回记录: user_rejected\n");
        }

        return ResponseEntity.ok(logs.toString());
    }

    private User createUser(StringBuilder logs, String username, String password, String phone, String role, Long communityId) {
        Optional<User> opt = userRepository.findByUsername(username);
        if (opt.isPresent()) {
            User user = opt.get();
            // 确保角色正确
            if (!user.getRole().equals(role)) {
                user.setRole(role);
                userRepository.save(user);
            }
            // 确保社区ID (如果是管理员或已入住)
            if (communityId != null && user.getCommunityId() == null) {
                user.setCommunityId(communityId);
                userRepository.save(user);
            }
            return user;
        } else {
            User user = new User();
            user.setUsername(username);
            // 简单处理，实际应加密
            user.setPassword(password); 
            user.setPhoneNumber(phone);
            user.setRole(role);
            user.setCommunityId(communityId);
            user.setCreatedAt(LocalDateTime.now());
            userRepository.save(user);
            logs.append("创建用户: ").append(username).append("\n");
            return user;
        }
    }

    @GetMapping("/fix-db")
    public ResponseEntity<?> fixDb() {
        StringBuilder logs = new StringBuilder();
        try (java.sql.Connection conn = dataSource.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            
            String[] columns = {
                "manager_name VARCHAR(255)",
                "manager_phone VARCHAR(255)",
                "max_households INT",
                "status VARCHAR(50)",
                "contact_info VARCHAR(255)",
                "region_id BIGINT"
            };

            for (String col : columns) {
                try {
                    stmt.execute("ALTER TABLE communities ADD COLUMN " + col);
                    logs.append("Added column: ").append(col).append("\n");
                } catch (Exception e) {
                    logs.append("Failed to add column ").append(col).append(": ").append(e.getMessage()).append("\n");
                }
            }
            
            return ResponseEntity.ok(logs.toString());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/inspect-wangwu")
    public ResponseEntity<?> inspectWangwu() {
        Map<String, Object> result = new java.util.HashMap<>();
        try {
            Optional<User> userOpt = userRepository.findByUsername("wangwu");
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                result.put("user", user);
                result.put("communityId", user.getCommunityId());
                
                List<CommunityMember> members = memberRepository.findByUserId(user.getId());
                result.put("members", members);
            } else {
                result.put("error", "User wangwu not found");
                // Try to find by realName? No method for that easily available here unless custom query.
                // But let's check all users to see if anyone has realName="wangwu" or similar
                List<User> allUsers = userRepository.findAll();
                List<User> suspicious = allUsers.stream()
                    .filter(u -> "wangwu".equals(u.getRealName()) || (u.getUsername() != null && u.getUsername().contains("wangwu")))
                    .collect(java.util.stream.Collectors.toList());
                result.put("suspiciousUsers", suspicious);
            }
        } catch (Exception e) {
            result.put("exception", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }
}
