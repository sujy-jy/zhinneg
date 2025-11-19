package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.CityGarbageDisposal;
import com.atguigu.zhinenglajifenleizhushousheji.service.CityGarbageDisposalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/science/city-disposal")
@CrossOrigin
public class CityGarbageDisposalController {

    @Autowired
    private CityGarbageDisposalService service;

    @GetMapping("/list")
    public List<CityGarbageDisposal> list(@RequestParam(required = false) String city) {
        return service.listByCity(city);
    }

    @GetMapping
    public List<CityGarbageDisposal> get(@RequestParam String city, @RequestParam String garbageType) {
        return service.findByCityAndType(city, garbageType);
    }
}