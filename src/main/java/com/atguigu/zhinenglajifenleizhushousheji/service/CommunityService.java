package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Activity;
import com.atguigu.zhinenglajifenleizhushousheji.entity.ActivitySignup;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Announcement;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityStats;
import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.repository.ActivityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.ActivitySignupRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.AnnouncementRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CommunityStatsRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.CommunityVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

// 社区服务，处理社区信息、活动、公告等业务逻辑
@Service
public class CommunityService {
    
    private static final Logger log = LoggerFactory.getLogger(CommunityService.class);
    
    // 缓存键常量 - 社区列表缓存1小时
    private static final String COMMUNITY_LIST_CACHE_KEY = "community:list:all";
    private static final long COMMUNITY_LIST_CACHE_HOURS = 1;
    // 社区统计缓存5分钟
    private static final String COMMUNITY_STATS_CACHE_PREFIX = "community:stats:";
    private static final long COMMUNITY_STATS_CACHE_MINUTES = 5;
    
    @Autowired
    private CommunityRepository communityRepository;
    
    @Autowired
    private CommunityStatsRepository communityStatsRepository;
    
    @Autowired
    private GarbageRecordRepository garbageRecordRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private ActivitySignupRepository activitySignupRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 获取所有社区
    // 缓存1小时，减少数据库查询压力
    @SuppressWarnings("unchecked")
    public List<Community> getAllCommunities() {
        List<Community> cached = (List<Community>) redisTemplate.opsForValue().get(COMMUNITY_LIST_CACHE_KEY);
        if (cached != null) {
            log.debug("从缓存获取社区列表");
            return cached;
        }
        
        List<Community> communities = communityRepository.findAll();
        redisTemplate.opsForValue().set(COMMUNITY_LIST_CACHE_KEY, communities, COMMUNITY_LIST_CACHE_HOURS, TimeUnit.HOURS);
        log.debug("社区列表已缓存");
        return communities;
    }
    
    // 清除社区列表缓存
    // 社区数据更新后需要调用这个方法
    public void clearCommunityListCache() {
        redisTemplate.delete(COMMUNITY_LIST_CACHE_KEY);
        log.info("社区列表缓存已清除");
    }
    
    // 清除社区统计缓存
    // 社区统计数据更新后需要调用
    public void clearCommunityStatsCache(Long communityId) {
        String cacheKey = COMMUNITY_STATS_CACHE_PREFIX + communityId;
        redisTemplate.delete(cacheKey);
        log.debug("社区统计缓存已清除: {}", communityId);
    }
    
    // 获取社区信息和统计数据
    // 注意：如果有多个同名社区，使用第一个
    public CommunityVO getCommunityInfo(String communityName) {
        CommunityVO communityVO = new CommunityVO();
        
        try {
            // 获取社区信息
            List<Community> communityList = communityRepository.findByCommunityName(communityName);
            if (communityList.isEmpty()) {
                communityVO.setSuccess(false);
                communityVO.setErrorMsg("未找到指定社区信息");
                return communityVO;
            }
            
            // 如果有多个同名社区，使用第一个 - 这里是个临时方案，后续应该确保社区名称唯一
            Community community = communityList.get(0);
            communityVO.setSuccess(true);
            communityVO.setId(community.getId());
            communityVO.setCommunityName(community.getCommunityName());
            communityVO.setAddress(community.getAddress());
            communityVO.setContactInfo(community.getContactInfo());
            
            // 获取社区统计数据
            List<CommunityStats> communityStats = communityStatsRepository.findByCommunityId(community.getId());
            communityVO.setCommunityStats(communityStats);
            
            // 获取当前月份统计数据
            String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            Optional<CommunityStats> currentStatsOptional = communityStatsRepository.findByCommunityIdAndMonth(
                community.getId(), currentMonth);
            if (currentStatsOptional.isPresent()) {
                communityVO.setCurrentMonthStats(currentStatsOptional.get());
            } else {
                // 回退：按记录动态聚合当月统计
                // 这里是因为统计数据可能还没生成，需要实时计算
                java.time.LocalDate firstDay = java.time.LocalDate.parse(currentMonth + "-01");
                java.time.LocalDateTime start = firstDay.atStartOfDay();
                java.time.LocalDateTime end = firstDay.plusMonths(1).atStartOfDay();
                List<Object[]> rows = garbageRecordRepository.aggregateCurrentMonthForCommunity(community.getId(), start, end);
                if (rows != null && !rows.isEmpty()) {
                    Object[] r = rows.get(0);
                    CommunityStats cs = new CommunityStats();
                    cs.setCommunityId(community.getId());
                    cs.setMonth(currentMonth);
                    cs.setCarbonReduction(r[0] != null ? (Double) r[0] : 0.0);
                    cs.setWasteReduction(r[1] != null ? (Double) r[1] : 0.0);
                    // 参与率占位：活跃用户数 - 这里暂时用活跃用户数代替，后续需要优化计算方式
                    Double active = r[3] != null ? Double.valueOf(r[3].toString()) : 0.0;
                    cs.setParticipationRate(active);
                    cs.setClassificationAccuracy(null);
                    communityVO.setCurrentMonthStats(cs);
                }
            }

            // 历史统计为空时，按近6个月动态生成
            // 这里是为了前端展示需要，避免数据为空的情况
            if (communityStats == null || communityStats.isEmpty()) {
                java.time.LocalDate endDate = java.time.LocalDate.now().plusMonths(1).withDayOfMonth(1);
                java.time.LocalDate startDate = endDate.minusMonths(6);
                List<Object[]> monthRows = garbageRecordRepository.aggregateByCommunityAndMonthRange(
                        community.getId(), startDate.atStartOfDay(), endDate.atStartOfDay());
                List<CommunityStats> computed = new java.util.ArrayList<>();
                for (Object[] m : monthRows) {
                    CommunityStats cs = new CommunityStats();
                    cs.setCommunityId(community.getId());
                    cs.setMonth((String) m[0]);
                    cs.setCarbonReduction(m[1] != null ? (Double) m[1] : 0.0);
                    cs.setWasteReduction(m[2] != null ? (Double) m[2] : 0.0);
                    cs.setParticipationRate(m[3] != null ? Double.valueOf(m[3].toString()) : null);
                    cs.setClassificationAccuracy(null);
                    computed.add(cs);
                }
                communityVO.setCommunityStats(computed);
            }
            
        } catch (Exception e) {
            log.error("获取社区信息失败", e);
            communityVO.setSuccess(false);
            communityVO.setErrorMsg("获取社区信息失败: " + e.getMessage());
        }
        
        return communityVO;
    }
    
    // 根据ID获取社区信息
    // 缓存5分钟，提高性能
    public CommunityVO getCommunityInfoById(Long communityId) {
        String cacheKey = COMMUNITY_STATS_CACHE_PREFIX + communityId;
        CommunityVO cached = (CommunityVO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取社区信息: {}", communityId);
            return cached;
        }
        
        CommunityVO communityVO = calculateCommunityInfoById(communityId);
        if (communityVO != null && communityVO.getSuccess()) {
            redisTemplate.opsForValue().set(cacheKey, communityVO, COMMUNITY_STATS_CACHE_MINUTES, TimeUnit.MINUTES);
            log.debug("社区信息已缓存: {}", communityId);
        }
        return communityVO;
    }
    
    // 计算社区信息（内部方法）
    // 这个方法和getCommunityInfo逻辑重复了，后续需要重构
    private CommunityVO calculateCommunityInfoById(Long communityId) {
        CommunityVO communityVO = new CommunityVO();
        try {
            Optional<Community> opt = communityRepository.findById(communityId);
            if (!opt.isPresent()) {
                communityVO.setSuccess(false);
                communityVO.setErrorMsg("未找到指定社区信息");
                return communityVO;
            }
            Community community = opt.get();
            communityVO.setSuccess(true);
            communityVO.setId(community.getId());
            communityVO.setCommunityName(community.getCommunityName());
            communityVO.setAddress(community.getAddress());
            communityVO.setContactInfo(community.getContactInfo());
            List<CommunityStats> communityStats = communityStatsRepository.findByCommunityId(community.getId());
            communityVO.setCommunityStats(communityStats);
            String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            Optional<CommunityStats> currentStatsOptional = communityStatsRepository.findByCommunityIdAndMonth(
                    community.getId(), currentMonth);
            if (currentStatsOptional.isPresent()) {
                communityVO.setCurrentMonthStats(currentStatsOptional.get());
            } else {
                // 回退：按记录动态聚合当月统计
                java.time.LocalDate firstDay = java.time.LocalDate.parse(currentMonth + "-01");
                java.time.LocalDateTime start = firstDay.atStartOfDay();
                java.time.LocalDateTime end = firstDay.plusMonths(1).atStartOfDay();
                List<Object[]> rows = garbageRecordRepository.aggregateCurrentMonthForCommunity(community.getId(), start, end);
                if (rows != null && !rows.isEmpty()) {
                    Object[] r = rows.get(0);
                    CommunityStats cs = new CommunityStats();
                    cs.setCommunityId(community.getId());
                    cs.setMonth(currentMonth);
                    cs.setCarbonReduction(r[0] != null ? (Double) r[0] : 0.0);
                    cs.setWasteReduction(r[1] != null ? (Double) r[1] : 0.0);
                    Double active = r[3] != null ? Double.valueOf(r[3].toString()) : 0.0;
                    cs.setParticipationRate(active);
                    cs.setClassificationAccuracy(null);
                    communityVO.setCurrentMonthStats(cs);
                }
            }
            if (communityStats == null || communityStats.isEmpty()) {
                // 历史统计为空时，按近6个月动态生成
                java.time.LocalDate endDate = java.time.LocalDate.now().plusMonths(1).withDayOfMonth(1);
                java.time.LocalDate startDate = endDate.minusMonths(6);
                List<Object[]> monthRows = garbageRecordRepository.aggregateByCommunityAndMonthRange(
                        community.getId(), startDate.atStartOfDay(), endDate.atStartOfDay());
                List<CommunityStats> computed = new java.util.ArrayList<>();
                for (Object[] m : monthRows) {
                    CommunityStats cs = new CommunityStats();
                    cs.setCommunityId(community.getId());
                    cs.setMonth((String) m[0]);
                    cs.setCarbonReduction(m[1] != null ? (Double) m[1] : 0.0);
                    cs.setWasteReduction(m[2] != null ? (Double) m[2] : 0.0);
                    cs.setParticipationRate(m[3] != null ? Double.valueOf(m[3].toString()) : null);
                    cs.setClassificationAccuracy(null);
                    computed.add(cs);
                }
                communityVO.setCommunityStats(computed);
            }
        } catch (Exception e) {
            log.error("按ID获取社区信息失败", e);
            communityVO.setSuccess(false);
            communityVO.setErrorMsg("获取社区信息失败: " + e.getMessage());
        }
        return communityVO;
    }
    
    // 计算社区分类准确率
    // 注意：这里是示例数据，实际需要根据真实数据计算
    public double calculateClassificationAccuracy(Long communityId) {
        // 这里应该实现具体的准确率计算逻辑
        // 例如：(正确分类的记录数 / 总记录数) * 100
        // 由于需要复杂的查询和计算，这里简化处理
        return 95.5; // 示例数据
    }
    
    // 生成社区环保排名
    // 按碳减排量排序
    public List<CommunityStats> generateCommunityRanking(String month) {
        List<CommunityStats> stats = communityStatsRepository.findByMonthOrderByRankingAsc(month);
        if (stats != null && !stats.isEmpty()) {
            return stats;
        }
        // 缓存未命中，动态计算
        java.time.LocalDate firstDay = java.time.LocalDate.parse(month + "-01");
        java.time.LocalDateTime start = firstDay.atStartOfDay();
        java.time.LocalDateTime end = firstDay.plusMonths(1).atStartOfDay();
        List<Object[]> aggregates = garbageRecordRepository.aggregateByCommunityAndMonth(start, end);
        java.util.List<CommunityStats> computed = new java.util.ArrayList<>();
        int rank = 1;
        // 按碳减排量降序排序
        aggregates.sort((a,b) -> {
            double sa = a[1] != null ? ((Double)a[1]) : 0.0;
            double sb = b[1] != null ? ((Double)b[1]) : 0.0;
            return Double.compare(sb, sa);
        });
        for (Object[] row : aggregates) {
            CommunityStats cs = new CommunityStats();
            cs.setCommunityId((Long) row[0]);
            cs.setMonth(month);
            cs.setCarbonReduction(row[1] != null ? (Double) row[1] : 0.0);
            cs.setWasteReduction(null);
            cs.setParticipationRate(null);
            cs.setClassificationAccuracy(null);
            cs.setRanking(rank++);
            computed.add(cs);
        }
        return computed;
    }

    // 根据ID获取社区
    public Community getCommunityById(Long id) {
        Optional<Community> opt = communityRepository.findById(id);
        return opt.orElse(null);
    }

    // 获取社区活动列表
    // 按开始时间降序排序，并刷新活动状态
    public Page<Activity> getActivities(Long communityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startTime").descending());
        Page<Activity> activities = activityRepository.findByCommunityIdOrderByStartTimeDesc(communityId, pageable);
        // 刷新活动状态 - 确保前端看到的状态是最新的
        activities.getContent().forEach(this::refreshActivityStatus);
        return activities;
    }

    // 获取社区公告列表
    // 按置顶状态和发布时间排序
    public Page<Announcement> getAnnouncements(Long communityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return announcementRepository.findByCommunityIdOrderByIsTopDescPublishTimeDesc(communityId, pageable);
    }

    // 报名活动
    // 注意：需要事务保证数据一致性
    @Transactional
    public Map<String, Object> signupActivity(Long userId, Long activityId) {
        // 检查活动是否存在
        Optional<Activity> activityOpt = activityRepository.findById(activityId);
        if (!activityOpt.isPresent()) {
            throw new RuntimeException("活动不存在");
        }
        Activity activity = activityOpt.get();
        
        // 检查活动状态
        if (activity.getStatus() == 2 || activity.getEndTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("活动已结束");
        }
        
        // 检查人数限制
        if (activity.getMaxParticipants() > 0) {
            long count = activitySignupRepository.countByActivityId(activityId);
            if (count >= activity.getMaxParticipants()) {
                throw new RuntimeException("活动名额已满");
            }
        }
        
        // 检查是否已报名
        Optional<ActivitySignup> signupOpt = activitySignupRepository.findByActivityIdAndUserId(activityId, userId);
        if (signupOpt.isPresent()) {
            throw new RuntimeException("您已报名该活动");
        }
        
        ActivitySignup signup = new ActivitySignup(activityId, userId);
        activitySignupRepository.save(signup);
        
        return Map.of("success", true, "message", "报名成功");
    }

    // 活动打卡
    // 注意：需要事务保证数据一致性
    @Transactional
    public void checkInActivity(Long userId, Long activityId, String proofUrl) {
        ActivitySignup signup = activitySignupRepository.findByActivityIdAndUserId(activityId, userId)
                .orElseThrow(() -> new RuntimeException("您未报名该活动"));
        
        if (signup.getStatus() != 0) {
             throw new RuntimeException("无需重复打卡或状态不正确");
        }
        
        // 检查活动时间，允许在活动开始后打卡
        Activity activity = activityRepository.findById(activityId).orElseThrow();
        if (LocalDateTime.now().isBefore(activity.getStartTime())) {
            throw new RuntimeException("活动尚未开始，无法打卡");
        }
        
        signup.setCheckInTime(LocalDateTime.now());
        signup.setCheckInProof(proofUrl);
        signup.setStatus(1); // 已签到，待审核
        activitySignupRepository.save(signup);
    }

    // 取消活动报名
    public Map<String, Object> cancelSignup(Long userId, Long activityId) {
        Optional<ActivitySignup> existing = activitySignupRepository.findByActivityIdAndUserId(activityId, userId);
        if (!existing.isPresent()) {
            throw new RuntimeException("未找到报名记录");
        }
        ActivitySignup signup = existing.get();
        if (signup.getStatus() != null && signup.getStatus() == 2) {
            throw new RuntimeException("报名已取消");
        }
        signup.setStatus(2);
        activitySignupRepository.save(signup);
        return Map.of("success", true);
    }

    // 获取活动报名状态
    public Map<String, Object> getSignupStatus(Long userId, Long activityId) {
        Optional<ActivitySignup> existing = activitySignupRepository.findByActivityIdAndUserId(activityId, userId);
        // 状态为4表示已拒绝，视为未报名
        boolean signed = existing.isPresent() && (existing.get().getStatus() == null || existing.get().getStatus() != 4);
        Integer status = existing.isPresent() ? existing.get().getStatus() : -1;
        return Map.of("success", true, "signed", signed, "status", status);
    }

    // 获取社区最新公告
    public Announcement getLatestAnnouncement(Long communityId) {
        return announcementRepository.findFirstByCommunityIdOrderByPublishTimeDesc(communityId);
    }

    // 刷新活动状态
    // 自动更新活动状态：0-未开始，1-进行中，2-已结束
    private void refreshActivityStatus(Activity activity) {
        LocalDateTime now = LocalDateTime.now();
        Integer newStatus;
        if (activity.getEndTime() != null && now.isAfter(activity.getEndTime())) {
            newStatus = 2;
        } else if (activity.getStartTime() != null && (now.isAfter(activity.getStartTime()) || now.isEqual(activity.getStartTime()))) {
            newStatus = 1;
        } else {
            newStatus = 0;
        }
        if (activity.getStatus() == null || !activity.getStatus().equals(newStatus)) {
            activity.setStatus(newStatus);
            activityRepository.save(activity);
        }
    }
}
