package com.example.shiwuxunling;

public class User {
    private long id;
    private String username;
    private String password;
    private String nickname;
    private String contactInfo;
    private long createTime;

    public User() {}

    public User(String username, String password, String nickname, String contactInfo) {
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.contactInfo = contactInfo;
        this.createTime = System.currentTimeMillis();
    }

    // Getters and setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
} 