package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.LevelConfig;
import com.atguigu.zhinenglajifenleizhushousheji.entity.PointsRecord;
import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualWallet;
import com.atguigu.zhinenglajifenleizhushousheji.repository.LevelConfigRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.PointsRecordRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.VirtualWalletRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.LevelInfoVO;
import com.atguigu.zhinenglajifenleizhushousheji.vo.UserLevelStatsVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 等级服务
 * 实现等级计算、升级逻辑和权益管理
 */
@Service
public class LevelService {

    private static final Logger log = LoggerFactory.getLogger(LevelService.class);
    
    private static final String LEVEL_CONFIGS_CACHE_KEY = "level:configs:all";
    private static final long LEVEL_CONFIGS_CACHE_HOURS = 24;
    private static final String USER_LEVEL_INFO_CACHE_PREFIX = "user:level:info:";
    private static final long USER_LEVEL_INFO_CACHE_MINUTES = 30;

    @Autowired
    private LevelConfigRepository levelConfigRepository;

    @Autowired
    private VirtualWalletRepository virtualWalletRepository;

    @Autowired
    private PointsRecordRepository pointsRecordRepository;

    @Autowired
    private VirtualWalletService virtualWalletService;

    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取所有启用的等级配置
     * @return 等级配置列表
     */
    @SuppressWarnings("unchecked")
    public List<LevelConfig> getAllEnabledLevels() {
        List<LevelConfig> cached = (List<LevelConfig>) redisTemplate.opsForValue().get(LEVEL_CONFIGS_CACHE_KEY);
        if (cached != null) {
            log.debug("从缓存获取等级配置");
            return cached;
        }
        
        List<LevelConfig> configs = levelConfigRepository.findAllByIsEnabledTrueOrderByLevelAsc();
        redisTemplate.opsForValue().set(LEVEL_CONFIGS_CACHE_KEY, configs, LEVEL_CONFIGS_CACHE_HOURS, TimeUnit.HOURS);
        log.debug("等级配置已缓存");
        return configs;
    }
    
    /**
     * 清除等级配置缓存
     */
    public void clearLevelConfigsCache() {
        redisTemplate.delete(LEVEL_CONFIGS_CACHE_KEY);
        log.info("等级配置缓存已清除");
    }
    
    /**
     * 清除用户等级信息缓存
     * @param userId 用户ID
     */
    public void clearUserLevelInfoCache(Long userId) {
        String cacheKey = USER_LEVEL_INFO_CACHE_PREFIX + userId;
        redisTemplate.delete(cacheKey);
        log.debug("用户等级信息缓存已清除: {}", userId);
    }

    /**
     * 根据等级编号获取等级配置
     * @param level 等级编号
     * @return 等级配置
     */
    public LevelConfig getLevelConfig(Integer level) {
        return levelConfigRepository.findByLevelAndIsEnabled(level, true)
                .orElse(null);
    }

    /**
     * 根据总积分计算用户等级
     * @param totalPoints 总积分
     * @return 等级配置
     */
    public LevelConfig calculateLevelByPoints(Integer totalPoints) {
        List<LevelConfig> levels = levelConfigRepository.findByPoints(totalPoints);
        if (levels.isEmpty()) {
            // 如果没有匹配的等级，返回最低等级
            return levelConfigRepository.findAllByIsEnabledTrueOrderByLevelAsc()
                    .stream().findFirst().orElse(null);
        }
        return levels.get(0);
    }

    /**
     * 获取用户的等级信息
     * @param userId 用户ID
     * @return 等级信息VO
     */
    public LevelInfoVO getUserLevelInfo(Long userId) {
        String cacheKey = USER_LEVEL_INFO_CACHE_PREFIX + userId;
        LevelInfoVO cached = (LevelInfoVO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取用户等级信息: {}", userId);
            return cached;
        }
        
        LevelInfoVO levelInfo = calculateUserLevelInfo(userId);
        if (levelInfo != null) {
            redisTemplate.opsForValue().set(cacheKey, levelInfo, USER_LEVEL_INFO_CACHE_MINUTES, TimeUnit.MINUTES);
            log.debug("用户等级信息已缓存: {}", userId);
        }
        return levelInfo;
    }
    
    /**
     * 计算用户的等级信息（内部方法）
     * @param userId 用户ID
     * @return 等级信息VO
     */
    private LevelInfoVO calculateUserLevelInfo(Long userId) {
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            return null;
        }

        LevelConfig currentLevel = getLevelConfig(wallet.getLevel());
        LevelConfig nextLevel = getNextLevel(wallet.getLevel());

        LevelInfoVO vo = new LevelInfoVO();
        vo.setCurrentLevel(wallet.getLevel());
        vo.setLevelName(wallet.getLevelName());
        vo.setTotalPoints(wallet.getTotalPoints());
        vo.setAvailablePoints(wallet.getPoints());
        vo.setConsumedPoints(wallet.getConsumedPoints());

        if (currentLevel != null) {
            vo.setLevelIcon(currentLevel.getIcon());
            vo.setLevelColor(currentLevel.getColor());
            vo.setPointsBonusRate(currentLevel.getPointsBonusRate());

            // 解析权益列表
            if (currentLevel.getBenefits() != null) {
                try {
                    List<String> benefits = objectMapper.readValue(
                            currentLevel.getBenefits(), new TypeReference<List<String>>() {});
                    vo.setBenefits(benefits);
                } catch (Exception e) {
                    log.warn("解析等级权益失败: {}", currentLevel.getBenefits());
                    vo.setBenefits(new ArrayList<>());
                }
            }
        }

        if (nextLevel != null) {
            vo.setNextLevel(nextLevel.getLevel());
            vo.setNextLevelName(nextLevel.getLevelName());
            vo.setPointsToNextLevel(Math.max(0, nextLevel.getMinPoints() - wallet.getTotalPoints()));

            int currentLevelMin = currentLevel != null ? currentLevel.getMinPoints() : 0;
            int nextLevelMin = nextLevel.getMinPoints();
            int progress = nextLevelMin > currentLevelMin
                    ? (int) (((double) (wallet.getTotalPoints() - currentLevelMin) / (nextLevelMin - currentLevelMin)) * 100)
                    : 100;
            vo.setProgressPercentage(Math.min(100, Math.max(0, progress)));
        } else {
            // 已满级
            vo.setNextLevel(null);
            vo.setNextLevelName("已满级");
            vo.setPointsToNextLevel(0);
            vo.setProgressPercentage(100);
        }

        return vo;
    }

    /**
     * 获取下一等级配置
     * @param currentLevel 当前等级
     * @return 下一等级配置
     */
    public LevelConfig getNextLevel(Integer currentLevel) {
        return levelConfigRepository.findFirstByLevelGreaterThanAndIsEnabledTrueOrderByLevelAsc(currentLevel)
                .orElse(null);
    }

    /**
     * 检查并更新用户等级
     * @param userId 用户ID
     * @return 是否升级
     */
    @Transactional
    public boolean checkAndUpdateLevel(Long userId) {
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            return false;
        }

        LevelConfig newLevel = calculateLevelByPoints(wallet.getTotalPoints());
        if (newLevel == null) {
            return false;
        }

        if (newLevel.getLevel() > wallet.getLevel()) {
            // 升级了
            int oldLevel = wallet.getLevel();
            wallet.setLevel(newLevel.getLevel());
            wallet.setLevelName(newLevel.getLevelName());
            wallet.setUpdatedAt(LocalDateTime.now());
            virtualWalletRepository.save(wallet);

            log.info("用户 {} 等级提升: {}({}) -> {}({})",
                    userId, oldLevel, wallet.getLevelName(), newLevel.getLevel(), newLevel.getLevelName());

            // 记录升级奖励（如果有）
            recordLevelUpBonus(userId, oldLevel, newLevel.getLevel());

            return true;
        }

        return false;
    }

    /**
     * 给用户添加积分（带等级加成）
     * @param userId 用户ID
     * @param basePoints 基础积分
     * @param source 来源
     * @param sourceId 来源ID
     * @param description 描述
     * @return 实际获得的积分（含加成）
     */
    @Transactional
    public int addPointsWithBonus(Long userId, int basePoints, String source, Long sourceId, String description) {
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            return 0;
        }

        // 获取当前等级的加成比例
        LevelConfig levelConfig = getLevelConfig(wallet.getLevel());
        double bonusRate = levelConfig != null ? levelConfig.getPointsBonusRate() : 1.0;

        // 计算加成后的积分
        int bonusPoints = (int) Math.round(basePoints * (bonusRate - 1.0));
        int totalPoints = basePoints + bonusPoints;

        // 更新钱包积分
        int beforePoints = wallet.getPoints();
        wallet.setPoints(wallet.getPoints() + totalPoints);
        wallet.setTotalPoints(wallet.getTotalPoints() + totalPoints);
        wallet.setUpdatedAt(LocalDateTime.now());
        virtualWalletRepository.save(wallet);

        // 记录积分获取
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(totalPoints);
        record.setType("EARN");
        record.setSource(source);
        record.setSourceId(sourceId);
        record.setDescription(description);
        record.setBeforePoints(beforePoints);
        record.setAfterPoints(wallet.getPoints());
        record.setBonusRate(bonusRate);
        record.setBonusPoints(bonusPoints);
        record.setCreatedAt(LocalDateTime.now());
        pointsRecordRepository.save(record);

        log.info("用户 {} 获得积分: 基础{} + 加成{} = 总计{}, 来源: {}",
                userId, basePoints, bonusPoints, totalPoints, source);

        clearUserLevelInfoCache(userId);

        checkAndUpdateLevel(userId);

        return totalPoints;
    }

    /**
     * 消耗用户积分
     * @param userId 用户ID
     * @param points 消耗积分
     * @param source 来源
     * @param sourceId 来源ID
     * @param description 描述
     * @return 是否成功
     */
    @Transactional
    public boolean consumePoints(Long userId, int points, String source, Long sourceId, String description) {
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null || wallet.getPoints() < points) {
            return false;
        }

        // 更新钱包
        int beforePoints = wallet.getPoints();
        wallet.setPoints(wallet.getPoints() - points);
        wallet.setConsumedPoints(wallet.getConsumedPoints() + points);
        wallet.setUpdatedAt(LocalDateTime.now());
        virtualWalletRepository.save(wallet);

        // 记录积分消耗
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(-points);
        record.setType("CONSUME");
        record.setSource(source);
        record.setSourceId(sourceId);
        record.setDescription(description);
        record.setBeforePoints(beforePoints);
        record.setAfterPoints(wallet.getPoints());
        record.setCreatedAt(LocalDateTime.now());
        pointsRecordRepository.save(record);

        log.info("用户 {} 消耗积分: {}, 来源: {}", userId, points, source);

        clearUserLevelInfoCache(userId);

        return true;
    }

    /**
     * 获取用户的等级统计信息
     * @param userId 用户ID
     * @return 等级统计VO
     */
    public UserLevelStatsVO getUserLevelStats(Long userId) {
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            return null;
        }

        UserLevelStatsVO stats = new UserLevelStatsVO();
        stats.setUserId(userId);
        stats.setCurrentLevel(wallet.getLevel());
        stats.setLevelName(wallet.getLevelName());
        stats.setTotalPoints(wallet.getTotalPoints());
        stats.setAvailablePoints(wallet.getPoints());
        stats.setConsumedPoints(wallet.getConsumedPoints());

        // 计算等级排名（简化版，实际可能需要更复杂的排名逻辑）
        Long rank = virtualWalletRepository.countByTotalPointsGreaterThan(wallet.getTotalPoints());
        stats.setRank(rank != null ? rank + 1 : 1);

        // 计算本月获得积分
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        Integer monthlyEarned = pointsRecordRepository.sumEarnedPointsByUserIdAndTimeRange(
                userId, monthStart, now);
        stats.setMonthlyEarnedPoints(monthlyEarned != null ? monthlyEarned : 0);

        // 计算本月消耗积分
        Integer monthlyConsumed = pointsRecordRepository.sumConsumedPointsByUserIdAndTimeRange(
                userId, monthStart, now);
        stats.setMonthlyConsumedPoints(monthlyConsumed != null ? monthlyConsumed : 0);

        return stats;
    }

    /**
     * 初始化默认等级配置
     * 系统启动时调用，确保有默认的等级配置
     */
    @Transactional
    public void initDefaultLevels() {
        if (levelConfigRepository.count() > 0) {
            return; // 已有配置，跳过
        }

        List<LevelConfig> defaultLevels = new ArrayList<>();

        // 等级1: 环保新手
        LevelConfig level1 = new LevelConfig(1, "环保新手", 0, 1.0);
        level1.setIcon("Leaf");
        level1.setColor("#909399");
        level1.setDescription("刚开始环保之旅的新手");
        level1.setBenefits("[\"基础积分奖励\", \"参与环保活动\"]");
        level1.setSortOrder(1);
        defaultLevels.add(level1);

        // 等级2: 环保学徒
        LevelConfig level2 = new LevelConfig(2, "环保学徒", 500, 1.05);
        level2.setIcon("Sprout");
        level2.setColor("#67C23A");
        level2.setDescription("正在学习环保知识的学徒");
        level2.setBenefits("[\"5%积分加成\", \"专属环保任务\", \"优先客服支持\"]");
        level2.setSortOrder(2);
        defaultLevels.add(level2);

        // 等级3: 环保达人
        LevelConfig level3 = new LevelConfig(3, "环保达人", 2000, 1.1);
        level3.setIcon("Star");
        level3.setColor("#409EFF");
        level3.setDescription("积极参与环保活动的达人");
        level3.setBenefits("[\"10%积分加成\", \"专属兑换商品\", \"生日双倍积分\", \"优先体验新功能\"]");
        level3.setSortOrder(3);
        defaultLevels.add(level3);

        // 等级4: 环保先锋
        LevelConfig level4 = new LevelConfig(4, "环保先锋", 5000, 1.15);
        level4.setIcon("Trophy");
        level4.setColor("#E6A23C");
        level4.setDescription("引领环保潮流的先锋");
        level4.setBenefits("[\"15%积分加成\", \"专属兑换商品\", \"生日双倍积分\", \"每月免费盲盒\", \"线下活动优先报名\"]");
        level4.setSortOrder(4);
        defaultLevels.add(level4);

        // 等级5: 环保大师
        LevelConfig level5 = new LevelConfig(5, "环保大师", 10000, 1.2);
        level5.setIcon("Medal");
        level5.setColor("#F56C6C");
        level5.setDescription("环保领域的顶尖大师");
        level5.setBenefits("[\"20%积分加成\", \"专属兑换商品\", \"生日双倍积分\", \"每周免费盲盒\", \"线下活动VIP席位\", \"专属客服通道\"]");
        level5.setSortOrder(5);
        defaultLevels.add(level5);

        // 等级6: 环保传奇
        LevelConfig level6 = new LevelConfig(6, "环保传奇", 20000, 1.3);
        level6.setIcon("Crown");
        level6.setColor("#9B59B6");
        level6.setDescription("环保界的传奇人物");
        level6.setBenefits("[\"30%积分加成\", \"所有商品兑换权限\", \"永久双倍积分\", \"每日免费盲盒\", \"线下活动VIP席位\", \"专属客服通道\", \"年度环保大使称号\"]");
        level6.setSortOrder(6);
        defaultLevels.add(level6);

        levelConfigRepository.saveAll(defaultLevels);
        log.info("初始化默认等级配置完成，共{}个等级", defaultLevels.size());
    }

    /**
     * 记录等级升级奖励
     * @param userId 用户ID
     * @param oldLevel 旧等级
     * @param newLevel 新等级
     */
    private void recordLevelUpBonus(Long userId, int oldLevel, int newLevel) {
        // 可以在这里添加升级奖励逻辑，如赠送积分、徽章等
        int bonusPoints = (newLevel - oldLevel) * 100; // 每升一级奖励100积分

        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        int beforePoints = wallet.getPoints();
        wallet.setPoints(wallet.getPoints() + bonusPoints);
        wallet.setTotalPoints(wallet.getTotalPoints() + bonusPoints);
        wallet.setUpdatedAt(LocalDateTime.now());
        virtualWalletRepository.save(wallet);

        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(bonusPoints);
        record.setType("EARN");
        record.setSource("LEVEL_UP");
        record.setDescription("等级提升奖励: " + oldLevel + "级 → " + newLevel + "级");
        record.setBeforePoints(beforePoints);
        record.setAfterPoints(wallet.getPoints());
        record.setCreatedAt(LocalDateTime.now());
        pointsRecordRepository.save(record);

        log.info("用户 {} 获得升级奖励: {}积分", userId, bonusPoints);
    }
}
