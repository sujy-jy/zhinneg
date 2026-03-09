package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Reward;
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
 * 权益商品数据访问层
 */
@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {

    /**
     * 查询所有启用的商品
     * @return 商品列表
     */
    List<Reward> findAllByIsEnabledTrueOrderBySortOrderAsc();

    /**
     * 分页查询启用的商品
     * @param pageable 分页参数
     * @return 分页商品
     */
    Page<Reward> findAllByIsEnabledTrueOrderBySortOrderAsc(Pageable pageable);

    /**
     * 根据类型查询商品
     * @param type 商品类型
     * @return 商品列表
     */
    List<Reward> findByTypeAndIsEnabledTrueOrderBySortOrderAsc(String type);

    /**
     * 根据类型分页查询商品
     * @param type 商品类型
     * @param pageable 分页参数
     * @return 分页商品
     */
    Page<Reward> findByTypeAndIsEnabledTrueOrderBySortOrderAsc(String type, Pageable pageable);

    /**
     * 查询用户等级可兑换的商品
     * @param userLevel 用户等级
     * @return 商品列表
     */
    @Query("SELECT r FROM Reward r WHERE r.isEnabled = true AND r.levelRequired <= :userLevel ORDER BY r.sortOrder ASC")
    List<Reward> findAvailableByUserLevel(@Param("userLevel") Integer userLevel);

    /**
     * 分页查询用户等级可兑换的商品
     * @param userLevel 用户等级
     * @param pageable 分页参数
     * @return 分页商品
     */
    @Query("SELECT r FROM Reward r WHERE r.isEnabled = true AND r.levelRequired <= :userLevel ORDER BY r.sortOrder ASC")
    Page<Reward> findAvailableByUserLevel(@Param("userLevel") Integer userLevel, Pageable pageable);

    /**
     * 根据类型和等级查询商品
     * @param type 商品类型
     * @param userLevel 用户等级
     * @return 商品列表
     */
    @Query("SELECT r FROM Reward r WHERE r.isEnabled = true AND r.type = :type AND r.levelRequired <= :userLevel ORDER BY r.sortOrder ASC")
    List<Reward> findByTypeAndUserLevel(@Param("type") String type, @Param("userLevel") Integer userLevel);

    /**
     * 查询当前可兑换的商品（在时间范围内且有库存）
     * @param now 当前时间
     * @return 商品列表
     */
    @Query("SELECT r FROM Reward r WHERE r.isEnabled = true " +
           "AND (r.startTime IS NULL OR r.startTime <= :now) " +
           "AND (r.endTime IS NULL OR r.endTime >= :now) " +
           "AND (r.stock IS NULL OR r.stock > 0) " +
           "ORDER BY r.sortOrder ASC")
    List<Reward> findCurrentlyAvailable(@Param("now") LocalDateTime now);

    /**
     * 根据等级要求查询商品
     * @param levelRequired 所需等级
     * @return 商品列表
     */
    List<Reward> findByLevelRequiredAndIsEnabledTrue(Integer levelRequired);

    /**
     * 查询特定等级专属商品（只有该等级及以上可兑换）
     * @param minLevel 最低等级
     * @return 商品列表
     */
    @Query("SELECT r FROM Reward r WHERE r.isEnabled = true AND r.levelRequired >= :minLevel ORDER BY r.levelRequired ASC, r.sortOrder ASC")
    List<Reward> findByMinLevelRequired(@Param("minLevel") Integer minLevel);

    /**
     * 检查商品名称是否已存在
     * @param name 商品名称
     * @return 是否存在
     */
    boolean existsByName(String name);

    /**
     * 根据ID和启用状态查询
     * @param id 商品ID
     * @param isEnabled 是否启用
     * @return 商品
     */
    Optional<Reward> findByIdAndIsEnabledTrue(Long id);
}
