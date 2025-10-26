package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GreenProductRepository extends JpaRepository<GreenProduct, Long> {
    
    /**
     * 查找所有启用的商品
     * @return 商品列表
     */
    List<GreenProduct> findByOrderByIdAsc();
}