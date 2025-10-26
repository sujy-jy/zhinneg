package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.EcoProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EcoProductRepository extends JpaRepository<EcoProduct, Long> {
    
    /**
     * 根据商品名称搜索商品
     * @param productName 商品名称
     * @return 商品列表
     */
    @Query("SELECT p FROM EcoProduct p WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :productName, '%'))")
    List<EcoProduct> findByProductNameContaining(@Param("productName") String productName);
    
    /**
     * 根据品牌搜索商品
     * @param brand 品牌
     * @return 商品列表
     */
    List<EcoProduct> findByBrandContaining(String brand);
    
    /**
     * 根据分类搜索商品
     * @param category 分类
     * @return 商品列表
     */
    List<EcoProduct> findByCategory(String category);
    
    /**
     * 根据商品名称和品牌搜索商品
     * @param productName 商品名称
     * @param brand 品牌
     * @return 商品列表
     */
    @Query("SELECT p FROM EcoProduct p WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :productName, '%')) AND LOWER(p.brand) LIKE LOWER(CONCAT('%', :brand, '%'))")
    List<EcoProduct> findByProductNameContainingAndBrandContaining(@Param("productName") String productName, @Param("brand") String brand);
}