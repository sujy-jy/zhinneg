package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Activity;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Announcement;
import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityMember;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenProduct;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.repository.ActivityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.AnnouncementRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityMemberRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.DisposalPointRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GreenProductRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CommunityAdminService {

    @Autowired
    private GarbageRecordRepository garbageRecordRepository;

    @Autowired
    private VirtualWalletService virtualWalletService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private DisposalPointRepository disposalPointRepository;

    @Autowired
    private GreenProductRepository greenProductRepository;

    @Autowired
    private CommunityMemberRepository communityMemberRepository;

    // ==================== 成员管理 ====================

    /**
     * 获取社区成员列表（带用户信息）
     *
     * @param communityId 社区ID
     * @param page        页码
     * @param size        每页大小
     * @return 成员列表（包含用户信息）
     */
    public Page<Map<String, Object>> getCommunityMembers(Long communityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("applyTime").descending());
        Page<CommunityMember> memberPage = communityMemberRepository.findByCommunityId(communityId, pageable);

        return memberPage.map(member -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", member.getId());
            map.put("userId", member.getUserId());
            map.put("communityId", member.getCommunityId());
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
     * 获取待审核成员列表
     *
     * @param communityId 社区ID
     * @return 待审核成员列表
     */
    public List<Map<String, Object>> getPendingMembers(Long communityId) {
        List<CommunityMember> members = communityMemberRepository
                .findByCommunityIdAndStatusOrderByApplyTimeAsc(communityId, CommunityMember.STATUS_PENDING);

        return members.stream().map(member -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", member.getId());
            map.put("userId", member.getUserId());
            map.put("communityId", member.getCommunityId());
            map.put("status", member.getStatus());
            map.put("statusText", member.getStatusText());
            map.put("applyTime", member.getApplyTime());

            // 查询用户信息
            userRepository.findById(member.getUserId()).ifPresent(user -> {
                map.put("username", user.getUsername());
                map.put("phoneNumber", user.getPhoneNumber());
            });

            return map;
        }).collect(Collectors.toList());
    }

    /**
     * 审核成员申请
     *
     * @param memberId 成员记录ID
     * @param approved 是否通过
     * @param remark   审核备注
     */
    @Transactional
    public void auditMember(Long memberId, boolean approved, String remark) {
        CommunityMember member = communityMemberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("成员记录不存在"));

        if (member.getStatus() != CommunityMember.STATUS_PENDING) {
            throw new RuntimeException("该申请已审核");
        }

        member.setAuditTime(LocalDateTime.now());
        member.setAuditRemark(remark);

        if (approved) {
            member.setStatus(CommunityMember.STATUS_APPROVED);
            // 更新用户的 communityId
            User user = userRepository.findById(member.getUserId())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            user.setCommunityId(member.getCommunityId());
            userRepository.save(user);
        } else {
            member.setStatus(CommunityMember.STATUS_REJECTED);
        }

        communityMemberRepository.save(member);
    }

    /**
     * 移除社区成员
     *
     * @param communityId 社区ID
     * @param userId      用户ID
     */
    @Transactional
    public void removeMember(Long communityId, Long userId) {
        // 删除成员记录
        communityMemberRepository.deleteByUserIdAndCommunityId(userId, communityId);

        // 更新用户的 communityId 为 null
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && communityId.equals(user.getCommunityId())) {
            user.setCommunityId(null);
            userRepository.save(user);
        }
    }

    /**
     * 统计待审核成员数量
     *
     * @param communityId 社区ID
     * @return 待审核数量
     */
    public Long getPendingMemberCount(Long communityId) {
        return communityMemberRepository.countByCommunityIdAndStatus(communityId, CommunityMember.STATUS_PENDING);
    }

    /**
     * 用户申请加入社区
     *
     * @param userId      用户ID
     * @param communityId 社区ID
     */
    @Transactional
    public void applyJoinCommunity(Long userId, Long communityId) {
        // 检查是否已申请
        if (communityMemberRepository.existsByUserIdAndCommunityId(userId, communityId)) {
            throw new RuntimeException("您已申请加入该社区，请勿重复申请");
        }

        // 检查用户是否已加入其他社区
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        if (user.getCommunityId() != null) {
            throw new RuntimeException("您已加入其他社区，请先退出当前社区");
        }

        // 创建申请记录
        CommunityMember member = new CommunityMember(userId, communityId);
        communityMemberRepository.save(member);
    }

    /**
     * 根据用户ID和社区ID查询成员记录
     *
     * @param userId      用户ID
     * @param communityId 社区ID
     * @return 成员记录
     */
    public Optional<CommunityMember> findMemberByUserAndCommunity(Long userId, Long communityId) {
        return communityMemberRepository.findByUserIdAndCommunityId(userId, communityId);
    }

    /**
     * 查询用户的待审核申请
     *
     * @param userId 用户ID
     * @return 待审核成员记录
     */
    public Optional<CommunityMember> findPendingMemberByUserId(Long userId) {
        List<CommunityMember> members = communityMemberRepository.findByUserIdAndStatus(userId, CommunityMember.STATUS_PENDING);
        return members.isEmpty() ? Optional.empty() : Optional.of(members.get(0));
    }

    // ==================== 投放记录审核 ====================

    /**
     * 获取待审核的投放记录
     */
    public Page<GarbageRecord> getPendingRecords(Long communityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        return garbageRecordRepository.findByCommunityIdAndStatus(communityId, 0, pageable);
    }

    /**
     * 审核投放记录（支持修正）
     */
    @Transactional
    public void auditRecord(Long recordId, Long auditorId, boolean approved, String reason, String correctedCategory, String correctedName) {
        GarbageRecord record = garbageRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (record.getStatus() != 0) {
            throw new RuntimeException("该记录已审核");
        }

        record.setAuditTime(LocalDateTime.now());
        record.setAuditorId(auditorId);

        // 修正信息
        if (correctedCategory != null && !correctedCategory.isEmpty()) {
            record.setCategory(correctedCategory);
        }
        if (correctedName != null && !correctedName.isEmpty()) {
            record.setGarbageName(correctedName);
        }

        if (approved) {
            record.setStatus(1); // 通过
            // 发放积分：每次有效投放奖励 10 积分（示例规则）
            if (record.getUserId() != null) {
                try {
                    Long userId = Long.valueOf(record.getUserId());
                    virtualWalletService.addBalance(userId, 10);
                } catch (NumberFormatException e) {
                    // 忽略非数字ID（如 anonymous）
                }
            }
        } else {
            record.setStatus(2); // 拒绝
            record.setRejectReason(reason);
        }

        garbageRecordRepository.save(record);
    }

    /**
     * 审核投放记录（兼容旧方法）
     */
    @Transactional
    public void auditRecord(Long recordId, Long auditorId, boolean approved, String reason) {
        auditRecord(recordId, auditorId, approved, reason, null, null);
    }

    /**
     * 发布公告
     */
    public Announcement createAnnouncement(Long communityId, String title, String content, boolean isTop) {
        Announcement announcement = new Announcement(communityId, title, content, isTop);
        return announcementRepository.save(announcement);
    }

    /**
     * 获取社区公告
     */
    public Page<Announcement> getAnnouncements(Long communityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return announcementRepository.findByCommunityIdOrderByIsTopDescPublishTimeDesc(communityId, pageable);
    }

    /**
     * 发布活动
     */
    public Activity createActivity(Activity activity) {
        activity.setCreatedAt(LocalDateTime.now());
        if (activity.getStatus() == null) {
            activity.setStatus(0); // 默认报名中
        }
        return activityRepository.save(activity);
    }

    /**
     * 获取社区活动
     */
    public Page<Activity> getActivities(Long communityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startTime").descending());
        return activityRepository.findByCommunityIdOrderByStartTimeDesc(communityId, pageable);
    }

    // --- 积分商品管理 ---
    public GreenProduct createProduct(GreenProduct product) {
        product.setCreatedAt(LocalDateTime.now());
        return greenProductRepository.save(product);
    }

    public GreenProduct updateProduct(Long id, GreenProduct input) {
        GreenProduct product = greenProductRepository.findById(id).orElseThrow(() -> new RuntimeException("商品不存在"));
        product.setName(input.getName());
        product.setDescription(input.getDescription());
        product.setPrice(input.getPrice());
        product.setCarbonReduction(input.getCarbonReduction());
        product.setPointsRatio(input.getPointsRatio());
        product.setImageUrl(input.getImageUrl());
        return greenProductRepository.save(product);
    }

    public void deleteProduct(Long id) {
        greenProductRepository.deleteById(id);
    }

    public Page<GreenProduct> getProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return greenProductRepository.findAll(pageable);
    }

    // --- 设备管理 ---
    public DisposalPoint createDisposalPoint(DisposalPoint point) {
        point.setCreatedAt(LocalDateTime.now());
        return disposalPointRepository.save(point);
    }

    public DisposalPoint updateDisposalPoint(Long id, DisposalPoint input) {
        DisposalPoint point = disposalPointRepository.findById(id).orElseThrow(() -> new RuntimeException("设备不存在"));
        point.setPointName(input.getPointName());
        point.setAddress(input.getAddress());
        point.setOperatingHours(input.getOperatingHours());
        point.setLatitude(input.getLatitude());
        point.setLongitude(input.getLongitude());
        // communityId 一般不变，但也可以改
        return disposalPointRepository.save(point);
    }

    public void deleteDisposalPoint(Long id) {
        disposalPointRepository.deleteById(id);
    }

    public List<DisposalPoint> getDisposalPointsByCommunity(Long communityId) {
        return disposalPointRepository.findByCommunityId(communityId);
    }
}
