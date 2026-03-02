package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Boolean existsByUsername(String username);
    List<User> findByFamilyId(Long familyId);
    long countByRoleAndStatus(String role, Integer status);
    
    // 根据社区ID和角色查询用户（例如管理员）
    List<User> findByCommunityIdAndRole(Long communityId, String role);
}