package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "blind_box_question")
public class BlindBoxQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "question", nullable = false)
    private String question; // 问题描述，如"包装破损的电池"
    
    @Column(name = "category", nullable = false)
    private String category; // 正确分类
    
    @Column(name = "tip")
    private String tip; // 分类小贴士
    
    @Column(name = "difficulty")
    private Integer difficulty; // 难度等级：1-初级，2-中级，3-高级
    
    // Constructors
    public BlindBoxQuestion() {}
    
    public BlindBoxQuestion(String question, String category, String tip, Integer difficulty) {
        this.question = question;
        this.category = category;
        this.tip = tip;
        this.difficulty = difficulty;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getQuestion() {
        return question;
    }
    
    public void setQuestion(String question) {
        this.question = question;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getTip() {
        return tip;
    }
    
    public void setTip(String tip) {
        this.tip = tip;
    }
    
    public Integer getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }
    
    @Override
    public String toString() {
        return "BlindBoxQuestion{" +
                "id=" + id +
                ", question='" + question + '\'' +
                ", category='" + category + '\'' +
                ", tip='" + tip + '\'' +
                ", difficulty=" + difficulty +
                '}';
    }
}