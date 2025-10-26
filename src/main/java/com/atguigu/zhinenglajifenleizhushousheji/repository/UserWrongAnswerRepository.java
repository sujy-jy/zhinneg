package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.UserWrongAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserWrongAnswerRepository extends JpaRepository<UserWrongAnswer, Long> {
    
    /**
     * 根据用户ID获取错题列表
     * 
     * @param userId 用户ID
     * @return 错题列表
     */
    List<UserWrongAnswer> findByUserId(String userId);
    
    /**
     * 根据用户ID和题目ID获取错题记录
     * 
     * @param userId 用户ID
     * @param questionId 题目ID
     * @return 错题记录
     */
    UserWrongAnswer findByUserIdAndQuestionId(String userId, Long questionId);
    
    /**
     * 获取用户的错题题目ID列表
     * 
     * @param userId 用户ID
     * @return 题目ID列表
     */
    @Query("SELECT uwa.questionId FROM UserWrongAnswer uwa WHERE uwa.userId = :userId")
    List<Long> findWrongQuestionIdsByUserId(@Param("userId") String userId);
}