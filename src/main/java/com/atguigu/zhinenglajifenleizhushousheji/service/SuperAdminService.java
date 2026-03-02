package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityMember;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.OperationLog;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.config.AiProperties;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityMemberRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.OperationLogRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.atguigu.zhinenglajifenleizhushousheji.utils.PinyinUtil;

@Service
public class SuperAdminService {

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GarbageRecordRepository garbageRecordRepository;

    @Autowired
    private GarbageInfoRepository garbageInfoRepository;

    @Autowired
    private AiProperties aiProperties;

    @Autowired
    private CommunityMemberRepository communityMemberRepository;

    @Autowired
    private OperationLogRepository operationLogRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    // 智能模型选择配置
    private boolean autoModelSelection = true; // 默认启用智能模型选择

    /**
     * 获取所有社区（分页）
     */
    public Page<Community> getCommunities(String name, int page, int size) {
        System.out.println("[SuperAdminService] Fetching communities. Name filter: " + name + ", Page: " + page + ", Size: " + size);
        
        // 如果数据库没有任何社区，尝试初始化默认数据
        long count = communityRepository.count();
        System.out.println("[SuperAdminService] Current community count in DB: " + count);
        
        if (count == 0) {
            System.out.println("[SuperAdminService] DB is empty, initializing default communities...");
            initCommunityAdmins();
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Community> pageResult;
        if (name != null && !name.isEmpty()) {
            pageResult = communityRepository.findByCommunityNameContaining(name, pageable);
        } else {
            pageResult = communityRepository.findAll(pageable);
        }
        
        System.out.println("[SuperAdminService] Found communities in this page: " + pageResult.getNumberOfElements() + ", Total elements: " + pageResult.getTotalElements());
        
        // 填充管理员信息
        for (Community community : pageResult.getContent()) {
            List<User> admins = userRepository.findByCommunityIdAndRole(community.getId(), "COMMUNITY_ADMIN");
            if (!admins.isEmpty()) {
                User admin = admins.get(0);
                System.out.println("[SuperAdminService] Found admin for community " + community.getCommunityName() + ": " + admin.getUsername());
                community.setAdminUsername(admin.getUsername());
                community.setAdminPassword(admin.getPassword()); // 获取明文密码展示
            }
        }
        
        return pageResult;
    }

    /**
     * 创建或更新社区
     */
    @Transactional
    public void resetAllCommunityPasswordsToPlaintext() {
        System.out.println("[SuperAdminService] Resetting all community passwords to plaintext...");
        
        // 目标社区名称
        List<String> targetNames = List.of("铜锣湾", "海沙嘴", "碧水湾", "海景大厦", "绿城小区");
        
        for (String name : targetNames) {
            communityRepository.findByCommunityName(name).stream().findFirst().ifPresent(community -> {
                userRepository.findByCommunityIdAndRole(community.getId(), "COMMUNITY_ADMIN")
                    .forEach(admin -> {
                        String oldPwd = admin.getPassword();
                        // 统一重置为 123456 明文
                        admin.setPassword("123456");
                        userRepository.save(admin);
                        
                        recordOperationLog("解密密码回写", 
                            String.format("社区:%s, 账号:%s, 密码:%s -> 123456", 
                                name, admin.getUsername(), oldPwd));
                    });
            });
        }
    }

    @Transactional
    public Community saveCommunity(Community community) {
        System.out.println("[SuperAdminService] Saving community: " + community.getCommunityName());
        boolean isNew = community.getId() == null;
        
        // 1. 保存社区基本信息
        if (isNew) {
            community.setCreatedAt(LocalDateTime.now());
        }
        Community savedCommunity = communityRepository.save(community);
        
        // 2. 处理管理员账号同步
        if (community.getAdminUsername() != null && !community.getAdminUsername().isEmpty()) {
            String username = community.getAdminUsername();
            String password = community.getAdminPassword() != null ? community.getAdminPassword() : "123456";
            
            List<User> admins = userRepository.findByCommunityIdAndRole(savedCommunity.getId(), "COMMUNITY_ADMIN");
            User admin = admins.isEmpty() ? new User() : admins.get(0);
            
            String oldUsername = admin.getUsername();
            String oldPassword = admin.getPassword();

            admin.setUsername(username);
            admin.setPassword(password); // 明文存储
            admin.setRole("COMMUNITY_ADMIN");
            admin.setCommunityId(savedCommunity.getId());
            if (admin.getId() == null) {
                admin.setStatus(1);
                admin.setCreatedAt(LocalDateTime.now());
            }
            userRepository.save(admin);

            // 3. 记录操作日志
            recordOperationLog(isNew ? "新增社区" : "编辑社区", 
                String.format("社区:%s, 账号:%s->%s, 密码:%s->%s", 
                    savedCommunity.getCommunityName(), 
                    oldUsername, username, 
                    oldPassword, password));
        }
        
        return savedCommunity;
    }

    private void recordOperationLog(String operation, String content) {
        OperationLog log = new OperationLog();
        log.setModule("社区管理");
        log.setOperation(operation);
        log.setContent(content);
        // 模拟当前操作人为超级管理员
        log.setUsername("super_admin");
        operationLogRepository.save(log);
    }

    private String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 批量初始化特定社区管理员
     */
    public Map<String, String> initCommunityAdmins() {
        String[] communities = {"铜锣湾", "海沙嘴", "碧水湾", "海景大厦", "绿城小区"};
        Map<String, String> results = new HashMap<>();
        
        for (int i = 0; i < communities.length; i++) {
            String name = communities[i];
            List<Community> existing = communityRepository.findByCommunityName(name);
            Community community;
            if (existing.isEmpty()) {
                community = new Community();
                community.setCommunityName(name);
                community.setAddress(name + " 1号"); 
                community.setManagerName("负责人" + (i + 1));
                community.setManagerPhone("1380013800" + (i + 1));
                community.setMaxHouseholds(1000);
                community.setCreatedAt(LocalDateTime.now());
                community.setStatus("已入住");
                community = communityRepository.save(community);
            } else {
                community = existing.get(0);
                // 补全可能缺失的信息
                if (community.getManagerName() == null) {
                    community.setManagerName("负责人" + (i + 1));
                    community.setManagerPhone("1380013800" + (i + 1));
                    community.setStatus("已入住");
                    communityRepository.save(community);
                }
            }
            
            String pinyin = PinyinUtil.toPinyin(name);
            String username = "cm_" + pinyin;
            
            if (!userRepository.existsByUsername(username)) {
                String rawPwd = "123456"; // 固定密码方便测试
                User admin = new User();
                admin.setUsername(username);
                admin.setPassword(rawPwd); // 明文存储
                admin.setRole("COMMUNITY_ADMIN");
                admin.setCommunityId(community.getId());
                admin.setStatus(1);
                admin.setCreatedAt(LocalDateTime.now());
                userRepository.save(admin);
                results.put(name, "Created: " + username + " / " + rawPwd);
            } else {
                // 如果用户存在，重置密码为 123456 方便测试
                User admin = userRepository.findByUsername(username).orElse(null);
                if (admin != null) {
                    admin.setPassword("123456"); // 明文存储
                    admin.setCommunityId(community.getId()); // 确保关联正确
                    userRepository.save(admin);
                    results.put(name, "Reset: " + username + " / 123456");
                }
            }
        }
        return results;
    }

    /**
     * 分配社区管理员
     */
    public User assignCommunityAdmin(Long communityId, String username, String password, String phone) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // 使用明文密码
        user.setPhoneNumber(phone);
        user.setRole("COMMUNITY_ADMIN");
        user.setCommunityId(communityId);
        user.setCreatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }

    /**
     * 获取垃圾分类标准列表
     */
    public Page<GarbageInfo> getGarbageStandards(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return garbageInfoRepository.findAll(pageable);
    }

    /**
     * 保存垃圾分类标准
     */
    public GarbageInfo saveGarbageStandard(GarbageInfo info) {
        return garbageInfoRepository.save(info);
    }

    /**
     * 删除垃圾分类标准
     */
    public void deleteGarbageStandard(Long id) {
        garbageInfoRepository.deleteById(id);
    }

    /**
     * 获取全局统计数据
     */
    public Map<String, Object> getGlobalStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 1. 入住社区数 (统计所有社区，忽略状态)
        stats.put("occupiedCommunities", communityRepository.count());
        
        // 2. 注册用户 (统计所有用户，忽略状态)
        stats.put("registeredUsers", userRepository.count());
        
        // 3. 累计减碳
        Double totalCarbon = garbageRecordRepository.sumTotalCarbonReduction();
        stats.put("totalCarbonReduction", totalCarbon != null ? Double.valueOf(String.format("%.2f", totalCarbon)) : 0.00);
        
        // 4. 投放记录 (统计所有记录，忽略状态)
        stats.put("completedRecords", garbageRecordRepository.count());
        
        // 兼容旧字段
        stats.put("totalCommunities", communityRepository.count());
        stats.put("totalUsers", userRepository.count());
        
        return stats;
    }

    /**
     * 获取投放记录图表数据
     */
    public Map<String, Object> getGarbageRecordChartData(String type) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(30); // 默认取最近30天
        
        // 统计所有状态的记录
        List<Object[]> data = garbageRecordRepository.countDailyAll(start);
        
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        
        for (Object[] row : data) {
            dates.add(row[0].toString());
            counts.add((Long) row[1]);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("counts", counts);
        return result;
    }

    /**
     * 重置用户密码（随机8位）
     */
    public String resetPassword(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        String newPassword = generateRandomPassword(8);
        user.setPassword(passwordEncoder.encode(newPassword));
        // 强制修改标记可在此添加
        userRepository.save(user);
        return newPassword;
    }

    /**
     * 更新用户状态
     */
    public void updateUserStatus(Long userId, Integer status) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setStatus(status);
        userRepository.save(user);
    }

    /**
     * 解绑社区
     */
    public void unbindCommunity(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setCommunityId(null);
        userRepository.save(user);
    }

    /**
     * 获取AI模型配置
     */
    public Map<String, Object> getAiConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("confidenceThreshold", aiProperties.getImage().getConfidenceThreshold());
        config.put("maxResults", aiProperties.getImage().getMaxResults());
        config.put("autoModelSelection", autoModelSelection);
        config.put("embeddingModel", aiProperties.getEmbedding().getModel());
        config.put("vectorDim", aiProperties.getEmbedding().getVectorDim());
        return config;
    }

    /**
     * 更新AI模型配置
     */
    public void updateAiConfig(Double threshold, Integer maxResults, Boolean autoModelSelection) {
        if (threshold != null) {
            aiProperties.getImage().setConfidenceThreshold(threshold);
        }
        if (maxResults != null) {
            aiProperties.getImage().setMaxResults(maxResults);
        }
        if (autoModelSelection != null) {
            this.autoModelSelection = autoModelSelection;
        }
    }

    /**
     * 获取自动模型选择状态
     */
    public boolean getAutoModelSelection() {
        return this.autoModelSelection;
    }

    /**
     * 设置自动模型选择状态
     */
    public void setAutoModelSelection(boolean enabled) {
        this.autoModelSelection = enabled;
    }

    /**
     * 智能模型选择逻辑
     * 根据场景自动选择合适的模型
     */
    public String selectModelForScene(String sceneType) {
        // 这里实现智能模型选择逻辑
        // 实际项目中可以根据更复杂的场景分析来选择模型
        if (autoModelSelection) {
            switch (sceneType) {
                case "text_heavy":
                    return "vision-ocr-general"; // 包含文字的场景
                case "multiple_objects":
                    return "vision-object-detection"; // 多个物体的场景
                case "complex_scene":
                    return "vision-scene-understanding"; // 复杂场景
                default:
                    return "vision-general"; // 默认使用通用模型
            }
        } else {
            return aiProperties.getImage().getModel(); // 手动选择的模型
        }
    }

    /**
     * 获取热力图数据（区域社区分布）
     */
    public Map<String, Object> getHeatmapData() {
        Map<String, Object> heatmapData = new HashMap<>();
        
        // 获取所有社区
        List<Community> communities = communityRepository.findAll();
        
        // 按区域统计社区数量
        Map<Long, Integer> regionStats = new HashMap<>();
        for (Community community : communities) {
            if (community.getRegionId() != null) {
                regionStats.put(community.getRegionId(), regionStats.getOrDefault(community.getRegionId(), 0) + 1);
            }
        }
        
        heatmapData.put("regionStats", regionStats);
        heatmapData.put("totalCommunities", communities.size());

        return heatmapData;
    }

    // ==================== 社区成员统计 ====================

    /**
     * 获取指定社区的成员列表（带用户信息）
     *
     * @param communityId 社区ID
     * @param page        页码
     * @param size        每页大小
     * @return 成员分页列表
     */
    public Page<Map<String, Object>> getCommunityMembers(Long communityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CommunityMember> memberPage = communityMemberRepository.findByCommunityId(communityId, pageable);

        return memberPage.map(member -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", member.getId());
            map.put("userId", member.getUserId());
            map.put("status", member.getStatus());
            map.put("statusText", member.getStatusText());
            map.put("applyTime", member.getApplyTime());
            map.put("auditTime", member.getAuditTime());
            map.put("auditRemark", member.getAuditRemark());

            // 查询用户信息
            userRepository.findById(member.getUserId()).ifPresent(user -> {
                map.put("username", user.getUsername());
                map.put("phoneNumber", user.getPhoneNumber());
            });

            return map;
        });
    }

    /**
     * 获取所有社区的成员统计
     *
     * @return 各社区的成员统计列表
     */
    public List<Map<String, Object>> getAllCommunityMemberStats() {
        List<Community> communities = communityRepository.findAll();
        List<Map<String, Object>> statsList = new ArrayList<>();

        for (Community community : communities) {
            Map<String, Object> stats = new HashMap<>();
            stats.put("communityId", community.getId());
            stats.put("communityName", community.getCommunityName());
            stats.put("address", community.getAddress());

            // 统计各状态的成员数量
            long totalMembers = communityMemberRepository.countByCommunityId(community.getId());
            long pendingCount = communityMemberRepository.countByCommunityIdAndStatus(
                    community.getId(), CommunityMember.STATUS_PENDING);
            long approvedCount = communityMemberRepository.countByCommunityIdAndStatus(
                    community.getId(), CommunityMember.STATUS_APPROVED);
            long rejectedCount = communityMemberRepository.countByCommunityIdAndStatus(
                    community.getId(), CommunityMember.STATUS_REJECTED);

            stats.put("totalMembers", totalMembers);
            stats.put("pendingCount", pendingCount);
            stats.put("approvedCount", approvedCount);
            stats.put("rejectedCount", rejectedCount);

            statsList.add(stats);
        }

        return statsList;
    }
}
