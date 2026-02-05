package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Activity;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Announcement;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenProduct;
import com.atguigu.zhinenglajifenleizhushousheji.repository.ActivityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.AnnouncementRepository;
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
import java.util.List;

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
