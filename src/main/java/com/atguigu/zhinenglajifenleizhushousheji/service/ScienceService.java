package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.ScienceInfo;
import com.atguigu.zhinenglajifenleizhushousheji.repository.ScienceInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;

@Service
public class ScienceService {
    
    private static final Logger log = LoggerFactory.getLogger(ScienceService.class);
    
    @Autowired
    private ScienceInfoRepository scienceInfoRepository;
    
    /**
     * 获取最新的科普信息
     *
     * @return 科普信息列表
     */
    public List<ScienceInfo> getLatestScienceInfo() {
        try {
            return scienceInfoRepository.findLatestScienceInfo();
        } catch (Exception e) {
            log.error("获取最新科普信息失败", e);
            throw e;
        }
    }
    
    /** 发布科普文章 */
    public ScienceInfo publishArticle(ScienceInfo info) {
        try {
            info.setPublishTime(LocalDateTime.now());
            info.setIsRead(false);
            if (info.getViews() == null) info.setViews(0);
            if (info.getLikes() == null) info.setLikes(0);
            return scienceInfoRepository.save(info);
        } catch (Exception e) {
            log.error("发布科普文章失败", e);
            throw e;
        }
    }
    
    /** 搜索 */
    public List<ScienceInfo> search(String keyword) {
        try {
            return scienceInfoRepository.searchByKeyword(keyword);
        } catch (Exception e) {
            log.error("搜索科普文章失败", e);
            throw e;
        }
    }
    
    /** 热门 */
    public List<ScienceInfo> trending() {
        try {
            return scienceInfoRepository.findTrending();
        } catch (Exception e) {
            log.error("获取热门科普文章失败", e);
            throw e;
        }
    }
    
    /** 点赞 */
    public void like(Long id) {
        try {
            ScienceInfo s = scienceInfoRepository.findById(id).orElse(null);
            if (s != null) {
                s.setLikes((s.getLikes() == null ? 0 : s.getLikes()) + 1);
                scienceInfoRepository.save(s);
            }
        } catch (Exception e) {
            log.error("点赞失败", e);
            throw e;
        }
    }
    
    /** 标记阅读并增加浏览量 */
    public void markRead(Long id) {
        try {
            ScienceInfo s = scienceInfoRepository.findById(id).orElse(null);
            if (s != null) {
                s.setIsRead(true);
                s.setViews((s.getViews() == null ? 0 : s.getViews()) + 1);
                scienceInfoRepository.save(s);
            }
        } catch (Exception e) {
            log.error("标记为已读失败", e);
            throw e;
        }
    }
    
    /**
     * 根据分类获取科普信息
     *
     * @param category 分类
     * @return 科普信息列表
     */
    public List<ScienceInfo> getScienceInfoByCategory(String category) {
        try {
            return scienceInfoRepository.findByCategory(category);
        } catch (Exception e) {
            log.error("根据分类获取科普信息失败", e);
            throw e;
        }
    }
    
    /**
     * 根据地区获取科普信息
     *
     * @param region 地区
     * @return 科普信息列表
     */
    public List<ScienceInfo> getScienceInfoByRegion(String region) {
        try {
            return scienceInfoRepository.findByRegion(region);
        } catch (Exception e) {
            log.error("根据地区获取科普信息失败", e);
            throw e;
        }
    }
    
    /**
     * 标记为已读
     *
     * @param id 科普信息ID
     */
    public void markAsRead(Long id) {
        try {
            ScienceInfo scienceInfo = scienceInfoRepository.findById(id).orElse(null);
            if (scienceInfo != null) {
                scienceInfo.setIsRead(true);
                scienceInfoRepository.save(scienceInfo);
            }
        } catch (Exception e) {
            log.error("标记为已读失败", e);
            throw e;
        }
    }
    
    /**
     * 每日推送科普信息
     *
     * @return 推送的科普信息
     */
    public ScienceInfo dailyPush() {
        try {
            // 获取最新的未读科普信息
            List<ScienceInfo> latestInfos = scienceInfoRepository.findLatestScienceInfo();
            if (!latestInfos.isEmpty()) {
                return latestInfos.get(0);
            }
            return null;
        } catch (Exception e) {
            log.error("每日推送科普信息失败", e);
            throw e;
        }
    }

    public List<ScienceInfo> latestPolicy(String region) {
        try {
            List<ScienceInfo> list = scienceInfoRepository.findByCategory("政策");
            return list.stream()
                    .filter(s -> region == null || region.isEmpty() || "全国".equals(region) || region.equals(s.getRegion()))
                    .sorted(Comparator.comparing(ScienceInfo::getPublishTime, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                    .limit(10)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取最新政策失败", e);
            throw e;
        }
    }

    public List<Map<String, String>> regionStandards(String region) {
        try {
            String r = (region == null || region.isEmpty()) ? "全国" : region;
            return switch (r) {
                case "上海" -> List.of(
                        Map.of("category", "可回收垃圾", "definition", "适合再生利用的废纸、金属、玻璃、塑料等", "note", "执行上海地方标准，部分细分类更严格"),
                        Map.of("category", "厨余垃圾", "definition", "家庭和餐饮产业产生的食物残渣等易腐垃圾", "note", "湿垃圾称谓，要求破袋投放"),
                        Map.of("category", "有害垃圾", "definition", "含有毒有害化学物质的垃圾，如电池、荧光灯等", "note", "设专用投放点，严禁混投")
                );
                case "北京" -> List.of(
                        Map.of("category", "可回收垃圾", "definition", "可循环利用的包装与容器类", "note", "与全国标准一致，鼓励资源回收"),
                        Map.of("category", "厨余垃圾", "definition", "家庭厨余及单位食堂剩菜剩饭", "note", "倡导减量与干湿分离"),
                        Map.of("category", "有害垃圾", "definition", "对环境或人体有害的垃圾", "note", "含药品、化妆品等特殊品类")
                );
                case "深圳" -> List.of(
                        Map.of("category", "可回收垃圾", "definition", "适宜回收再利用的物品", "note", "电子类回收较普及，设智能回收柜"),
                        Map.of("category", "厨余垃圾", "definition", "易腐有机物", "note", "推广智能厨余回收设备"),
                        Map.of("category", "有害垃圾", "definition", "含重金属或有害成分的垃圾", "note", "社区专桶收集")
                );
                default -> List.of(
                        Map.of("category", "可回收垃圾", "definition", "可回收的纸、塑料、金属、玻璃等", "note", "依全国标准执行"),
                        Map.of("category", "厨余垃圾", "definition", "食物残渣与可腐垃圾", "note", "依全国标准执行"),
                        Map.of("category", "有害垃圾", "definition", "含毒有害垃圾，如电池、灯管等", "note", "依全国标准执行"),
                        Map.of("category", "其他垃圾", "definition", "不易回收且难以分解的垃圾", "note", "依全国标准执行")
                );
            };
        } catch (Exception e) {
            log.error("获取地区分类标准失败", e);
            throw e;
        }
    }
}