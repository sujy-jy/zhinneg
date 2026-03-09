package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.LevelConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 等级配置数据访问层
 */
@Repository
public interface LevelConfigRepository extends JpaRepository<LevelConfig, Long> {

    /**
     * 根据等级编号查询配置
     * @param level 等级编号
     * @return 等级配置
     */
    Optional<LevelConfig> findByLevel(Integer level);

    /**
     * 根据等级编号和启用状态查询
     * @param level 等级编号
     * @param isEnabled 是否启用
     * @return 等级配置
     */
    Optional<LevelConfig> findByLevelAndIsEnabled(Integer level, Boolean isEnabled);

    /**
     * 查询所有启用的等级配置，按等级排序
     * @return 等级配置列表
     */
    List<LevelConfig> findAllByIsEnabledTrueOrderByLevelAsc();

    /**
     * 查询所有等级配置，按排序顺序排列
     * @return 等级配置列表
     */
    List<LevelConfig> findAllByOrderBySortOrderAsc();

    /**
     * 根据积分查找对应的等级
     * 查找满足minPoints <= totalPoints的最大等级
     * @param totalPoints 总积分
     * @return 等级配置
     */
    @Query("SELECT lc FROM LevelConfig lc WHERE lc.isEnabled = true AND lc.minPoints <= :totalPoints ORDER BY lc.level DESC")
    List<LevelConfig> findByPoints(@Param("totalPoints") Integer totalPoints);

    /**
     * 查找下一等级配置
     * @param currentLevel 当前等级
     * @return 下一等级配置
     */
    Optional<LevelConfig> findFirstByLevelGreaterThanAndIsEnabledTrueOrderByLevelAsc(Integer currentLevel);

    /**
     * 查找最高等级配置
     * @return 最高等级配置
     */
    Optional<LevelConfig> findFirstByIsEnabledTrueOrderByLevelDesc();

    /**
     * 检查等级编号是否已存在
     * @param level 等级编号
     * @return 是否存在
     */
    boolean existsByLevel(Integer level);
}
