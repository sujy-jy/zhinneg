package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.EcoProduct;
import com.atguigu.zhinenglajifenleizhushousheji.service.EcoProductService;
import com.atguigu.zhinenglajifenleizhushousheji.service.EcoProductAnalysis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eco-products")
@CrossOrigin
public class EcoProductController {
    
    private static final Logger log = LoggerFactory.getLogger(EcoProductController.class);
    
    @Autowired
    private EcoProductService ecoProductService;
    
    /**
     * 搜索环保商品
     * 
     * @param productName 商品名称
     * @param brand 品牌（可选）
     * @param userId 用户ID（可选）
     * @return 商品列表及分析结果
     */
    @GetMapping("/search")
    public List<EcoProductAnalysis> searchEcoProducts(
            @RequestParam String productName,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false, defaultValue = "anonymous") String userId) {
        try {
            log.info("搜索环保商品: {}, 品牌: {}, 用户ID: {}", productName, brand, userId);
            
            List<EcoProduct> products;
            if (brand != null && !brand.isEmpty()) {
                products = ecoProductService.searchProducts(productName, brand);
            } else {
                products = ecoProductService.searchProducts(productName);
            }
            
            // 分析每个商品的环保属性
            List<EcoProductAnalysis> analyses = products.stream()
                    .map(product -> ecoProductService.analyzeProduct(product, userId))
                    .toList();
            
            return analyses;
        } catch (Exception e) {
            log.error("搜索环保商品失败: {}", productName, e);
            return List.of();
        }
    }
    
    /**
     * 添加环保商品（管理员功能）
     * 
     * @param product 环保商品信息
     * @return 保存结果
     */
    @PostMapping
    public EcoProduct addEcoProduct(@RequestBody EcoProduct product) {
        try {
            log.info("添加环保商品: {}", product.getProductName());
            return ecoProductService.saveProduct(product);
        } catch (Exception e) {
            log.error("添加环保商品失败: {}", product.getProductName(), e);
            return null;
        }
    }
}