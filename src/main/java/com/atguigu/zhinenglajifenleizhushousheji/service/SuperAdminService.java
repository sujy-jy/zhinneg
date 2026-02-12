package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityMember;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.config.AiProperties;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityMemberRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    // 智能模型选择配置
    private boolean autoModelSelection = true; // 默认启用智能模型选择

    /**
     * 获取所有社区（分页）
     */
    public Page<Community> getCommunities(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return communityRepository.findAll(pageable);
    }

    /**
     * 创建或更新社区
     */
    public Community saveCommunity(Community community) {
        if (community.getId() == null) {
            community.setCreatedAt(LocalDateTime.now());
        }
        return communityRepository.save(community);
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
        user.setPassword(passwordEncoder.encode(password)); // 密码加密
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
        
        // 社区总数
        stats.put("totalCommunities", communityRepository.count());
        
        // 用户总数
        stats.put("totalUsers", userRepository.count());
        
        // 投放记录总数
        stats.put("totalRecords", garbageRecordRepository.count());
        
        // 累计碳减排 (模拟聚合，实际应使用SUM查询)
        // stats.put("totalCarbonReduction", garbageRecordRepository.sumAllCarbonReduction()); 
        // 暂用记录数模拟
        stats.put("totalCarbonReduction", garbageRecordRepository.count() * 0.5); 
        
        // 按角色统计用户数量
        Map<String, Object> userStats = new HashMap<>();
        userStats.put("total", userRepository.count());
        // 这里可以添加更详细的角色统计
        stats.put("userStats", userStats);
        
        // 社区活跃度统计（模拟数据）
        Map<String, Object> communityStats = new HashMap<>();
        communityStats.put("activeCommunities", communityRepository.count() * 0.8); // 假设80%活跃
        communityStats.put("avgUsersPerCommunity", userRepository.count() / Math.max(1, communityRepository.count()));
        stats.put("communityStats", communityStats);
        
        return stats;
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
