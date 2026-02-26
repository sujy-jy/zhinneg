package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.CommunityMember;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 社区成员数据访问接口
 */
@Repository
public interface CommunityMemberRepository extends JpaRepository<CommunityMember, Long> {

    /**
     * 根据社区ID查询成员列表（不分页）
     *
     * @param communityId 社区ID
     * @return 成员列表
     */
    List<CommunityMember> findByCommunityId(Long communityId);

    /**
     * 根据社区ID查询成员列表（分页）
     *
     * @param communityId 社区ID
     * @param pageable    分页参数
     * @return 成员分页列表
     */
    Page<CommunityMember> findByCommunityId(Long communityId, Pageable pageable);

    /**
     * 根据社区ID和状态查询成员列表
     *
     * @param communityId 社区ID
     * @param status      状态
     * @param pageable    分页参数
     * @return 成员分页列表
     */
    Page<CommunityMember> findByCommunityIdAndStatus(Long communityId, Integer status, Pageable pageable);

    /**
     * 根据社区ID查询待审核成员列表
     *
     * @param communityId 社区ID
     * @return 待审核成员列表
     */
    List<CommunityMember> findByCommunityIdAndStatusOrderByApplyTimeAsc(Long communityId, Integer status);

    /**
     * 根据用户ID和社区ID查询成员记录
     *
     * @param userId      用户ID
     * @param communityId 社区ID
     * @return 成员记录
     */
    Optional<CommunityMember> findByUserIdAndCommunityId(Long userId, Long communityId);

    /**
     * 查询用户是否已申请加入社区
     *
     * @param userId      用户ID
     * @param communityId 社区ID
     * @return 是否存在
     */
    boolean existsByUserIdAndCommunityId(Long userId, Long communityId);

    /**
     * 统计社区的成员数量
     *
     * @param communityId 社区ID
     * @return 成员数量
     */
    long countByCommunityId(Long communityId);

    /**
     * 统计社区指定状态的成员数量
     *
     * @param communityId 社区ID
     * @param status      状态
     * @return 成员数量
     */
    long countByCommunityIdAndStatus(Long communityId, Integer status);

    /**
     * 查询用户加入的所有社区
     *
     * @param userId 用户ID
     * @return 成员记录列表
     */
    List<CommunityMember> findByUserId(Long userId);

    /**
     * 查询用户已通过审核的社区成员记录
     *
     * @param userId 用户ID
     * @param status 状态
     * @return 成员记录列表
     */
    List<CommunityMember> findByUserIdAndStatus(Long userId, Integer status);

    /**
     * 根据社区ID和状态查询成员列表（不分页）
     *
     * @param communityId 社区ID
     * @param status      状态
     * @return 成员列表
     */
    List<CommunityMember> findByCommunityIdAndStatus(Long communityId, Integer status);

    /**
     * 删除社区成员
     *
     * @param userId      用户ID
     * @param communityId 社区ID
     */
    void deleteByUserIdAndCommunityId(Long userId, Long communityId);

    /**
     * 查询待审核成员数量
     *
     * @param communityId 社区ID
     * @param status      状态
     * @return 待审核数量
     */
    @Query("SELECT COUNT(cm) FROM CommunityMember cm WHERE cm.communityId = :communityId AND cm.status = :status")
    Long countPendingMembers(@Param("communityId") Long communityId, @Param("status") Integer status);
}
