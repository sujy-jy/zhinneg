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
import com.atguigu.zhinenglajifenleizhushousheji.entity.ActivitySignup;
import com.atguigu.zhinenglajifenleizhushousheji.repository.ActivitySignupRepository;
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

    @Autowired
    private ActivitySignupRepository activitySignupRepository;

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
     * @param adminCommunityId 管理员所属社区ID
     */
    @Transactional
    public void auditMember(Long memberId, boolean approved, String remark, Long adminCommunityId) {
        CommunityMember member = communityMemberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("成员记录不存在"));

        if (!member.getCommunityId().equals(adminCommunityId)) {
            throw new RuntimeException("无权审核其他社区的成员");
        }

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
     * @param remark      申请备注
     */
    @Transactional
    public void applyJoinCommunity(Long userId, Long communityId, String remark) {
        // 1. 检查是否存在任何状态的申请记录（包括待审核、已通过、已拒绝）
        Optional<CommunityMember> existingMemberOpt = communityMemberRepository.findByUserIdAndCommunityId(userId, communityId);
        
        if (existingMemberOpt.isPresent()) {
            CommunityMember member = existingMemberOpt.get();
            // 如果是待审核或已通过，不允许重复申请
            if (member.getStatus() == CommunityMember.STATUS_PENDING) {
                throw new RuntimeException("您已申请加入该社区，请勿重复申请");
            }
            if (member.getStatus() == CommunityMember.STATUS_APPROVED) {
                throw new RuntimeException("您已是该社区成员，请勿重复申请");
            }
            // 如果是已拒绝 (STATUS_REJECTED)，允许重新申请 -> 更新状态为待审核
            if (member.getStatus() == CommunityMember.STATUS_REJECTED) {
                member.setStatus(CommunityMember.STATUS_PENDING);
                member.setApplyRemark(remark);
                member.setApplyTime(LocalDateTime.now());
                member.setAuditRemark(null); // 清空之前的审核备注
                communityMemberRepository.save(member);
                return;
            }
        }

        // 检查用户是否已加入其他社区
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        if (user.getCommunityId() != null) {
            throw new RuntimeException("您已加入其他社区，请先退出当前社区");
        }

        // 创建新的申请记录
        CommunityMember member = new CommunityMember(userId, communityId);
        member.setApplyRemark(remark);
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

    /**
     * 查询用户已通过审核的成员记录
     *
     * @param userId 用户ID
     * @return 已通过成员记录
     */
    public Optional<CommunityMember> findApprovedMemberByUserId(Long userId) {
        List<CommunityMember> members = communityMemberRepository.findByUserIdAndStatus(userId, CommunityMember.STATUS_APPROVED);
        return members.isEmpty() ? Optional.empty() : Optional.of(members.get(0));
    }

    /**
     * 查询用户的所有申请记录（用于排查状态）
     */
    public Optional<CommunityMember> findAnyMemberByUserId(Long userId) {
        // 获取所有记录，按申请时间倒序，取第一条
        List<CommunityMember> members = communityMemberRepository.findByUserId(userId);
        if (members.isEmpty()) {
            return Optional.empty();
        }
        // 简单排序，或者依赖数据库排序如果 Repository 支持
        // 这里假设列表顺序不确定，手动排序
        members.sort((a, b) -> {
            if (b.getApplyTime() == null) return -1;
            if (a.getApplyTime() == null) return 1;
            return b.getApplyTime().compareTo(a.getApplyTime());
        });
        return Optional.of(members.get(0));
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

    public void deleteAnnouncement(Long communityId, Long announcementId) {
        Optional<Announcement> opt = announcementRepository.findById(announcementId);
        if (!opt.isPresent()) {
            throw new RuntimeException("公告不存在");
        }
        Announcement announcement = opt.get();
        if (!announcement.getCommunityId().equals(communityId)) {
            throw new RuntimeException("无权限删除该公告");
        }
        announcementRepository.deleteById(announcementId);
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

    public void deleteActivity(Long communityId, Long activityId) {
        Optional<Activity> opt = activityRepository.findById(activityId);
        if (!opt.isPresent()) {
            throw new RuntimeException("活动不存在");
        }
        Activity activity = opt.get();
        if (!activity.getCommunityId().equals(communityId)) {
            throw new RuntimeException("无权限删除该活动");
        }
        activityRepository.deleteById(activityId);
    }

    /**
     * 更新活动
     */
    public Activity updateActivity(Long communityId, Long activityId, Activity input) {
        Optional<Activity> opt = activityRepository.findById(activityId);
        if (!opt.isPresent()) {
            throw new RuntimeException("活动不存在");
        }
        Activity activity = opt.get();
        if (!activity.getCommunityId().equals(communityId)) {
            throw new RuntimeException("无权限修改该活动");
        }
        activity.setTitle(input.getTitle());
        activity.setDescription(input.getDescription());
        activity.setLocation(input.getLocation());
        activity.setStartTime(input.getStartTime());
        activity.setEndTime(input.getEndTime());
        activity.setMaxParticipants(input.getMaxParticipants());
        activity.setRewardPoints(input.getRewardPoints());
        // status 可以在这里更新，也可以单独接口
        if (input.getStatus() != null) {
            activity.setStatus(input.getStatus());
        }
        return activityRepository.save(activity);
    }

    /**
     * 获取待审核的活动打卡
     */
    public List<Map<String, Object>> getPendingActivityCheckIns(Long communityId) {
        // 1. 获取该社区的所有活动
        List<Activity> activities = activityRepository.findByCommunityIdOrderByStartTimeDesc(communityId, PageRequest.of(0, 1000)).getContent();
        List<Long> activityIds = activities.stream().map(Activity::getId).collect(Collectors.toList());
        
        // 2. 获取所有状态为1（已签到待审核）的报名记录
        List<ActivitySignup> signups = activitySignupRepository.findAll(); // 简单起见，后续优化Repository查询
        
        return signups.stream()
                .filter(s -> activityIds.contains(s.getActivityId()) && s.getStatus() == 1)
                .map(s -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", s.getId());
                    map.put("activityId", s.getActivityId());
                    map.put("userId", s.getUserId());
                    map.put("checkInTime", s.getCheckInTime());
                    map.put("checkInProof", s.getCheckInProof());
                    
                    // 补充活动信息
                    activities.stream().filter(a -> a.getId().equals(s.getActivityId())).findFirst().ifPresent(a -> {
                        map.put("activityTitle", a.getTitle());
                        map.put("rewardPoints", a.getRewardPoints());
                    });
                    
                    // 补充用户信息
                    userRepository.findById(s.getUserId()).ifPresent(u -> {
                        map.put("username", u.getUsername());
                    });
                    
                    return map;
                })
                .collect(Collectors.toList());
    }

    /**
     * 审核活动打卡
     */
    @Transactional
    public void auditActivityCheckIn(Long signupId, boolean approved, String rejectReason) {
        ActivitySignup signup = activitySignupRepository.findById(signupId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        if (signup.getStatus() != 1) {
            throw new RuntimeException("该记录无需审核");
        }

        if (approved) {
            signup.setStatus(2); // 已通过
            // 发放奖励
            Activity activity = activityRepository.findById(signup.getActivityId()).orElseThrow();
            if (activity.getRewardPoints() != null && activity.getRewardPoints() > 0) {
                virtualWalletService.addBalance(signup.getUserId(), activity.getRewardPoints());
            }
        } else {
            signup.setStatus(3); // 已拒绝
            // 可以记录拒绝原因，暂无字段
        }
        activitySignupRepository.save(signup);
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

    @Transactional
    public void clearActivitiesAndAnnouncements() {
        activityRepository.deleteAll();
        announcementRepository.deleteAll();
    }
}
