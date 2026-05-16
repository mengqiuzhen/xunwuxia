package com.example.shiwuxunling;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    
    private EditText usernameEditText, passwordEditText;
    private Button loginButton;
    private TextView registerTextView;
    private DatabaseHelper databaseHelper;
    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        // 检查是否已登录
        userManager = UserManager.getInstance(this);
        if (userManager.isLoggedIn()) {
            startMainActivity();
            return;
        }
        
        initViews();
        setupListeners();
    }
    
    private void initViews() {
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerTextView = findViewById(R.id.registerTextView);
        
        databaseHelper = new DatabaseHelper(this);
    }
    
    private void setupListeners() {
        loginButton.setOnClickListener(v -> handleLogin());
        registerTextView.setOnClickListener(v -> startRegisterActivity());
    }
    
    private void handleLogin() {
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        
        if (username.isEmpty()) {
            usernameEditText.setError("请输入用户名");
            return;
        }
        
        if (password.isEmpty()) {
            passwordEditText.setError("请输入密码");
            return;
        }
        
        User user = databaseHelper.loginUser(username, password);
        if (user != null) {
            userManager.loginUser(user);
            Toast.makeText(this, "登录成功，欢迎 " + user.getNickname(), Toast.LENGTH_SHORT).show();
            startMainActivity();
        } else {
            Toast.makeText(this, "用户名或密码错误", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void startRegisterActivity() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }
    
    private void startMainActivity() {
        Intent intent = new Intent(this, RoleSelectionActivity.class);
        startActivity(intent);
        finish();
    }
} 