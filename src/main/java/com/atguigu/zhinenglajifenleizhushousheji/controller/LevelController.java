package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.LevelConfig;
import com.atguigu.zhinenglajifenleizhushousheji.entity.PointsRecord;
import com.atguigu.zhinenglajifenleizhushousheji.service.LevelService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.LevelInfoVO;
import com.atguigu.zhinenglajifenleizhushousheji.vo.UserLevelStatsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * 等级权益控制器
 * 处理等级相关的API请求
 */
@RestController
@RequestMapping("/api/level")
@CrossOrigin
public class LevelController {

    private static final Logger log = LoggerFactory.getLogger(LevelController.class);

    @Autowired
    private LevelService levelService;

    /**
     * 获取所有等级配置
     * @return 等级配置列表
     */
    @GetMapping("/configs")
    public List<LevelConfig> getAllLevelConfigs() {
        return levelService.getAllEnabledLevels();
    }

    /**
     * 获取用户等级信息
     * @param session HTTP会话
     * @return 等级信息
     */
    @GetMapping("/info")
    public LevelInfoVO getUserLevelInfo(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return levelService.getUserLevelInfo(userId);
    }

    /**
     * 获取用户等级统计
     * @param session HTTP会话
     * @return 等级统计
     */
    @GetMapping("/stats")
    public UserLevelStatsVO getUserLevelStats(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return levelService.getUserLevelStats(userId);
    }

    /**
     * 获取用户积分记录
     * @param page 页码
     * @param size 每页大小
     * @param session HTTP会话
     * @return 积分记录分页
     */
    @GetMapping("/points-records")
    public Page<PointsRecord> getUserPointsRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        Pageable pageable = PageRequest.of(page, size);
        // 这里需要在LevelService中添加相应方法，或者直接从repository查询
        return null; // 暂时返回null，后续实现
    }

    /**
     * 手动触发等级检查（用于测试）
     * @param session HTTP会话
     * @return 是否升级
     */
    @PostMapping("/check-upgrade")
    public boolean checkLevelUpgrade(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("用户未登录");
        }

        return levelService.checkAndUpdateLevel(userId);
    }

    /**
     * 初始化默认等级配置（管理员接口）
     * @return 初始化结果
     */
    @PostMapping("/init-defaults")
    public String initDefaultLevels() {
        levelService.initDefaultLevels();
        return "默认等级配置初始化完成";
    }
}
