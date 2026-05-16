package com.example.shiwuxunling;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProfileActivity extends AppCompatActivity {
    
    private TextView usernameTextView;
    private EditText nicknameEditText, contactEditText;
    private Button saveButton;
    private DatabaseHelper databaseHelper;
    private UserManager userManager;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        initViews();
        setupToolbar();
        loadUserInfo();
        setupListeners();
    }
    
    private void initViews() {
        usernameTextView = findViewById(R.id.usernameTextView);
        nicknameEditText = findViewById(R.id.nicknameEditText);
        contactEditText = findViewById(R.id.contactEditText);
        saveButton = findViewById(R.id.saveButton);
        toolbar = findViewById(R.id.toolbar);
        
        databaseHelper = new DatabaseHelper(this);
        userManager = UserManager.getInstance(this);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("个人资料");
        }
    }
    
    private void loadUserInfo() {
        if (!userManager.isLoggedIn()) {
            Toast.makeText(this, "用户未登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // 显示当前用户信息
        usernameTextView.setText("用户名：" + userManager.getCurrentUsername());
        nicknameEditText.setText(userManager.getCurrentNickname());
        contactEditText.setText(userManager.getCurrentContact());
    }
    
    private void setupListeners() {
        saveButton.setOnClickListener(v -> saveUserInfo());
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    private void saveUserInfo() {
        String nickname = nicknameEditText.getText().toString().trim();
        String contact = contactEditText.getText().toString().trim();
        
        if (nickname.isEmpty()) {
            nicknameEditText.setError("昵称不能为空");
            return;
        }
        
        if (contact.isEmpty()) {
            contactEditText.setError("联系方式不能为空");
            return;
        }
        
        // 更新数据库中的用户信息
        boolean success = databaseHelper.updateUserInfo(userManager.getCurrentUserId(), nickname, contact);
        
        if (success) {
            // 更新UserManager中的信息
            User currentUser = userManager.getCurrentUser();
            if (currentUser != null) {
                currentUser.setNickname(nickname);
                currentUser.setContactInfo(contact);
                userManager.loginUser(currentUser); // 重新设置用户信息
            }
            
            Toast.makeText(this, "个人资料更新成功", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "更新失败，请重试", Toast.LENGTH_SHORT).show();
        }
    }
} 