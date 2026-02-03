package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.BlindBoxQuestion;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlindBoxQuestionRepository extends JpaRepository<BlindBoxQuestion, Long> {
    
    /**
     * 根据难度等级随机获取指定数量的题目
     * 
     * @param difficulty 难度等级
     * @param pageable 分页信息
     * @return 题目列表
     */
    @Query(value = "SELECT * FROM blind_box_question WHERE difficulty = :difficulty ORDER BY RAND()", nativeQuery = true)
    List<BlindBoxQuestion> findRandomByDifficulty(@Param("difficulty") Integer difficulty, Pageable pageable);
    
    /**
     * 根据ID列表获取题目
     * 
     * @param ids ID列表
     * @return 题目列表
     */
    List<BlindBoxQuestion> findByIdIn(List<Long> ids);
}