package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "upcycle_step")
public class UpcycleStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;
    @Column(name = "description", nullable = false)
    private String description;
    @Column(name = "image_url")
    private String imageUrl;

    public UpcycleStep() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Integer getStepOrder() { return stepOrder; }
    public void setStepOrder(Integer stepOrder) { this.stepOrder = stepOrder; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}