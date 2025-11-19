package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.CityGarbageDisposal;
import com.atguigu.zhinenglajifenleizhushousheji.repository.CityGarbageDisposalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CityGarbageDisposalService {

    @Autowired
    private CityGarbageDisposalRepository repository;

    public List<CityGarbageDisposal> listByCity(String city) {
        String c = (city == null || city.isEmpty()) ? "全国" : city;
        return repository.findByCityName(c);
    }

    public List<CityGarbageDisposal> findByCityAndType(String city, String type) {
        String c = (city == null || city.isEmpty()) ? "全国" : city;
        return repository.findByCityNameAndGarbageType(c, type);
    }
}