package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Region;
import com.atguigu.zhinenglajifenleizhushousheji.entity.RegionPolicy;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RegionRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.RegionPolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RegionService {
    
    @Autowired
    private RegionRepository regionRepository;
    
    @Autowired
    private RegionPolicyRepository regionPolicyRepository;
    
    public List<Region> getAllRegions() {
        return regionRepository.findAll();
    }
    
    public List<Region> getAllActiveRegions() {
        return regionRepository.findAllActive();
    }
    
    public Optional<Region> getRegionById(Long id) {
        return regionRepository.findById(id);
    }
    
    public Optional<Region> getRegionByName(String name) {
        return regionRepository.findByRegionName(name);
    }
    
    @Transactional
    public Region createRegion(Region region) {
        if (regionRepository.existsByRegionName(region.getRegionName())) {
            throw new RuntimeException("区域名称已存在");
        }
        region.setCreatedAt(LocalDateTime.now());
        region.setStatus(1);
        return regionRepository.save(region);
    }
    
    @Transactional
    public Region updateRegion(Long id, Region region) {
        Region existingRegion = regionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("区域不存在"));
        
        if (!existingRegion.getRegionName().equals(region.getRegionName()) 
            && regionRepository.existsByRegionName(region.getRegionName())) {
            throw new RuntimeException("区域名称已存在");
        }
        
        existingRegion.setRegionName(region.getRegionName());
        existingRegion.setClassificationRule(region.getClassificationRule());
        return regionRepository.save(existingRegion);
    }
    
    @Transactional
    public void deleteRegion(Long id) {
        regionPolicyRepository.deleteByRegionId(id);
        regionRepository.deleteById(id);
    }
    
    @Transactional
    public Region updateRegionStatus(Long id, Integer status) {
        Region region = regionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("区域不存在"));
        region.setStatus(status);
        return regionRepository.save(region);
    }
    
    @Transactional
    public Region updateRegionPolicy(Long id, String policyDocument, String policyVersion, Long updatedBy) {
        Region region = regionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("区域不存在"));
        
        region.setPolicyDocument(policyDocument);
        region.setPolicyVersion(policyVersion);
        region.setPolicyUpdatedAt(LocalDateTime.now());
        region.setPolicyUpdatedBy(updatedBy);
        
        return regionRepository.save(region);
    }
    
    public List<RegionPolicy> getRegionPolicies(Long regionId) {
        return regionPolicyRepository.findByRegionIdAndIsActiveOrderBySortOrderAsc(regionId, 1);
    }
    
    @Transactional
    public void saveRegionPolicies(Long regionId, List<RegionPolicy> policies) {
        regionPolicyRepository.deleteByRegionId(regionId);
        
        int sortOrder = 1;
        for (RegionPolicy policy : policies) {
            policy.setRegionId(regionId);
            policy.setSortOrder(sortOrder++);
            policy.setIsActive(1);
            regionPolicyRepository.save(policy);
        }
    }
    
    public Map<String, Object> getRegionInfoWithPolicies(String regionName) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<Region> regionOpt = regionRepository.findByRegionName(regionName);
        if (regionOpt.isPresent()) {
            Region region = regionOpt.get();
            result.put("regionName", region.getRegionName());
            result.put("classificationRule", region.getClassificationRule());
            result.put("policyDocument", region.getPolicyDocument());
            result.put("policyVersion", region.getPolicyVersion());
            
            List<RegionPolicy> policies = regionPolicyRepository
                .findByRegionIdAndIsActiveOrderBySortOrderAsc(region.getId(), 1);
            result.put("policies", policies);
            
            result.put("success", true);
        } else {
            result.put("success", false);
            result.put("errorMsg", "区域不存在");
        }
        
        return result;
    }
}
