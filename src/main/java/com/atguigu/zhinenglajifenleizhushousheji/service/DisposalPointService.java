package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPoint;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPointType;
import com.atguigu.zhinenglajifenleizhushousheji.entity.DisposalPointLog;
import com.atguigu.zhinenglajifenleizhushousheji.repository.DisposalPointRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.DisposalPointTypeRepository;
import com.atguigu.zhinenglajifenleizhushousheji.repository.DisposalPointLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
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
public class DisposalPointService {
    
    @Autowired
    private DisposalPointRepository disposalPointRepository;
    
    @Autowired
    private DisposalPointTypeRepository disposalPointTypeRepository;
    
    @Autowired
    private DisposalPointLogRepository disposalPointLogRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public List<DisposalPoint> getAllDisposalPoints() {
        return disposalPointRepository.findAll();
    }
    
    public Page<DisposalPoint> getAllDisposalPoints(Pageable pageable) {
        return disposalPointRepository.findAll(pageable);
    }
    
    public Optional<DisposalPoint> getDisposalPointById(Long id) {
        return disposalPointRepository.findById(id);
    }
    
    public List<DisposalPoint> getDisposalPointsByRegionId(Long regionId) {
        List<DisposalPoint> points = disposalPointRepository.findActiveByRegionId(regionId);
        for (DisposalPoint point : points) {
            List<DisposalPointType> types = disposalPointTypeRepository.findByPointIdAndIsActive(point.getId(), 1);
            point.setGarbageTypes(types);
        }
        return points;
    }
    
    public List<DisposalPoint> getDisposalPointsByCommunityId(Long communityId) {
        List<DisposalPoint> points = disposalPointRepository.findActiveByCommunityId(communityId);
        for (DisposalPoint point : points) {
            List<DisposalPointType> types = disposalPointTypeRepository.findByPointIdAndIsActive(point.getId(), 1);
            point.setGarbageTypes(types);
        }
        return points;
    }
    
    public Page<DisposalPoint> getDisposalPointsByRegionId(Long regionId, Pageable pageable) {
        return disposalPointRepository.findByRegionIdOrderByCreatedAtDesc(regionId, pageable);
    }
    
    public Page<DisposalPoint> getDisposalPointsByCommunityId(Long communityId, Pageable pageable) {
        return disposalPointRepository.findByCommunityIdOrderByCreatedAtDesc(communityId, pageable);
    }
    
    @Transactional
    public DisposalPoint createDisposalPoint(DisposalPoint point, List<DisposalPointType> types, Long operatorId, String operatorName) {
        point.setCreatedAt(LocalDateTime.now());
        point.setStatus(1);
        point.setCurrentLoad(0.0);
        
        DisposalPoint savedPoint = disposalPointRepository.save(point);
        
        if (types != null && !types.isEmpty()) {
            for (DisposalPointType type : types) {
                type.setPointId(savedPoint.getId());
                type.setIsActive(1);
                type.setCurrentLoad(0.0);
                disposalPointTypeRepository.save(type);
            }
        }
        
        createLog(savedPoint.getId(), operatorId, operatorName, "CREATE", null, point, "创建投放点");
        
        return savedPoint;
    }
    
    @Transactional
    public DisposalPoint updateDisposalPoint(Long id, DisposalPoint point, Long operatorId, String operatorName) {
        DisposalPoint existingPoint = disposalPointRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("投放点不存在"));
        
        String oldValue = toJson(existingPoint);
        
        existingPoint.setPointName(point.getPointName());
        existingPoint.setAddress(point.getAddress());
        existingPoint.setLongitude(point.getLongitude());
        existingPoint.setLatitude(point.getLatitude());
        existingPoint.setOperatingHours(point.getOperatingHours());
        existingPoint.setManagerName(point.getManagerName());
        existingPoint.setManagerPhone(point.getManagerPhone());
        existingPoint.setCapacity(point.getCapacity());
        existingPoint.setImageUrl(point.getImageUrl());
        
        DisposalPoint savedPoint = disposalPointRepository.save(existingPoint);
        
        createLog(id, operatorId, operatorName, "UPDATE", oldValue, savedPoint, "更新投放点信息");
        
        return savedPoint;
    }
    
    @Transactional
    public void deleteDisposalPoint(Long id, Long operatorId, String operatorName) {
        DisposalPoint point = disposalPointRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("投放点不存在"));
        
        disposalPointTypeRepository.deleteByPointId(id);
        disposalPointRepository.deleteById(id);
        
        createLog(id, operatorId, operatorName, "DELETE", point, null, "删除投放点");
    }
    
    @Transactional
    public DisposalPoint updateDisposalPointStatus(Long id, Integer status, Long operatorId, String operatorName) {
        DisposalPoint point = disposalPointRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("投放点不存在"));
        
        Integer oldStatus = point.getStatus();
        point.setStatus(status);
        
        DisposalPoint savedPoint = disposalPointRepository.save(point);
        
        Map<String, Object> oldValue = new HashMap<>();
        oldValue.put("status", oldStatus);
        Map<String, Object> newValue = new HashMap<>();
        newValue.put("status", status);
        
        createLog(id, operatorId, operatorName, "STATUS_CHANGE", oldValue, newValue, 
            status == 1 ? "启用投放点" : "关闭投放点");
        
        return savedPoint;
    }
    
    @Transactional
    public void updateDisposalPointTypes(Long pointId, List<DisposalPointType> types) {
        disposalPointTypeRepository.deleteByPointId(pointId);
        
        for (DisposalPointType type : types) {
            type.setPointId(pointId);
            type.setIsActive(1);
            disposalPointTypeRepository.save(type);
        }
    }
    
    @Transactional
    public void updateCurrentLoad(Long pointId, String garbageType, Double weight) {
        disposalPointTypeRepository.updateCurrentLoad(pointId, garbageType, weight);
        disposalPointRepository.updateCurrentLoad(pointId, weight);
    }
    
    public List<DisposalPointLog> getDisposalPointLogs(Long pointId) {
        return disposalPointLogRepository.findByPointIdOrderByCreatedAtDesc(pointId);
    }
    
    public Long countActiveByRegionId(Long regionId) {
        return disposalPointRepository.countActiveByRegionId(regionId);
    }
    
    public Long countActiveByCommunityId(Long communityId) {
        return disposalPointRepository.countActiveByCommunityId(communityId);
    }
    
    private void createLog(Long pointId, Long operatorId, String operatorName, 
                          String action, Object oldValue, Object newValue, String remark) {
        DisposalPointLog log = new DisposalPointLog();
        log.setPointId(pointId);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setAction(action);
        log.setOldValue(toJson(oldValue));
        log.setNewValue(toJson(newValue));
        log.setRemark(remark);
        disposalPointLogRepository.save(log);
    }
    
    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return obj.toString();
        }
    }
}
