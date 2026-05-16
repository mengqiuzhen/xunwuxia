package com.example.shiwuxunling;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    
    private EditText usernameEditText, passwordEditText, confirmPasswordEditText,
                     nicknameEditText, contactEditText;
    private Button registerButton;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        initViews();
        setupListeners();
    }
    
    private void initViews() {
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        nicknameEditText = findViewById(R.id.nicknameEditText);
        contactEditText = findViewById(R.id.contactEditText);
        registerButton = findViewById(R.id.registerButton);
        
        databaseHelper = new DatabaseHelper(this);
    }
    
    private void setupListeners() {
        registerButton.setOnClickListener(v -> handleRegister());
    }
    
    private void handleRegister() {
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();
        String nickname = nicknameEditText.getText().toString().trim();
        String contact = contactEditText.getText().toString().trim();
        
        // 验证输入
        if (username.isEmpty()) {
            usernameEditText.setError("请输入用户名");
            return;
        }
        
        if (username.length() < 3) {
            usernameEditText.setError("用户名至少3个字符");
            return;
        }
        
        if (password.isEmpty()) {
            passwordEditText.setError("请输入密码");
            return;
        }
        
        if (password.length() < 6) {
            passwordEditText.setError("密码至少6个字符");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("两次密码不一致");
            return;
        }
        
        if (nickname.isEmpty()) {
            nicknameEditText.setError("请输入昵称");
            return;
        }
        
        if (contact.isEmpty()) {
            contactEditText.setError("请输入联系方式");
            return;
        }
        
        // 检查用户名是否已存在
        if (databaseHelper.isUsernameExists(username)) {
            usernameEditText.setError("用户名已存在");
            return;
        }
        
        // 创建用户
        User user = new User(username, password, nickname, contact);
        long userId = databaseHelper.registerUser(user);
        
        if (userId > 0) {
            Toast.makeText(this, "注册成功！请登录", Toast.LENGTH_SHORT).show();
            finish(); // 返回登录界面
        } else {
            Toast.makeText(this, "注册失败，请重试", Toast.LENGTH_SHORT).show();
        }
    }
} 