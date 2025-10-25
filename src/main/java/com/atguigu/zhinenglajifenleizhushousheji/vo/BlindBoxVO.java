package com.atguigu.zhinenglajifenleizhushousheji.vo;

import java.util.List;

public class BlindBoxVO {
    private Boolean success;
    private String errorMsg;
    private BlindBoxQuestion currentQuestion; // 当前题目
    private List<BlindBoxQuestion> questions; // 题目列表
    private Integer score; // 当前得分
    private Integer totalQuestions; // 总题目数
    private Integer answeredQuestions; // 已答题数
    private Boolean isCorrect; // 回答是否正确
    private String tip; // 分类小贴士
    private List<UserBadge> badges; // 用户徽章
    
    // Constructors
    public BlindBoxVO() {}
    
    // Getters and Setters
    public Boolean getSuccess() {
        return success;
    }
    
    public void setSuccess(Boolean success) {
        this.success = success;
    }
    
    public String getErrorMsg() {
        return errorMsg;
    }
    
    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }
    
    public BlindBoxQuestion getCurrentQuestion() {
        return currentQuestion;
    }
    
    public void setCurrentQuestion(BlindBoxQuestion currentQuestion) {
        this.currentQuestion = currentQuestion;
    }
    
    public List<BlindBoxQuestion> getQuestions() {
        return questions;
    }
    
    public void setQuestions(List<BlindBoxQuestion> questions) {
        this.questions = questions;
    }
    
    public Integer getScore() {
        return score;
    }
    
    public void setScore(Integer score) {
        this.score = score;
    }
    
    public Integer getTotalQuestions() {
        return totalQuestions;
    }
    
    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    
    public Integer getAnsweredQuestions() {
        return answeredQuestions;
    }
    
    public void setAnsweredQuestions(Integer answeredQuestions) {
        this.answeredQuestions = answeredQuestions;
    }
    
    public Boolean getCorrect() {
        return isCorrect;
    }
    
    public void setCorrect(Boolean correct) {
        isCorrect = correct;
    }
    
    public String getTip() {
        return tip;
    }
    
    public void setTip(String tip) {
        this.tip = tip;
    }
    
    public List<UserBadge> getBadges() {
        return badges;
    }
    
    public void setBadges(List<UserBadge> badges) {
        this.badges = badges;
    }
    
    @Override
    public String toString() {
        return "BlindBoxVO{" +
                "success=" + success +
                ", errorMsg='" + errorMsg + '\'' +
                ", currentQuestion=" + currentQuestion +
                ", questions=" + questions +
                ", score=" + score +
                ", totalQuestions=" + totalQuestions +
                ", answeredQuestions=" + answeredQuestions +
                ", isCorrect=" + isCorrect +
                ", tip='" + tip + '\'' +
                ", badges=" + badges +
                '}';
    }
    
    // Inner class for BlindBoxQuestion
    public static class BlindBoxQuestion {
        private Long id;
        private String question;
        private String category;
        private String tip;
        private Integer difficulty;
        
        public BlindBoxQuestion() {}
        
        public BlindBoxQuestion(Long id, String question, String category, String tip, Integer difficulty) {
            this.id = id;
            this.question = question;
            this.category = category;
            this.tip = tip;
            this.difficulty = difficulty;
        }
        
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
    }
    
    // Inner class for UserBadge
    public static class UserBadge {
        private Long id;
        private String userId;
        private String badgeName;
        private String badgeDescription;
        private Integer questionCount;
        
        public UserBadge() {}
        
        public UserBadge(Long id, String userId, String badgeName, String badgeDescription, Integer questionCount) {
            this.id = id;
            this.userId = userId;
            this.badgeName = badgeName;
            this.badgeDescription = badgeDescription;
            this.questionCount = questionCount;
        }
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public String getUserId() {
            return userId;
        }
        
        public void setUserId(String userId) {
            this.userId = userId;
        }
        
        public String getBadgeName() {
            return badgeName;
        }
        
        public void setBadgeName(String badgeName) {
            this.badgeName = badgeName;
        }
        
        public String getBadgeDescription() {
            return badgeDescription;
        }
        
        public void setBadgeDescription(String badgeDescription) {
            this.badgeDescription = badgeDescription;
        }
        
        public Integer getQuestionCount() {
            return questionCount;
        }
        
        public void setQuestionCount(Integer questionCount) {
            this.questionCount = questionCount;
        }
    }
}