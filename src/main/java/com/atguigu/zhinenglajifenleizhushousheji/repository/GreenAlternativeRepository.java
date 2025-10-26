package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GreenAlternative;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GreenAlternativeRepository extends JpaRepository<GreenAlternative, Long> {
    
    /**
     * 根据原始商品名称查找绿色替代品
     * @param originalProduct 原始商品名称
     * @return 替代品列表
     */
    @Query("SELECT ga FROM GreenAlternative ga WHERE LOWER(ga.originalProduct) = LOWER(:originalProduct)")
    List<GreenAlternative> findByOriginalProduct(@Param("originalProduct") String originalProduct);
    
    /**
     * 根据原始商品分类查找绿色替代品
     * @param originalCategory 原始商品分类
     * @return 替代品列表
     */
    @Query("SELECT ga FROM GreenAlternative ga WHERE LOWER(ga.originalCategory) = LOWER(:originalCategory)")
    List<GreenAlternative> findByOriginalCategory(@Param("originalCategory") String originalCategory);
    
    /**
     * 根据原始商品名称和分类查找绿色替代品
     * @param originalProduct 原始商品名称
     * @param originalCategory 原始商品分类
     * @return 替代品列表
     */
    @Query("SELECT ga FROM GreenAlternative ga WHERE LOWER(ga.originalProduct) = LOWER(:originalProduct) OR LOWER(ga.originalCategory) = LOWER(:originalCategory)")
    List<GreenAlternative> findByOriginalProductOrCategory(@Param("originalProduct") String originalProduct, @Param("originalCategory") String originalCategory);
    
    /**
     * 根据原始商品分类查找绿色替代品（精确匹配）
     * @param originalCategory 原始商品分类
     * @return 替代品列表
     */
    List<GreenAlternative> findByOriginalCategoryIgnoreCase(String originalCategory);
}