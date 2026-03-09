package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Reward;
import com.atguigu.zhinenglajifenleizhushousheji.entity.RewardExchange;
import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualWallet;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RewardExchangeRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RewardRepository;
import com.atguigu.zhinenglajifenleizhushousheji.vo.RewardExchangeResultVO;
import com.atguigu.zhinenglajifenleizhushousheji.vo.RewardVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权益商品服务
 * 实现商品查询、兑换和等级校验逻辑
 */
@Service
public class RewardService {

    private static final Logger log = LoggerFactory.getLogger(RewardService.class);

    @Autowired
    private RewardRepository rewardRepository;

    @Autowired
    private RewardExchangeRepository rewardExchangeRepository;

    @Autowired
    private VirtualWalletService virtualWalletService;

    @Autowired
    private LevelService levelService;

    /**
     * 获取所有可用的商品
     * @return 商品列表
     */
    public List<RewardVO> getAllAvailableRewards() {
        List<Reward> rewards = rewardRepository.findAllByIsEnabledTrueOrderBySortOrderAsc();
        return rewards.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 分页获取所有可用的商品
     * @param pageable 分页参数
     * @return 分页商品
     */
    public Page<RewardVO> getAllAvailableRewards(Pageable pageable) {
        return rewardRepository.findAllByIsEnabledTrueOrderBySortOrderAsc(pageable)
                .map(this::convertToVO);
    }

    /**
     * 根据类型获取商品
     * @param type 商品类型
     * @return 商品列表
     */
    public List<RewardVO> getRewardsByType(String type) {
        List<Reward> rewards = rewardRepository.findByTypeAndIsEnabledTrueOrderBySortOrderAsc(type);
        return rewards.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    /**
     * 根据类型分页获取商品
     * @param type 商品类型
     * @param pageable 分页参数
     * @return 分页商品
     */
    public Page<RewardVO> getRewardsByType(String type, Pageable pageable) {
        return rewardRepository.findByTypeAndIsEnabledTrueOrderBySortOrderAsc(type, pageable)
                .map(this::convertToVO);
    }

    /**
     * 获取用户等级可兑换的商品
     * @param userId 用户ID
     * @return 商品列表
     */
    public List<RewardVO> getAvailableRewardsForUser(Long userId) {
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            return List.of();
        }

        List<Reward> rewards = rewardRepository.findAvailableByUserLevel(wallet.getLevel());
        return rewards.stream()
                .map(r -> convertToVOWithUserStatus(r, userId, wallet))
                .collect(Collectors.toList());
    }

    /**
     * 分页获取用户等级可兑换的商品
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 分页商品
     */
    public Page<RewardVO> getAvailableRewardsForUser(Long userId, Pageable pageable) {
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            return Page.empty();
        }

        return rewardRepository.findAvailableByUserLevel(wallet.getLevel(), pageable)
                .map(r -> convertToVOWithUserStatus(r, userId, wallet));
    }

    /**
     * 根据类型获取用户可兑换的商品
     * @param userId 用户ID
     * @param type 商品类型
     * @return 商品列表
     */
    public List<RewardVO> getAvailableRewardsForUserByType(Long userId, String type) {
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            return List.of();
        }

        List<Reward> rewards = rewardRepository.findByTypeAndUserLevel(type, wallet.getLevel());
        return rewards.stream()
                .map(r -> convertToVOWithUserStatus(r, userId, wallet))
                .collect(Collectors.toList());
    }

    /**
     * 获取商品详情
     * @param rewardId 商品ID
     * @return 商品VO
     */
    public RewardVO getRewardDetail(Long rewardId) {
        Reward reward = rewardRepository.findByIdAndIsEnabledTrue(rewardId).orElse(null);
        if (reward == null) {
            return null;
        }
        return convertToVO(reward);
    }

    /**
     * 获取商品详情（带用户状态）
     * @param rewardId 商品ID
     * @param userId 用户ID
     * @return 商品VO
     */
    public RewardVO getRewardDetailForUser(Long rewardId, Long userId) {
        Reward reward = rewardRepository.findByIdAndIsEnabledTrue(rewardId).orElse(null);
        if (reward == null) {
            return null;
        }

        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        return convertToVOWithUserStatus(reward, userId, wallet);
    }

    /**
     * 兑换商品
     * @param userId 用户ID
     * @param rewardId 商品ID
     * @return 兑换结果
     */
    @Transactional
    public RewardExchangeResultVO exchangeReward(Long userId, Long rewardId) {
        RewardExchangeResultVO result = new RewardExchangeResultVO();

        // 1. 检查商品是否存在且可用
        Reward reward = rewardRepository.findByIdAndIsEnabledTrue(rewardId).orElse(null);
        if (reward == null) {
            result.setSuccess(false);
            result.setMessage("商品不存在或已下架");
            return result;
        }

        // 2. 检查兑换时间
        if (!reward.isInExchangePeriod()) {
            result.setSuccess(false);
            result.setMessage("当前不在兑换时间范围内");
            return result;
        }

        // 3. 检查库存
        if (!reward.hasStock()) {
            result.setSuccess(false);
            result.setMessage("商品库存不足");
            return result;
        }

        // 4. 获取用户钱包
        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            result.setSuccess(false);
            result.setMessage("用户钱包信息异常");
            return result;
        }

        // 5. 检查等级限制
        if (wallet.getLevel() < reward.getLevelRequired()) {
            result.setSuccess(false);
            result.setMessage("等级不足，需要达到" + reward.getLevelRequired() + "级才能兑换");
            result.setRequiredLevel(reward.getLevelRequired());
            result.setCurrentLevel(wallet.getLevel());
            return result;
        }

        // 6. 检查积分是否足够
        if (wallet.getPoints() < reward.getPoints()) {
            result.setSuccess(false);
            result.setMessage("积分不足，需要" + reward.getPoints() + "积分");
            result.setRequiredPoints(reward.getPoints());
            result.setAvailablePoints(wallet.getPoints());
            return result;
        }

        // 7. 检查限购
        if (reward.getIsLimited() && reward.getLimitPerUser() != null) {
            Long exchangeCount = rewardExchangeRepository.countValidExchangesByUserAndReward(userId, rewardId);
            if (exchangeCount >= reward.getLimitPerUser()) {
                result.setSuccess(false);
                result.setMessage("已达到该商品的兑换上限");
                return result;
            }
        }

        // 8. 扣除积分
        boolean deducted = levelService.consumePoints(userId, reward.getPoints(),
                "REWARD_EXCHANGE", rewardId, "兑换商品: " + reward.getName());
        if (!deducted) {
            result.setSuccess(false);
            result.setMessage("积分扣除失败，请重试");
            return result;
        }

        // 9. 减少库存
        if (!reward.decreaseStock()) {
            // 库存减少失败，回滚积分
            levelService.addPointsWithBonus(userId, reward.getPoints(),
                    "REFUND", rewardId, "库存不足退款: " + reward.getName());
            result.setSuccess(false);
            result.setMessage("商品库存不足");
            return result;
        }
        rewardRepository.save(reward);

        // 10. 创建兑换记录
        RewardExchange exchange = new RewardExchange(userId, rewardId, reward.getName(),
                reward.getPoints(), reward.getType());
        exchange.setStatus("COMPLETED"); // 虚拟商品直接完成
        exchange.markAsCompleted();
        rewardExchangeRepository.save(exchange);

        // 11. 返回结果
        result.setSuccess(true);
        result.setMessage("兑换成功");
        result.setExchangeId(exchange.getId());
        result.setRewardName(reward.getName());
        result.setConsumedPoints(reward.getPoints());
        result.setRemainingPoints(wallet.getPoints() - reward.getPoints());

        log.info("用户 {} 成功兑换商品 {}，消耗 {} 积分", userId, reward.getName(), reward.getPoints());

        return result;
    }

    /**
     * 获取用户的兑换记录
     * @param userId 用户ID
     * @return 兑换记录列表
     */
    public List<RewardExchange> getUserExchangeRecords(Long userId) {
        return rewardExchangeRepository.findByUserIdOrderByExchangeTimeDesc(userId);
    }

    /**
     * 分页获取用户的兑换记录
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 分页兑换记录
     */
    public Page<RewardExchange> getUserExchangeRecords(Long userId, Pageable pageable) {
        return rewardExchangeRepository.findByUserIdOrderByExchangeTimeDesc(userId, pageable);
    }

    /**
     * 检查用户是否可以兑换商品
     * @param userId 用户ID
     * @param rewardId 商品ID
     * @return 检查结果
     */
    public RewardExchangeResultVO checkCanExchange(Long userId, Long rewardId) {
        RewardExchangeResultVO result = new RewardExchangeResultVO();

        Reward reward = rewardRepository.findByIdAndIsEnabledTrue(rewardId).orElse(null);
        if (reward == null) {
            result.setSuccess(false);
            result.setMessage("商品不存在或已下架");
            return result;
        }

        VirtualWallet wallet = virtualWalletService.getOrCreateWallet(userId);
        if (wallet == null) {
            result.setSuccess(false);
            result.setMessage("用户钱包信息异常");
            return result;
        }

        // 检查等级
        if (wallet.getLevel() < reward.getLevelRequired()) {
            result.setSuccess(false);
            result.setMessage("等级不足");
            result.setRequiredLevel(reward.getLevelRequired());
            result.setCurrentLevel(wallet.getLevel());
            return result;
        }

        // 检查积分
        if (wallet.getPoints() < reward.getPoints()) {
            result.setSuccess(false);
            result.setMessage("积分不足");
            result.setRequiredPoints(reward.getPoints());
            result.setAvailablePoints(wallet.getPoints());
            return result;
        }

        // 检查库存
        if (!reward.hasStock()) {
            result.setSuccess(false);
            result.setMessage("库存不足");
            return result;
        }

        // 检查限购
        if (reward.getIsLimited() && reward.getLimitPerUser() != null) {
            Long exchangeCount = rewardExchangeRepository.countValidExchangesByUserAndReward(userId, rewardId);
            if (exchangeCount >= reward.getLimitPerUser()) {
                result.setSuccess(false);
                result.setMessage("已达到兑换上限");
                return result;
            }
        }

        result.setSuccess(true);
        result.setMessage("可以兑换");
        return result;
    }

    /**
     * 初始化默认商品
     */
    @Transactional
    public void initDefaultRewards() {
        if (rewardRepository.count() > 0) {
            return;
        }

        // 虚拟商品
        createReward("环保勋章", "专属环保勋章，展示您的环保成就", 100, "VIRTUAL",
                1, null, "medal.png");
        createReward("碳中和证书", "个人碳中和电子证书", 500, "VIRTUAL",
                1, null, "certificate.png");
        createReward("环保头像框", "专属环保主题头像框（30天）", 200, "VIRTUAL",
                1, null, "avatar-frame.png");

        // 实物商品
        createReward("环保购物袋", "可重复使用的环保购物袋", 300, "PHYSICAL",
                1, 100, "shopping-bag.png");
        createReward("竹纤维毛巾", "天然竹纤维毛巾", 800, "PHYSICAL",
                2, 50, "towel.png");
        createReward("可降解餐具套装", "玉米淀粉材质可降解餐具", 1200, "PHYSICAL",
                2, 30, "tableware.png");
        createReward("太阳能充电宝", "环保太阳能充电宝", 5000, "PHYSICAL",
                3, 10, "powerbank.png");

        // 文化体验
        createReward("环保讲座门票", "线下环保主题讲座门票", 600, "CULTURAL",
                2, 20, "lecture.png");
        createReward("垃圾分类体验馆", "垃圾分类体验馆参观券", 400, "CULTURAL",
                1, 50, "experience.png");
        createReward("环保工厂参观", "环保工厂实地参观", 1000, "CULTURAL",
                3, 15, "factory.png");

        log.info("初始化默认商品完成");
    }

    /**
     * 创建商品
     */
    private void createReward(String name, String description, int points, String type,
                             int levelRequired, Integer stock, String imageUrl) {
        Reward reward = new Reward();
        reward.setName(name);
        reward.setDescription(description);
        reward.setPoints(points);
        reward.setType(type);
        reward.setLevelRequired(levelRequired);
        reward.setStock(stock);
        reward.setImageUrl(imageUrl);
        reward.setIsEnabled(true);
        reward.setCreatedAt(LocalDateTime.now());
        reward.setUpdatedAt(LocalDateTime.now());
        rewardRepository.save(reward);
    }

    /**
     * 转换为VO
     */
    private RewardVO convertToVO(Reward reward) {
        RewardVO vo = new RewardVO();
        vo.setId(reward.getId());
        vo.setName(reward.getName());
        vo.setDescription(reward.getDescription());
        vo.setPoints(reward.getPoints());
        vo.setType(reward.getType());
        vo.setCategory(reward.getCategory());
        vo.setImageUrl(reward.getImageUrl());
        vo.setStock(reward.getStock());
        vo.setLevelRequired(reward.getLevelRequired());
        vo.setLimited(reward.getIsLimited());
        vo.setLimitPerUser(reward.getLimitPerUser());
        vo.setInStock(reward.hasStock());
        vo.setEnabled(reward.getIsEnabled());
        return vo;
    }

    /**
     * 转换为VO（带用户状态）
     */
    private RewardVO convertToVOWithUserStatus(Reward reward, Long userId, VirtualWallet wallet) {
        RewardVO vo = convertToVO(reward);

        // 检查用户等级是否满足
        vo.setLevelSufficient(wallet.getLevel() >= reward.getLevelRequired());
        vo.setCurrentLevel(wallet.getLevel());

        // 检查积分是否足够
        vo.setPointsSufficient(wallet.getPoints() >= reward.getPoints());
        vo.setAvailablePoints(wallet.getPoints());

        // 检查是否可兑换
        vo.setCanExchange(vo.getLevelSufficient() && vo.getPointsSufficient() && vo.getInStock());

        // 检查用户已兑换次数
        if (reward.getIsLimited() && reward.getLimitPerUser() != null) {
            Long exchangeCount = rewardExchangeRepository.countValidExchangesByUserAndReward(userId, reward.getId());
            vo.setUserExchangeCount(exchangeCount != null ? exchangeCount.intValue() : 0);
            vo.setCanExchange(vo.getCanExchange() && vo.getUserExchangeCount() < reward.getLimitPerUser());
        }

        return vo;
    }
}
