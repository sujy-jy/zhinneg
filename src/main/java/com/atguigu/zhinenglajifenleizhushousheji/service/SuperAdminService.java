package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageInfo;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageInfoRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
        user.setPassword(password); // 实际应加密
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
        
        return stats;
    }
}
