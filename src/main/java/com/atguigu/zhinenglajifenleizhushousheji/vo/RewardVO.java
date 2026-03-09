package com.atguigu.zhinenglajifenleizhushousheji.vo;

/**
 * 权益商品VO
 * 用于返回商品信息
 */
public class RewardVO {

    private Long id;
    private String name;
    private String description;
    private Integer points;
    private String type;
    private String category;
    private String imageUrl;
    private Integer stock;
    private Integer levelRequired;
    private Boolean isLimited;
    private Integer limitPerUser;
    private Integer totalExchanged;

    // 用户相关状态
    private Boolean inStock;
    private Boolean enabled;
    private Boolean levelSufficient;
    private Boolean pointsSufficient;
    private Boolean canExchange;
    private Integer currentLevel;
    private Integer availablePoints;
    private Integer userExchangeCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getLevelRequired() {
        return levelRequired;
    }

    public void setLevelRequired(Integer levelRequired) {
        this.levelRequired = levelRequired;
    }

    public Boolean getLimited() {
        return isLimited;
    }

    public void setLimited(Boolean limited) {
        isLimited = limited;
    }

    public Integer getLimitPerUser() {
        return limitPerUser;
    }

    public void setLimitPerUser(Integer limitPerUser) {
        this.limitPerUser = limitPerUser;
    }

    public Integer getTotalExchanged() {
        return totalExchanged;
    }

    public void setTotalExchanged(Integer totalExchanged) {
        this.totalExchanged = totalExchanged;
    }

    public Boolean getInStock() {
        return inStock;
    }

    public void setInStock(Boolean inStock) {
        this.inStock = inStock;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getLevelSufficient() {
        return levelSufficient;
    }

    public void setLevelSufficient(Boolean levelSufficient) {
        this.levelSufficient = levelSufficient;
    }

    public Boolean getPointsSufficient() {
        return pointsSufficient;
    }

    public void setPointsSufficient(Boolean pointsSufficient) {
        this.pointsSufficient = pointsSufficient;
    }

    public Boolean getCanExchange() {
        return canExchange;
    }

    public void setCanExchange(Boolean canExchange) {
        this.canExchange = canExchange;
    }

    public Integer getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(Integer currentLevel) {
        this.currentLevel = currentLevel;
    }

    public Integer getAvailablePoints() {
        return availablePoints;
    }

    public void setAvailablePoints(Integer availablePoints) {
        this.availablePoints = availablePoints;
    }

    public Integer getUserExchangeCount() {
        return userExchangeCount;
    }

    public void setUserExchangeCount(Integer userExchangeCount) {
        this.userExchangeCount = userExchangeCount;
    }
}
