package com.example.shiwuxunling;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {
    
    private TextView titleTextView, descriptionTextView, categoryTextView, 
                     locationTextView, contactTextView, typeTextView, timeTextView;
    private ImageView itemImageView;
    private Button contactButton, deleteButton;
    private DatabaseHelper databaseHelper;
    private Item currentItem;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        
        initViews();
        setupToolbar();
        loadItemDetails();
        setupListeners();
    }
    
    private void initViews() {
        titleTextView = findViewById(R.id.titleTextView);
        descriptionTextView = findViewById(R.id.descriptionTextView);
        categoryTextView = findViewById(R.id.categoryTextView);
        locationTextView = findViewById(R.id.locationTextView);
        contactTextView = findViewById(R.id.contactTextView);
        typeTextView = findViewById(R.id.typeTextView);
        timeTextView = findViewById(R.id.timeTextView);
        itemImageView = findViewById(R.id.itemImageView);
        contactButton = findViewById(R.id.contactButton);
        deleteButton = findViewById(R.id.deleteButton);
        toolbar = findViewById(R.id.toolbar);
        
        databaseHelper = new DatabaseHelper(this);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("物品详情");
        }
    }
    
    private void loadItemDetails() {
        long itemId = getIntent().getLongExtra("item_id", -1);
        if (itemId != -1) {
            currentItem = databaseHelper.getItem(itemId);
            if (currentItem != null) {
                displayItemDetails();
            } else {
                Toast.makeText(this, "物品不存在", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }
    
    private void displayItemDetails() {
        titleTextView.setText(currentItem.getTitle());
        descriptionTextView.setText(currentItem.getDescription());
        categoryTextView.setText(currentItem.getCategory());
        locationTextView.setText(currentItem.getLocation());
        contactTextView.setText(currentItem.getContactInfo());
        
        // 显示类型
        String typeText = currentItem.getType() == 0 ? "丢失物品" : "拾取物品";
        if (currentItem.getStatus() == 1) {
            typeText += " (已解决)";
        }
        typeTextView.setText(typeText);
        
        // 设置类型颜色
        int typeColor;
        if (currentItem.getStatus() == 1) {
            typeColor = getResources().getColor(android.R.color.darker_gray);
        } else {
            typeColor = currentItem.getType() == 0 ? 
                getResources().getColor(android.R.color.holo_red_light) :
                getResources().getColor(android.R.color.holo_green_light);
        }
        typeTextView.setTextColor(typeColor);
        
        // 显示时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.getDefault());
        timeTextView.setText(sdf.format(new Date(currentItem.getTimestamp())));
        
        // 显示图片
        if (currentItem.getImageUri() != null && !currentItem.getImageUri().isEmpty()) {
            File imageFile = new File(currentItem.getImageUri());
            if (imageFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(currentItem.getImageUri());
                if (bitmap != null) {
                    itemImageView.setImageBitmap(bitmap);
                    itemImageView.setVisibility(ImageView.VISIBLE);
                } else {
                    itemImageView.setVisibility(ImageView.GONE);
                }
            } else {
                itemImageView.setVisibility(ImageView.GONE);
            }
        } else {
            itemImageView.setVisibility(ImageView.GONE);
        }
        
        // 设置联系按钮文字
        String buttonText = currentItem.getType() == 0 ? "联系失主" : "联系拾取者";
        contactButton.setText(buttonText);
        
        // 检查是否显示删除按钮 - 只有发布者本人才能看到删除按钮
        UserManager userManager = UserManager.getInstance(this);
        long currentUserId = userManager.getCurrentUserId();
        
        if (currentUserId != -1 && databaseHelper.isItemOwnedByUser(currentItem.getId(), currentUserId)) {
            deleteButton.setVisibility(View.VISIBLE);
            // 根据物品类型和状态设置更明确的按钮文字
            if (currentItem.getStatus() == 1) {
                deleteButton.setText("已解决");
                deleteButton.setEnabled(false);
            } else if (currentItem.getType() == 0) {
                deleteButton.setText("标记为已找到");
            } else {
                deleteButton.setText("标记为已归还");
            }
        } else {
            deleteButton.setVisibility(View.GONE);
        }
    }
    
    private void setupListeners() {
        contactButton.setOnClickListener(v -> handleContact());
        deleteButton.setOnClickListener(v -> handleDelete());
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    private void handleContact() {
        String contactInfo = currentItem.getContactInfo();
        
        // 检查是否是手机号
        if (contactInfo.matches("^1[3-9]\\d{9}$")) {
            // 是手机号，直接拨打
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + contactInfo));
            startActivity(callIntent);
        } else {
            // 不是手机号，复制到剪贴板
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("联系方式", contactInfo);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "联系方式已复制到剪贴板", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleDelete() {
        if (currentItem.getStatus() == 1) {
            Toast.makeText(this, "该物品已标记为已解决", Toast.LENGTH_SHORT).show();
            return;
        }
        
        final String deleteTitle;
        final String deleteMessage;
        final String deleteAction;
        final String successMessage;
        
        if (currentItem.getType() == 0) {
            // 丢失物品
            deleteTitle = "确认标记为已找到";
            deleteMessage = "您确定已经找到了这个物品吗？\n\n标记后该信息将显示为已解决状态，其他用户仍可查看但知道已解决。\n\n注意：只有您本人可以标记自己发布的信息。";
            deleteAction = "确认找到了";
            successMessage = "已标记为找到，恭喜找回物品！";
        } else {
            // 拾取物品
            deleteTitle = "确认标记为已归还";
            deleteMessage = "您确定已经将物品归还给失主了吗？\n\n标记后该信息将显示为已解决状态，其他用户仍可查看但知道已解决。\n\n注意：只有您本人可以标记自己发布的信息。";
            deleteAction = "确认已归还";
            successMessage = "已标记为已归还，感谢您的善举！";
        }
        
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(deleteTitle);
        builder.setMessage(deleteMessage);
        
        builder.setPositiveButton(deleteAction, (dialog, which) -> {
            boolean success = databaseHelper.updateItemStatus(currentItem.getId(), 1);
            if (success) {
                Toast.makeText(this, successMessage, Toast.LENGTH_LONG).show();
                // 刷新显示
                currentItem.setStatus(1);
                displayItemDetails();
            } else {
                Toast.makeText(this, "标记失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
} 