package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Family;
import com.atguigu.zhinenglajifenleizhushousheji.service.UserService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户注册
     * 
     * @param userVO 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public UserVO register(@RequestBody UserVO userVO) {
        try {
            User user = userService.registerUser(userVO.getUsername(), userVO.getPassword(), userVO.getCommunityId());
            userVO.setSuccess(true);
            userVO.setUserId(user.getId());
            userVO.setRole(user.getRole());
            userVO.setCommunityId(user.getCommunityId());
            userVO.setErrorMsg(null);
            return userVO;
        } catch (Exception e) {
            UserVO result = new UserVO();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }
    
    /**
     * 用户登录
     * 
     * @param userVO 用户信息
     * @param session HTTP会话
     * @return 登录结果
     */
    @PostMapping("/login")
    public UserVO login(@RequestBody UserVO userVO, HttpSession session) {
        try {
            User user = userService.loginUser(userVO.getUsername(), userVO.getPassword());
            // 将用户信息存储在会话中
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            session.setAttribute("communityId", user.getCommunityId());
            
            userVO.setSuccess(true);
            userVO.setUserId(user.getId());
            userVO.setRole(user.getRole());
            userVO.setCommunityId(user.getCommunityId());
            userVO.setErrorMsg(null);
            return userVO;
        } catch (Exception e) {
            UserVO result = new UserVO();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }
    
    /**
     * 用户登出
     * 
     * @param session HTTP会话
     * @return 登出结果
     */
    @PostMapping("/logout")
    public UserVO logout(HttpSession session) {
        session.invalidate();
        UserVO result = new UserVO();
        result.setSuccess(true);
        return result;
    }
    
    /**
     * 检查登录状态
     * 
     * @param session HTTP会话
     * @return 登录状态
     */
    @GetMapping("/status")
    public UserVO status(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");
        Long communityId = (Long) session.getAttribute("communityId");
        
        UserVO result = new UserVO();
        if (userId != null && username != null) {
            result.setSuccess(true);
            result.setUserId(userId);
            result.setUsername(username);
            result.setRole(role);
            result.setCommunityId(communityId);
        } else {
            result.setSuccess(false);
        }
        return result;
    }
    
    /**
     * 创建家庭账户
     * 
     * @param userVO 包含家庭名称的用户信息
     * @param session HTTP会话
     * @return 创建结果
     */
    @PostMapping("/family/create")
    public UserVO createFamily(@RequestBody UserVO userVO, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                throw new RuntimeException("用户未登录");
            }
            
            Family family = userService.createFamily(userVO.getFamilyName());
            
            // 将创建者添加到家庭中
            userService.addUserToFamily(userId, family.getId());
            
            userVO.setSuccess(true);
            userVO.setFamilyId(family.getId());
            userVO.setErrorMsg(null);
            return userVO;
        } catch (Exception e) {
            UserVO result = new UserVO();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }
    
    /**
     * 加入家庭账户
     * 
     * @param userVO 包含家庭ID的用户信息
     * @param session HTTP会话
     * @return 加入结果
     */
    @PostMapping("/family/join")
    public UserVO joinFamily(@RequestBody UserVO userVO, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                throw new RuntimeException("用户未登录");
            }
            
            User user = userService.addUserToFamily(userId, userVO.getFamilyId());
            
            userVO.setSuccess(true);
            userVO.setFamilyId(user.getFamilyId());
            userVO.setErrorMsg(null);
            return userVO;
        } catch (Exception e) {
            UserVO result = new UserVO();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            return result;
        }
    }
}