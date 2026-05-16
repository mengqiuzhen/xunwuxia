package com.example.shiwuxunling;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private ItemAdapter itemAdapter;
    private DatabaseHelper databaseHelper;
    private EditText searchEditText;
    private Button searchButton;
    private FloatingActionButton addFab;
    private List<Item> itemList;
    private Toolbar toolbar;
    private TextView roleIndicator;
    
    private int userRole = -1; // 0: 拾取者, 1: 寻找者

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        userRole = RoleSelectionActivity.getUserRole(this);
        
        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadItems();
    }
    
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        addFab = findViewById(R.id.addFab);
        toolbar = findViewById(R.id.toolbar);
        roleIndicator = findViewById(R.id.roleIndicator);
        
        databaseHelper = new DatabaseHelper(this);
        itemList = new ArrayList<>();
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        updateRoleDisplay();
    }
    
    private void updateRoleDisplay() {
        String roleText = "";
        String searchHint = "";
        String fabText = "";
        
        if (userRole == 0) { // 拾取者 - 捡到东西的人
            roleText = "拾取者模式 - 发布捡到的物品";
            searchHint = "搜索已发布的拾取信息...";
            fabText = "发布拾取信息";
        } else if (userRole == 1) { // 寻找者 - 丢失物品的人
            roleText = "寻找者模式 - 寻找失物";
            searchHint = "搜索拾取信息找失物...";
            fabText = "发布丢失信息";
        }
        
        if (roleIndicator != null) {
            roleIndicator.setText(roleText);
        }
        searchEditText.setHint(searchHint);
        addFab.setContentDescription(fabText);
    }
    
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        itemAdapter = new ItemAdapter(this, itemList);
        recyclerView.setAdapter(itemAdapter);
    }
    
    private void setupListeners() {
        searchButton.setOnClickListener(v -> {
            String keyword = searchEditText.getText().toString().trim();
            if (keyword.isEmpty()) {
                loadItems();
            } else {
                searchItems(keyword);
            }
        });
        
        addFab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PublishActivity.class);
            intent.putExtra("user_role", userRole);
            startActivity(intent);
        });
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_my_posts) {
            showMyPosts();
            return true;
        } else if (item.getItemId() == R.id.action_resolved_items) {
            showResolvedItems();
            return true;
        } else if (item.getItemId() == R.id.action_profile) {
            openProfile();
            return true;
        } else if (item.getItemId() == R.id.action_switch_role) {
            showRoleSwitchDialog();
            return true;
        } else if (item.getItemId() == R.id.action_refresh) {
            loadItems();
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            handleLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void showMyPosts() {
        UserManager userManager = UserManager.getInstance(this);
        if (!userManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }
        
        long userId = userManager.getCurrentUserId();
        itemList.clear();
        itemList.addAll(databaseHelper.getItemsByUserId(userId));
        
        // 使用带状态指示器的适配器
        itemAdapter = new ItemAdapter(this, itemList, true);
        recyclerView.setAdapter(itemAdapter);
        
        if (itemList.isEmpty()) {
            Toast.makeText(this, "您还没有发布过任何物品信息", Toast.LENGTH_SHORT).show();
        } else {
            String message = "显示您发布的 " + itemList.size() + " 条信息";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showRoleSwitchDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("切换身份");
        builder.setMessage("您当前是" + RoleSelectionActivity.getRoleString(this) + "，要切换身份吗？");
        
        builder.setPositiveButton("切换", (dialog, which) -> {
            Intent intent = new Intent(this, RoleSelectionActivity.class);
            // 清除首次启动标记，强制显示角色选择
            getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .edit()
                .putBoolean("first_launch", true)
                .apply();
            startActivity(intent);
            finish();
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    private void handleLogout() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("退出登录");
        builder.setMessage("确定要退出登录吗？");
        
        builder.setPositiveButton("确定", (dialog, which) -> {
            UserManager userManager = UserManager.getInstance(this);
            userManager.logoutUser();
            
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    private void loadItems() {
        itemList.clear();
        
        if (userRole == 0) {
            // 拾取者：主要查看自己发布的拾取信息，也可以看到丢失信息
            itemList.addAll(databaseHelper.getAllItems());
        } else if (userRole == 1) {
            // 寻找者：主要查看拾取信息（别人捡到的物品）
            itemList.addAll(databaseHelper.getItemsByType(1)); // 显示拾取信息
        } else {
            // 未选择角色：显示所有物品
            itemList.addAll(databaseHelper.getAllItems());
        }
        
        // 使用普通适配器（不显示状态指示器）
        itemAdapter = new ItemAdapter(this, itemList, false);
        recyclerView.setAdapter(itemAdapter);
        
        if (itemList.isEmpty()) {
            String message = "";
            if (userRole == 0) {
                message = "暂无物品信息，点击+号发布拾取信息";
            } else if (userRole == 1) {
                message = "暂无拾取信息，可能还没有人捡到您的物品";
            } else {
                message = "暂无物品信息";
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }
    
    private void searchItems(String keyword) {
        itemList.clear();
        
        if (userRole == 0) {
            // 拾取者：在所有信息中搜索
            itemList.addAll(databaseHelper.searchItems(keyword));
        } else if (userRole == 1) {
            // 寻找者：在拾取信息中搜索（寻找自己的失物）
            itemList.addAll(databaseHelper.searchItemsByType(keyword, 1));
        } else {
            // 未选择角色：在所有物品中搜索
            itemList.addAll(databaseHelper.searchItems(keyword));
        }
        
        // 使用普通适配器（不显示状态指示器）
        itemAdapter = new ItemAdapter(this, itemList, false);
        recyclerView.setAdapter(itemAdapter);
        
        if (itemList.isEmpty()) {
            Toast.makeText(this, "未找到相关物品", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showResolvedItems() {
        itemList.clear();
        // 显示所有已解决的物品
        itemList.addAll(databaseHelper.getResolvedItems());
        
        // 使用普通适配器（已解决物品不需要状态指示器）
        itemAdapter = new ItemAdapter(this, itemList, false);
        recyclerView.setAdapter(itemAdapter);
        
        if (itemList.isEmpty()) {
            Toast.makeText(this, "暂无已解决的物品信息", Toast.LENGTH_SHORT).show();
        } else {
            String message = "显示 " + itemList.size() + " 条已解决的物品信息";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }
    
    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        startActivity(intent);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        userRole = RoleSelectionActivity.getUserRole(this);
        updateRoleDisplay();
        loadItems(); // 重新加载数据，以显示新添加的物品
    }
} 