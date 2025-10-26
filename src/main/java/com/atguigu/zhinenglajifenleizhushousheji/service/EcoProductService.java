package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.EcoProduct;
import com.atguigu.zhinenglajifenleizhushousheji.repository.EcoProductRepository;
import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;

@Service
public class EcoProductService {
    
    private static final Logger log = LoggerFactory.getLogger(EcoProductService.class);
    
    @Autowired
    private EcoProductRepository ecoProductRepository;
    
    @Autowired
    private GarbageRecordRepository garbageRecordRepository;
    
    /**
     * 根据商品名称搜索环保商品
     * 
     * @param productName 商品名称
     * @return 商品列表
     */
    public List<EcoProduct> searchProducts(String productName) {
        try {
            log.info("搜索环保商品: {}", productName);
            return ecoProductRepository.findByProductNameContaining(productName);
        } catch (Exception e) {
            log.error("搜索环保商品失败: {}", productName, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 根据商品名称和品牌搜索环保商品
     * 
     * @param productName 商品名称
     * @param brand 品牌
     * @return 商品列表
     */
    public List<EcoProduct> searchProducts(String productName, String brand) {
        try {
            log.info("搜索环保商品: {}, 品牌: {}", productName, brand);
            return ecoProductRepository.findByProductNameContainingAndBrandContaining(productName, brand);
        } catch (Exception e) {
            log.error("搜索环保商品失败: {}, 品牌: {}", productName, brand, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 获取商品的环保分析结果
     * 
     * @param product 环保商品
     * @param userId 用户ID
     * @return 分析结果
     */
    public EcoProductAnalysis analyzeProduct(EcoProduct product, String userId) {
        try {
            log.info("分析商品环保属性: {}, 用户ID: {}", product.getProductName(), userId);
            
            EcoProductAnalysis analysis = new EcoProductAnalysis();
            analysis.setProduct(product);
            
            // 计算碳排放影响
            if (product.getTotalCarbonEmission() != null) {
                analysis.setAdditionalCarbonEmission(product.getTotalCarbonEmission());
            }
            
            // 设置垃圾分类属性
            analysis.setWasteCategory(determineWasteCategory(product));
            
            // 设置处理建议
            analysis.setDisposalInstructions(product.getDisposalInstructions());
            
            // 设置包装回收信息
            analysis.setRecyclingInfo(product.getRecyclingInfo());
            
            // 获取用户历史碳足迹
            Double userCarbonFootprint = getUserTotalCarbonReduction(userId);
            analysis.setUserTotalCarbonFootprint(userCarbonFootprint);
            
            return analysis;
        } catch (Exception e) {
            log.error("分析商品环保属性失败: {}", product.getProductName(), e);
            return null;
        }
    }
    
    /**
     * 确定商品包装的垃圾分类属性
     * 
     * @param product 环保商品
     * @return 垃圾分类
     */
    private String determineWasteCategory(EcoProduct product) {
        // 根据包装信息判断垃圾分类属性
        if (product.getPackagingInfo() != null) {
            String packagingInfo = product.getPackagingInfo().toLowerCase();
            
            // 可回收垃圾
            if (packagingInfo.contains("塑料") || packagingInfo.contains("玻璃") || 
                packagingInfo.contains("金属") || packagingInfo.contains("纸") ||
                packagingInfo.contains("pet")) {
                return "可回收垃圾";
            }
            
            // 有害垃圾
            if (product.getHazardousMaterials() != null && 
                !product.getHazardousMaterials().isEmpty()) {
                return "有害垃圾";
            }
        }
        
        return "其他垃圾";
    }
    
    /**
     * 获取用户总碳减排量
     * 
     * @param userId 用户ID
     * @return 总碳减排量
     */
    private Double getUserTotalCarbonReduction(String userId) {
        try {
            List<GarbageRecord> records = garbageRecordRepository.findByUserIdOrderByCreateTimeDesc(userId);
            return records.stream()
                    .mapToDouble(record -> record.getCarbonReduction() != null ? record.getCarbonReduction() : 0.0)
                    .sum();
        } catch (Exception e) {
            log.error("获取用户碳足迹失败: {}", userId, e);
            return 0.0;
        }
    }
    
    /**
     * 保存环保商品
     * 
     * @param product 环保商品
     * @return 保存后的商品
     */
    public EcoProduct saveProduct(EcoProduct product) {
        try {
            // 计算总碳排放
            if (product.getProductionCarbonEmission() != null && product.getTransportCarbonEmission() != null) {
                product.setTotalCarbonEmission(product.getProductionCarbonEmission() + product.getTransportCarbonEmission());
            }
            
            log.info("保存环保商品: {}", product.getProductName());
            return ecoProductRepository.save(product);
        } catch (Exception e) {
            log.error("保存环保商品失败: {}", product.getProductName(), e);
            return null;
        }
    }
}