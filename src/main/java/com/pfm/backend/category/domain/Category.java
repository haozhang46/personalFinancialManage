package com.pfm.backend.category.domain;

public class Category {
    private Long id;
    private Long userId;
    private String name;
    private String type;
    private String icon;
    private int sortOrder;
    private java.time.LocalDateTime createdAt;

    public Category() {}

    public Category(Long id, Long userId, String name, String type, String icon, int sortOrder, java.time.LocalDateTime createdAt) {
        this.id = id; this.userId = userId; this.name = name; this.type = type;
        this.icon = icon; this.sortOrder = sortOrder; this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public java.time.LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt) { this.createdAt = createdAt; }
}
