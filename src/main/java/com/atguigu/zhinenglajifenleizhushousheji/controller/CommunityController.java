package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.service.CommunityService;
import com.atguigu.zhinenglajifenleizhushousheji.vo.CommunityVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.atguigu.zhinenglajifenleizhushousheji.entity.Community;
import java.util.List;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/community")
@CrossOrigin
public class CommunityController {
    
    private static final Logger log = LoggerFactory.getLogger(CommunityController.class);
    
    @Autowired
    private CommunityService communityService;

    /**
     * 获取所有社区列表（用于注册选择）
     */
    @GetMapping("/list")
    public List<Community> getAllCommunities() {
        return communityService.getAllCommunities();
    }
    
    /**
     * 获取社区信息和统计数据
     * 
     * @param communityName 社区名称
     * @return 社区信息
     */
    @GetMapping("/info")
    public CommunityVO getCommunityInfo(@RequestParam String communityName) {
        try {
            log.info("获取社区 {} 的信息", communityName);
            return communityService.getCommunityInfo(communityName);
        } catch (Exception e) {
            log.error("获取社区信息失败", e);
            CommunityVO errorResult = new CommunityVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("获取社区信息失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    @GetMapping("/my")
    public CommunityVO getMyCommunity(HttpSession session) {
        Long communityId = (Long) session.getAttribute("communityId");
        if (communityId == null) {
            CommunityVO errorResult = new CommunityVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("未登录或未绑定社区");
            return errorResult;
        }
        try {
            return communityService.getCommunityInfoById(communityId);
        } catch (Exception e) {
            CommunityVO errorResult = new CommunityVO();
            errorResult.setSuccess(false);
            errorResult.setErrorMsg("获取我的社区信息失败: " + e.getMessage());
            return errorResult;
        }
    }
    
    /**
     * 获取社区环保排名
     * 
     * @param month 月份
     * @return 排名列表
     */
    @GetMapping("/ranking")
    public Object getCommunityRanking(@RequestParam String month) {
        try {
            log.info("获取 {} 月份的社区环保排名", month);
            return communityService.generateCommunityRanking(month);
        } catch (Exception e) {
            log.error("获取社区排名失败", e);
            return "获取社区排名失败: " + e.getMessage();
        }
    }

    /**
     * 根据ID获取社区详情
     *
     * @param id 社区ID
     * @return 社区详情
     */
    @GetMapping("/{id}")
    public Community getCommunityById(@PathVariable Long id) {
        try {
            log.info("获取社区 {} 的详情", id);
            return communityService.getCommunityById(id);
        } catch (Exception e) {
            log.error("获取社区详情失败", e);
            return null;
        }
    }
}