package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Family;
import com.atguigu.zhinenglajifenleizhushousheji.repository.UserRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.FamilyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FamilyRepository familyRepository;
    
    /**
     * 用户注册
     * 
     * @param username 用户名
     * @param password 密码
     * @param communityId 社区ID
     * @return 注册的用户
     */
    public User registerUser(String username, String password, Long communityId) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 创建新用户
        User user = new User(username, password);
        user.setRole("RESIDENT");
        user.setCommunityId(communityId);
        user.setStatus(1); // 默认激活，可视需求改为0
        return userRepository.save(user);
    }
    
    /**
     * 用户登录
     * 
     * @param username 用户名
     * @param password 密码
     * @return 登录的用户
     */
    public User loginUser(String username, String password) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            // 简单的明文密码比较
            if (user.getPassword().equals(password)) {
                return user;
            }
        }
        throw new RuntimeException("用户名或密码错误");
    }
    
    /**
     * 根据ID获取用户
     * 
     * @param id 用户ID
     * @return 用户对象
     */
    public User getUserById(Long id) {
        Optional<User> userOptional = userRepository.findById(id);
        return userOptional.orElse(null);
    }
    
    /**
     * 创建家庭账户
     * 
     * @param familyName 家庭名称
     * @return 创建的家庭账户
     */
    public Family createFamily(String familyName) {
        Family family = new Family(familyName);
        return familyRepository.save(family);
    }
    
    /**
     * 将用户添加到家庭
     * 
     * @param userId 用户ID
     * @param familyId 家庭ID
     * @return 更新后的用户
     */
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
    
    /**
     * 根据用户名获取用户
     * 
     * @param username 用户名
     * @return 用户对象
     */
    public User getUserByUsername(String username) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        return userOptional.orElse(null);
    }

    /**
     * 更新用户信息
     *
     * @param userId      用户ID
     * @param updatedUser 更新的用户信息
     * @return 更新后的用户
     */
    public User updateProfile(Long userId, User updatedUser) {
        User user = getUserById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // Only update username if explicitly intended and safe (usually not recommended to change username easily)
        // Here we assume username changes are allowed but should be careful.
        // The previous code allowed username change via "realName" parameter which was wrong.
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

    public void updateUserCommunity(Long userId, Long communityId) {
        User user = getUserById(userId);
        if (user != null) {
            user.setCommunityId(communityId);
            userRepository.save(user);
        }
    }
}