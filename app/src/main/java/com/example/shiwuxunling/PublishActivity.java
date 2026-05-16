package com.example.shiwuxunling;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.IOException;

public class PublishActivity extends AppCompatActivity {
    
    private EditText titleEditText, descriptionEditText, locationEditText, contactEditText;
    private Spinner categorySpinner;
    private RadioGroup typeRadioGroup;
    private RadioButton lostRadioButton, foundRadioButton;
    private Button publishButton, selectImageButton;
    private ImageView selectedImageView;
    private DatabaseHelper databaseHelper;
    private Toolbar toolbar;
    private TextView roleGuideText;
    
    private int userRole = -1; // 0: 拾取者, 1: 寻找者
    private String selectedImagePath = "";
    private File currentPhotoFile;
    
    // Activity Result Launchers
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish);
        
        userRole = getIntent().getIntExtra("user_role", -1);
        
        initActivityResultLaunchers();
        initViews();
        setupToolbar();
        setupSpinner();
        setupRoleBasedUI();
        setupListeners();
    }
    
    private void initActivityResultLaunchers() {
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && currentPhotoFile != null) {
                    Uri photoUri = ImageUtils.getUriForFile(this, currentPhotoFile);
                    Bitmap compressedBitmap = ImageUtils.compressBitmap(this, photoUri, 800, 600);
                    if (compressedBitmap != null) {
                        selectedImageView.setImageBitmap(compressedBitmap);
                        selectedImagePath = ImageUtils.saveImageToInternalStorage(this, compressedBitmap);
                        selectedImageView.setVisibility(ImageView.VISIBLE);
                    }
                }
            }
        );
        
        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImage = result.getData().getData();
                    if (selectedImage != null) {
                        Bitmap compressedBitmap = ImageUtils.compressBitmap(this, selectedImage, 800, 600);
                        if (compressedBitmap != null) {
                            selectedImageView.setImageBitmap(compressedBitmap);
                            selectedImagePath = ImageUtils.saveImageToInternalStorage(this, compressedBitmap);
                            selectedImageView.setVisibility(ImageView.VISIBLE);
                        }
                    }
                }
            }
        );
        
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    showImagePickerDialog();
                } else {
                    Toast.makeText(this, "需要相机权限才能拍照", Toast.LENGTH_SHORT).show();
                }
            }
        );
    }
    
    private void initViews() {
        titleEditText = findViewById(R.id.titleEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        locationEditText = findViewById(R.id.locationEditText);
        contactEditText = findViewById(R.id.contactEditText);
        categorySpinner = findViewById(R.id.categorySpinner);
        typeRadioGroup = findViewById(R.id.typeRadioGroup);
        lostRadioButton = findViewById(R.id.lostRadioButton);
        foundRadioButton = findViewById(R.id.foundRadioButton);
        publishButton = findViewById(R.id.publishButton);
        selectImageButton = findViewById(R.id.selectImageButton);
        selectedImageView = findViewById(R.id.selectedImageView);
        toolbar = findViewById(R.id.toolbar);
        roleGuideText = findViewById(R.id.roleGuideText);
        
        databaseHelper = new DatabaseHelper(this);
        
        // 自动填充联系方式但保持可编辑
        UserManager userManager = UserManager.getInstance(this);
        String userContact = userManager.getCurrentContact();
        contactEditText.setText(userContact);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }
    
    private void setupRoleBasedUI() {
        if (userRole == 0) { // 拾取者 - 捡到东西的人
            // 预设为发布拾取信息
            foundRadioButton.setChecked(true);
            lostRadioButton.setEnabled(false);
            toolbar.setTitle("发布拾取信息");
            roleGuideText.setText("您是拾取者，请上传捡到的物品图片和详细信息，失主会根据您的注册联系方式联系您");
            locationEditText.setHint("请输入拾取地点");
        } else if (userRole == 1) { // 寻找者 - 丢失物品的人
            // 预设为发布丢失信息
            lostRadioButton.setChecked(true);
            foundRadioButton.setEnabled(false);
            toolbar.setTitle("发布丢失信息");
            roleGuideText.setText("您是寻找者，请上传丢失物品的图片和详细信息，拾取者会根据您的注册联系方式联系您");
            locationEditText.setHint("请输入丢失地点");
        } else {
            // 未选择角色，显示完整选项
            lostRadioButton.setChecked(true);
            toolbar.setTitle("发布物品信息");
            roleGuideText.setText("请选择物品类型并填写相关信息，联系方式已自动填充");
        }
    }
    
    private void setupSpinner() {
        String[] categories = {"电子产品", "钱包证件", "钥匙", "衣物", "书籍文具", "其他"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
    }
    
    private void setupListeners() {
        publishButton.setOnClickListener(v -> publishItem());
        selectImageButton.setOnClickListener(v -> checkPermissionAndSelectImage());
    }
    
    private void checkPermissionAndSelectImage() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        } else {
            showImagePickerDialog();
        }
    }
    
    private void showImagePickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择图片")
               .setItems(new String[]{"拍照", "从相册选择"}, (dialog, which) -> {
                   if (which == 0) {
                       openCamera();
                   } else {
                       openGallery();
                   }
               });
        builder.show();
    }
    
    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            try {
                currentPhotoFile = ImageUtils.createImageFile(this);
                Uri photoURI = ImageUtils.getUriForFile(this, currentPhotoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                cameraLauncher.launch(takePictureIntent);
            } catch (IOException ex) {
                Toast.makeText(this, "创建图片文件失败", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    private void publishItem() {
        String title = titleEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        String location = locationEditText.getText().toString().trim();
        String contact = contactEditText.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();
        
        if (title.isEmpty() || location.isEmpty() || contact.isEmpty()) {
            Toast.makeText(this, "请填写必填项", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 如果是拾取者，建议上传图片
        if (userRole == 0 && selectedImagePath.isEmpty()) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("建议上传图片")
                   .setMessage("上传物品图片可以帮助失主更好地识别，是否继续发布？")
                   .setPositiveButton("继续发布", (dialog, which) -> doPublishItem(title, description, category, location, contact))
                   .setNegativeButton("去上传图片", null);
            builder.show();
            return;
        }
        
        doPublishItem(title, description, category, location, contact);
    }
    
    private void doPublishItem(String title, String description, String category, String location, String contact) {
        int type = typeRadioGroup.getCheckedRadioButtonId() == R.id.lostRadioButton ? 0 : 1;
        
        // 获取当前登录用户ID
        UserManager userManager = UserManager.getInstance(this);
        long userId = userManager.getCurrentUserId();
        
        if (userId == -1) {
            Toast.makeText(this, "用户未登录，请重新登录", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Item item = new Item(title, description, category, location, contact, selectedImagePath, type);
        long result = databaseHelper.insertItem(item, userId);
        
        if (result != -1) {
            String successMessage = "";
            if (type == 0) {
                successMessage = "丢失信息发布成功！失主会主动联系您";
            } else {
                successMessage = "拾取信息发布成功！等待失主联系您";
            }
            Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "发布失败，请重试", Toast.LENGTH_SHORT).show();
        }
    }
} 