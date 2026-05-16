package com.example.shiwuxunling;

import android.content.Context;
import android.content.SharedPreferences;

public class UserPreferences {
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_CONTACT = "user_contact";
    
    public static void saveUserRole(Context context, int role) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_USER_ROLE, role);
        editor.apply();
    }
    
    public static int getUserRole(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_USER_ROLE, -1);
    }
    
    public static String getRoleString(Context context) {
        int role = getUserRole(context);
        if (role == 0) return "拾取者";
        if (role == 1) return "寻找者";
        return "未选择";
    }
    
    public static void saveUserContact(Context context, String contact) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_USER_CONTACT, contact);
        editor.apply();
    }
    
    public static String getUserContact(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_CONTACT, "");
    }
    
    public static boolean hasUserContact(Context context) {
        String contact = getUserContact(context);
        return contact != null && !contact.trim().isEmpty();
    }
} 