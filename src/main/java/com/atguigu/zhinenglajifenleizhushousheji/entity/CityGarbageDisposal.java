package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "city_garbage_disposal")
public class CityGarbageDisposal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "city_name", length = 64, nullable = false)
    private String cityName;

    @Column(name = "garbage_type", length = 32, nullable = false)
    private String garbageType;

    @Column(name = "disposal_method", length = 256, nullable = false)
    private String disposalMethod;

    @Column(name = "drop_points", length = 256)
    private String dropPoints;

    @Column(name = "time_window", length = 128)
    private String timeWindow;

    @Column(name = "policy_ref", length = 256)
    private String policyRef;

    @Column(name = "notes", length = 512)
    private String notes;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}