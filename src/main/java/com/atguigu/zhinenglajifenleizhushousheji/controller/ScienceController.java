package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.ScienceInfo;
import com.atguigu.zhinenglajifenleizhushousheji.service.ScienceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/science")
@CrossOrigin // 移除origins参数，使用全局CORS配置
public class ScienceController {

    @Autowired
    private ScienceService scienceService;

    /**
     * 获取最新的科普文章
     *
     * @return 科普文章列表
     */
    @GetMapping("/latest")
    public List<ScienceInfo> getLatestArticles() {
        return scienceService.getLatestScienceInfo();
    }

    /**
     * 根据分类获取科普文章
     *
     * @param category 分类
     * @return 科普文章列表
     */
    @GetMapping("/category/{category}")
    public List<ScienceInfo> getArticlesByCategory(@PathVariable String category) {
        return scienceService.getScienceInfoByCategory(category);
    }

    /**
     * 根据地区获取科普文章
     *
     * @param region 地区
     * @return 科普文章列表
     */
    @GetMapping("/region/{region}")
    public List<ScienceInfo> getArticlesByRegion(@PathVariable String region) {
        return scienceService.getScienceInfoByRegion(region);
    }

    /**
     * 标记文章为已读
     *
     * @param id 文章ID
     */
    @PostMapping("/mark-read/{id}")
    public void markAsRead(@PathVariable Long id) {
        scienceService.markRead(id);
    }

    /**
     * 每日推送
     *
     * @return 推送的科普文章
     */
    @GetMapping("/daily-push")
    public ScienceInfo dailyPush() {
        return scienceService.dailyPush();
    }
    
    /** 发布科普文章 */
    @PostMapping("/publish")
    public ScienceInfo publish(@RequestBody ScienceInfo info) {
        return scienceService.publishArticle(info);
    }
    
    /** 搜索 */
    @GetMapping("/search")
    public List<ScienceInfo> search(@RequestParam String keyword) {
        return scienceService.search(keyword);
    }
    
    /** 热门文章 */
    @GetMapping("/trending")
    public List<ScienceInfo> trending() {
        return scienceService.trending();
    }
    
    /** 点赞 */
    @PostMapping("/like/{id}")
    public void like(@PathVariable Long id) {
        scienceService.like(id);
    }

    @GetMapping("/policy/latest")
    public List<ScienceInfo> latestPolicy(@RequestParam(required = false) String region) {
        return scienceService.latestPolicy(region);
    }

    @GetMapping("/standards")
    public List<java.util.Map<String, String>> regionStandards(@RequestParam(required = false) String region) {
        return scienceService.regionStandards(region);
    }
}