package com.example.shiwuxunling;

public class Item {
    private long id;
    private String title;
    private String description;
    private String category;
    private String location;
    private String contactInfo;
    private String imageUri;
    private long timestamp;
    private int type; // 0: 丢失, 1: 拾取
    private int status; // 0: 活跃, 1: 已解决

    public Item() {}

    public Item(String title, String description, String category, String location, 
                String contactInfo, String imageUri, int type) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.contactInfo = contactInfo;
        this.imageUri = imageUri;
        this.timestamp = System.currentTimeMillis();
        this.type = type;
        this.status = 0; // 默认为活跃状态
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getTypeString() {
        return type == 0 ? "丢失" : "拾取";
    }
} 