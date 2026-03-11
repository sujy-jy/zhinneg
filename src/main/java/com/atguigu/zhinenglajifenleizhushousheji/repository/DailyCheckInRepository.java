package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DailyCheckIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 每日签到Repository
 */
@Repository
public interface DailyCheckInRepository extends JpaRepository<DailyCheckIn, Long> {

    Optional<DailyCheckIn> findByUserIdAndCheckDate(Long userId, LocalDate checkDate);

    List<DailyCheckIn> findByUserIdOrderByCheckDateDesc(Long userId);

    @Query("SELECT c FROM DailyCheckIn c WHERE c.userId = :userId ORDER BY c.checkDate DESC LIMIT 1")
    Optional<DailyCheckIn> findLatestByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(c) FROM DailyCheckIn c WHERE c.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);

    @Query("SELECT SUM(c.pointsEarned) FROM DailyCheckIn c WHERE c.userId = :userId")
    Integer sumPointsByUserId(@Param("userId") Long userId);
}
