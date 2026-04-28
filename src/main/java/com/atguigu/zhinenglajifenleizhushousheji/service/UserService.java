package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Family;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.FamilyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

// 用户服务，处理用户注册、登录、家庭管理等业务逻辑
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FamilyRepository familyRepository;
    
    // 用户注册
    // 注意：社区ID为可选，如果不传则用户未绑定社区
    public User registerUser(String username, String password, Long communityId) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 创建新用户
        User user = new User(username, password);
        user.setRole("RESIDENT"); // 默认普通居民角色
        user.setCommunityId(communityId);
        user.setStatus(1); // 默认激活，可视需求改为0
        return userRepository.save(user);
    }
    
    // 用户登录
    // 注意：这里使用明文密码比较，后续需要优化为加密存储
    public User loginUser(String username, String password) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // 简单的明文密码比较 - 这里是个临时方案，后续必须改加密
            if (user.getPassword().equals(password)) {
                return user;
            }
        }
        throw new RuntimeException("用户名或密码错误");
    }
    
    // 根据ID获取用户
    public User getUserById(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        return userOptional.orElse(null);
    }
    
    // 创建家庭账户
    public Family createFamily(String familyName) {
        Family family = new Family(familyName);
        return familyRepository.save(family);
    }
    
    // 将用户添加到家庭
    // 注意：一个用户只能加入一个家庭
    public User addUserToFamily(Long userId, Long familyId) {
        Optional<User> userOptional = userRepository.findById(userId);
        Optional<Family> familyOptional = familyRepository.findById(familyId);
        
        if (userOptional.isPresent() && familyOptional.isPresent()) {
            User user = userOptional.get();
            user.setFamilyId(familyId);
            return userRepository.save(user);
        }
        
        throw new RuntimeException("用户或家庭不存在");
    }
    
    // 根据用户名获取用户
    public User getUserByUsername(String username) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        return userOptional.orElse(null);
    }

    // 更新用户信息
    // 注意：用户名修改需要额外验证，避免重复
    public User updateProfile(Long userId, User updatedUser) {
        User user = getUserById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 用户名修改逻辑 - 之前代码有bug，通过realName参数修改用户名，这里已修复
        if (updatedUser.getUsername() != null && !updatedUser.getUsername().equals(user.getUsername())) {
             if (userRepository.existsByUsername(updatedUser.getUsername())) {
                 throw new RuntimeException("用户名已存在");
             }
             user.setUsername(updatedUser.getUsername());
        }
        
        if (updatedUser.getRealName() != null) {
            user.setRealName(updatedUser.getRealName());
        }
        
        if (updatedUser.getPhoneNumber() != null) {
            user.setPhoneNumber(updatedUser.getPhoneNumber());
        }

        return userRepository.save(user);
    }

    // 更新用户社区信息
    // 社区审核通过后调用这个方法
    public void updateUserCommunity(Long userId, Long communityId) {
        User user = getUserById(userId);
        if (user != null) {
            user.setCommunityId(communityId);
            userRepository.save(user);
        }
    }
}