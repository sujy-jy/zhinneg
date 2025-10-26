package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenProduct;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GreenProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GreenProductService {
    
    private static final Logger log = LoggerFactory.getLogger(GreenProductService.class);
    
    @Autowired
    private GreenProductRepository greenProductRepository;
    
    /**
     * 获取所有商品
     * @return 商品列表
     */
    public List<GreenProduct> getAllProducts() {
        try {
            return greenProductRepository.findByOrderByIdAsc();
        } catch (Exception e) {
            log.error("获取商品列表失败", e);
            return List.of();
        }
    }
    
    /**
     * 根据ID获取商品
     * @param id 商品ID
     * @return 商品
     */
    public GreenProduct getProductById(Long id) {
        try {
            Optional<GreenProduct> productOptional = greenProductRepository.findById(id);
            return productOptional.orElse(null);
        } catch (Exception e) {
            log.error("获取商品 {} 失败", id, e);
            return null;
        }
    }
    
    /**
     * 保存商品
     * @param product 商品
     * @return 保存后的商品
     */
    public GreenProduct saveProduct(GreenProduct product) {
        try {
            return greenProductRepository.save(product);
        } catch (Exception e) {
            log.error("保存商品失败: {}", product.getName(), e);
            return null;
        }
    }
}