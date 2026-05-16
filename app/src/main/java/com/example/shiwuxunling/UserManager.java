package com.example.shiwuxunling;

import android.content.Context;
import android.content.SharedPreferences;

public class UserManager {
    private static final String PREF_NAME = "UserPrefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_NICKNAME = "nickname";
    private static final String KEY_CONTACT = "contact";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    
    private static UserManager instance;
    private SharedPreferences preferences;
    private Context context;
    
    private UserManager(Context context) {
        this.context = context.getApplicationContext();
        this.preferences = this.context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    public static UserManager getInstance(Context context) {
        if (instance == null) {
            instance = new UserManager(context);
        }
        return instance;
    }
    
    // 登录用户
    public void loginUser(User user) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putLong(KEY_USER_ID, user.getId());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putString(KEY_NICKNAME, user.getNickname());
        editor.putString(KEY_CONTACT, user.getContactInfo());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }
    
    // 登出用户
    public void logoutUser() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.clear();
        editor.apply();
    }
    
    // 检查是否已登录
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    // 获取当前用户ID
    public long getCurrentUserId() {
        return preferences.getLong(KEY_USER_ID, -1);
    }
    
    // 获取当前用户名
    public String getCurrentUsername() {
        return preferences.getString(KEY_USERNAME, "");
    }
    
    // 获取当前用户昵称
    public String getCurrentNickname() {
        return preferences.getString(KEY_NICKNAME, "");
    }
    
    // 获取当前用户联系方式
    public String getCurrentContact() {
        return preferences.getString(KEY_CONTACT, "");
    }
    
    // 获取当前用户信息
    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }
        
        User user = new User();
        user.setId(getCurrentUserId());
        user.setUsername(getCurrentUsername());
        user.setNickname(getCurrentNickname());
        user.setContactInfo(getCurrentContact());
        return user;
    }
} 