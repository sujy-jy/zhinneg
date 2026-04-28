package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// 用户仓库接口，处理用户数据的CRUD操作
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // 根据用户名查询用户
    // 用于登录和用户信息查询
    Optional<User> findByUsername(String username);
    
    // 检查用户名是否存在
    // 用于注册时的用户名验证
    Boolean existsByUsername(String username);
    
    // 根据家庭ID查询用户
    // 用于获取家庭成员列表
    List<User> findByFamilyId(Long familyId);
    
    // 根据角色和状态统计用户数量
    // 用于后台管理统计
    long countByRoleAndStatus(String role, Integer status);
    
    // 根据社区ID和角色查询用户（例如管理员）
    // 用于社区管理，查找社区管理员
    List<User> findByCommunityIdAndRole(Long communityId, String role);
}