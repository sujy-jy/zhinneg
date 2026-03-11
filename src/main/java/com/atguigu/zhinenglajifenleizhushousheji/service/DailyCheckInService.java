package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DailyCheckIn;
import com.atguigu.zhinenglajifenleizhushousheji.entity.PointsRecord;
import com.atguigu.zhinenglajifenleizhushousheji.repository.DailyCheckInRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.PointsRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 每日签到服务
 */
@Service
public class DailyCheckInService {

    private static final Logger log = LoggerFactory.getLogger(DailyCheckInService.class);

    private static final int BASE_POINTS = 10;
    private static final int[] CONTINUOUS_BONUS = {0, 0, 5, 10, 15, 20, 30, 50};

    @Autowired
    private DailyCheckInRepository dailyCheckInRepository;

    @Autowired
    private VirtualWalletService virtualWalletService;

    @Autowired
    private PointsRecordRepository pointsRecordRepository;

    /**
     * 用户签到
     * @param userId 用户ID
     * @return 签到结果
     */
    @Transactional
    public Map<String, Object> checkIn(Long userId) {
        Map<String, Object> result = new HashMap<>();
        LocalDate today = LocalDate.now();

        Optional<DailyCheckIn> existingCheckIn = dailyCheckInRepository.findByUserIdAndCheckDate(userId, today);
        if (existingCheckIn.isPresent()) {
            result.put("success", false);
            result.put("message", "今日已签到");
            result.put("alreadyCheckedIn", true);
            return result;
        }

        int continuousDays = calculateContinuousDays(userId);
        int points = calculatePoints(continuousDays);

        DailyCheckIn checkIn = new DailyCheckIn(userId, today, continuousDays, points);
        dailyCheckInRepository.save(checkIn);

        virtualWalletService.addBalance(userId, points);

        PointsRecord record = new PointsRecord(userId, points, "EARN", "CHECKIN", "每日签到奖励");
        record.setBeforePoints(virtualWalletService.getBalance(userId) - points);
        record.setAfterPoints(virtualWalletService.getBalance(userId));
        pointsRecordRepository.save(record);

        log.info("用户 {} 签到成功，连续 {} 天，获得 {} 积分", userId, continuousDays, points);

        result.put("success", true);
        result.put("message", "签到成功");
        result.put("points", points);
        result.put("continuousDays", continuousDays);
        result.put("alreadyCheckedIn", false);

        return result;
    }

    /**
     * 计算连续签到天数
     */
    private int calculateContinuousDays(Long userId) {
        Optional<DailyCheckIn> lastCheckIn = dailyCheckInRepository.findLatestByUserId(userId);
        if (lastCheckIn.isEmpty()) {
            return 1;
        }

        LocalDate lastDate = lastCheckIn.get().getCheckDate();
        LocalDate today = LocalDate.now();

        if (lastDate.equals(today.minusDays(1))) {
            return lastCheckIn.get().getContinuousDays() + 1;
        } else {
            return 1;
        }
    }

    /**
     * 计算签到积分
     */
    private int calculatePoints(int continuousDays) {
        int bonus = 0;
        if (continuousDays >= 2 && continuousDays <= 7) {
            bonus = CONTINUOUS_BONUS[continuousDays];
        } else if (continuousDays > 7) {
            bonus = CONTINUOUS_BONUS[7];
        }
        return BASE_POINTS + bonus;
    }

    /**
     * 获取用户签到状态
     */
    public Map<String, Object> getCheckInStatus(Long userId) {
        Map<String, Object> result = new HashMap<>();
        LocalDate today = LocalDate.now();

        Optional<DailyCheckIn> todayCheckIn = dailyCheckInRepository.findByUserIdAndCheckDate(userId, today);
        result.put("todayCheckedIn", todayCheckIn.isPresent());

        if (todayCheckIn.isPresent()) {
            result.put("continuousDays", todayCheckIn.get().getContinuousDays());
            result.put("todayPoints", todayCheckIn.get().getPointsEarned());
        } else {
            Optional<DailyCheckIn> lastCheckIn = dailyCheckInRepository.findLatestByUserId(userId);
            if (lastCheckIn.isPresent()) {
                LocalDate lastDate = lastCheckIn.get().getCheckDate();
                if (lastDate.equals(today.minusDays(1))) {
                    result.put("continuousDays", lastCheckIn.get().getContinuousDays());
                } else {
                    result.put("continuousDays", 0);
                }
            } else {
                result.put("continuousDays", 0);
            }
            result.put("todayPoints", 0);
        }

        Long totalCheckIns = dailyCheckInRepository.countByUserId(userId);
        result.put("totalCheckIns", totalCheckIns);

        Integer totalPoints = dailyCheckInRepository.sumPointsByUserId(userId);
        result.put("totalCheckInPoints", totalPoints != null ? totalPoints : 0);

        return result;
    }

    /**
     * 获取用户签到历史
     */
    public List<DailyCheckIn> getCheckInHistory(Long userId) {
        return dailyCheckInRepository.findByUserIdOrderByCheckDateDesc(userId);
    }
}
