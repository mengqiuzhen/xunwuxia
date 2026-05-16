package com.example.shiwuxunling;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class RoleSelectionActivity extends AppCompatActivity {
    
    private CardView finderCard, seekerCard;
    private Button confirmButton;
    private int selectedRole = -1; // 0: 拾取者, 1: 寻找者
    
    private static final String PREFS_NAME = "UserPrefs";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_FIRST_LAUNCH = "first_launch";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);
        
        initViews();
        setupListeners();
        loadLastRole(); // 加载上次选择的角色作为默认选择
    }
    
    private void initViews() {
        finderCard = findViewById(R.id.finderCard);
        seekerCard = findViewById(R.id.seekerCard);
        confirmButton = findViewById(R.id.confirmButton);
        
        confirmButton.setEnabled(false);
        confirmButton.setAlpha(0.5f);
    }
    
    private void setupListeners() {
        finderCard.setOnClickListener(v -> selectRole(0, finderCard, seekerCard));
        seekerCard.setOnClickListener(v -> selectRole(1, seekerCard, finderCard));
        
        confirmButton.setOnClickListener(v -> {
            if (selectedRole != -1) {
                saveUserRole(selectedRole);
                navigateToMain();
            }
        });
    }
    
    private void selectRole(int role, CardView selectedCard, CardView unselectedCard) {
        selectedRole = role;
        
        // 更新卡片样式
        selectedCard.setCardElevation(12f);
        selectedCard.setCardBackgroundColor(getResources().getColor(android.R.color.holo_blue_light));
        
        unselectedCard.setCardElevation(4f);
        unselectedCard.setCardBackgroundColor(getResources().getColor(android.R.color.white));
        
        // 启用确认按钮
        confirmButton.setEnabled(true);
        confirmButton.setAlpha(1.0f);
    }
    
    private boolean isFirstLaunch() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_FIRST_LAUNCH, true);
    }
    
    private void saveUserRole(int role) {
        UserPreferences.saveUserRole(this, role);
    }
    
    public static int getUserRole(android.content.Context context) {
        return UserPreferences.getUserRole(context);
    }
    
    public static String getRoleString(android.content.Context context) {
        return UserPreferences.getRoleString(context);
    }
    
    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
    
    private void loadLastRole() {
        int lastRole = UserPreferences.getUserRole(this);
        
        if (lastRole != -1) {
            // 如果有上次的选择，自动选中
            if (lastRole == 0) {
                selectRole(0, finderCard, seekerCard);
            } else {
                selectRole(1, seekerCard, finderCard);
            }
        }
    }
} 