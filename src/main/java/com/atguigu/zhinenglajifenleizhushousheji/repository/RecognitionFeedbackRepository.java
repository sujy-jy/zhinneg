package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.RecognitionFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 识别反馈数据访问层
 */
@Repository
public interface RecognitionFeedbackRepository extends JpaRepository<RecognitionFeedback, Long> {
    
    /**
     * 根据用户ID查询反馈记录
     */
    List<RecognitionFeedback> findByUserIdOrderByCreateTimeDesc(String userId);
    
    /**
     * 分页查询用户的反馈记录
     */
    Page<RecognitionFeedback> findByUserIdOrderByCreateTimeDesc(String userId, Pageable pageable);
    
    /**
     * 根据垃圾名称查询反馈记录
     */
    List<RecognitionFeedback> findByGarbageNameOrderByCreateTimeDesc(String garbageName);
    
    /**
     * 查询特定垃圾的反馈统计
     */
    @Query("SELECT rf.garbageName, rf.aiCategory, COUNT(rf), SUM(CASE WHEN rf.isCorrect = true THEN 1 ELSE 0 END) " +
           "FROM RecognitionFeedback rf WHERE rf.garbageName = :garbageName GROUP BY rf.garbageName, rf.aiCategory")
    List<Object[]> getFeedbackStatsByGarbageName(@Param("garbageName") String garbageName);
    
    /**
     * 查询所有垃圾的准确率统计
     */
    @Query("SELECT rf.garbageName, rf.aiCategory, COUNT(rf) as total, " +
           "SUM(CASE WHEN rf.isCorrect = true THEN 1 ELSE 0 END) as correct " +
           "FROM RecognitionFeedback rf GROUP BY rf.garbageName, rf.aiCategory " +
           "HAVING COUNT(rf) >= :minSamples ORDER BY COUNT(rf) DESC")
    List<Object[]> getAllFeedbackAccuracyStats(@Param("minSamples") Long minSamples);
    
    /**
     * 查询特定分类的错误反馈（用于学习优化）
     */
    @Query("SELECT rf FROM RecognitionFeedback rf WHERE rf.aiCategory = :category AND rf.isCorrect = false " +
           "AND rf.correctCategory IS NOT NULL ORDER BY rf.createTime DESC")
    List<RecognitionFeedback> findIncorrectFeedbackByCategory(@Param("category") String category);
    
    /**
     * 查询未处理的反馈记录
     */
    List<RecognitionFeedback> findByProcessedFalseOrderByCreateTimeAsc();
    
    /**
     * 查询时间范围内的反馈记录
     */
    List<RecognitionFeedback> findByCreateTimeBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据图片哈希查询反馈记录
     */
    Optional<RecognitionFeedback> findByImageHash(String imageHash);
    
    /**
     * 统计用户的反馈数量
     */
    Long countByUserId(String userId);
    
    /**
     * 统计用户的正确反馈数量
     */
    @Query("SELECT COUNT(rf) FROM RecognitionFeedback rf WHERE rf.userId = :userId AND rf.isCorrect = true")
    Long countCorrectFeedbackByUserId(@Param("userId") String userId);
    
    /**
     * 获取用户的反馈准确率
     */
    @Query("SELECT COALESCE(AVG(CASE WHEN rf.isCorrect = true THEN 1.0 ELSE 0.0 END), 0.0) " +
           "FROM RecognitionFeedback rf WHERE rf.userId = :userId")
    Double getUserFeedbackAccuracy(@Param("userId") String userId);
    
    /**
     * 查询高频错误识别的垃圾（错误率超过阈值的垃圾）
     */
    @Query("SELECT rf.garbageName, rf.aiCategory, " +
           "COUNT(rf) as total, " +
           "SUM(CASE WHEN rf.isCorrect = false THEN 1 ELSE 0 END) as incorrect " +
           "FROM RecognitionFeedback rf GROUP BY rf.garbageName, rf.aiCategory " +
           "HAVING COUNT(rf) >= :minSamples AND " +
           "(SUM(CASE WHEN rf.isCorrect = false THEN 1 ELSE 0 END) * 1.0 / COUNT(rf)) > :errorThreshold " +
           "ORDER BY (SUM(CASE WHEN rf.isCorrect = false THEN 1 ELSE 0 END) * 1.0 / COUNT(rf)) DESC")
    List<Object[]> findHighErrorRateGarbage(@Param("minSamples") Long minSamples, @Param("errorThreshold") Double errorThreshold);
    
    /**
     * 查询特定垃圾在特定时间范围内的反馈
     */
    @Query("SELECT rf FROM RecognitionFeedback rf WHERE rf.garbageName = :garbageName " +
           "AND rf.createTime BETWEEN :start AND :end ORDER BY rf.createTime DESC")
    List<RecognitionFeedback> findByGarbageNameAndTimeRange(@Param("garbageName") String garbageName,
                                                            @Param("start") LocalDateTime start,
                                                            @Param("end") LocalDateTime end);
    
    /**
     * 获取全局识别准确率
     */
    @Query("SELECT COALESCE(AVG(CASE WHEN rf.isCorrect = true THEN 1.0 ELSE 0.0 END), 0.0) " +
           "FROM RecognitionFeedback rf")
    Double getGlobalAccuracy();
    
    /**
     * 获取各分类的识别准确率统计
     */
    @Query("SELECT rf.aiCategory, COUNT(rf), SUM(CASE WHEN rf.isCorrect = true THEN 1 ELSE 0 END) " +
           "FROM RecognitionFeedback rf GROUP BY rf.aiCategory")
    List<Object[]> getAccuracyByCategory();
}
