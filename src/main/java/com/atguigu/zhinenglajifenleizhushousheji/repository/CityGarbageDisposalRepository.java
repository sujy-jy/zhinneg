package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.CityGarbageDisposal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityGarbageDisposalRepository extends JpaRepository<CityGarbageDisposal, Long> {
    List<CityGarbageDisposal> findByCityName(String cityName);
    List<CityGarbageDisposal> findByCityNameAndGarbageType(String cityName, String garbageType);
}