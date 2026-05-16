package com.example.shiwuxunling;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ViewHolder> {
    private Context context;
    private List<Item> itemList;
    private boolean showStatusIndicator; // 是否显示状态指示器

    public ItemAdapter(Context context, List<Item> itemList) {
        this.context = context;
        this.itemList = itemList;
        this.showStatusIndicator = false; // 默认不显示
    }
    
    public ItemAdapter(Context context, List<Item> itemList, boolean showStatusIndicator) {
        this.context = context;
        this.itemList = itemList;
        this.showStatusIndicator = showStatusIndicator;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item item = itemList.get(position);
        
        holder.titleTextView.setText(item.getTitle());
        holder.categoryTextView.setText(item.getCategory());
        holder.locationTextView.setText(item.getLocation());
        
        // 显示物品类型
        String typeText = item.getType() == 0 ? "丢失" : "拾取";
        holder.typeTextView.setText(typeText);
        
        // 设置类型颜色
        int typeColor = item.getType() == 0 ? 
            context.getResources().getColor(android.R.color.holo_red_light) :
            context.getResources().getColor(android.R.color.holo_green_light);
        holder.typeTextView.setTextColor(typeColor);
        
        // 显示时间
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());
        String timeText = sdf.format(new Date(item.getTimestamp()));
        holder.timeTextView.setText(timeText);
        
        // 处理已解决状态的显示
        if (showStatusIndicator && item.getStatus() == 1) {
            // 显示已解决覆盖层
            holder.resolvedOverlay.setVisibility(View.VISIBLE);
            // 主要内容置灰
            holder.contentLayout.setAlpha(0.5f);
            // 卡片样式调整
            holder.cardView.setCardElevation(2f);
        } else {
            // 隐藏覆盖层
            holder.resolvedOverlay.setVisibility(View.GONE);
            // 恢复正常透明度
            holder.contentLayout.setAlpha(1.0f);
            // 恢复正常卡片样式
            holder.cardView.setCardElevation(4f);
        }
        
        // 显示图片
        if (item.getImageUri() != null && !item.getImageUri().isEmpty()) {
            File imageFile = new File(item.getImageUri());
            if (imageFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(item.getImageUri());
                if (bitmap != null) {
                    holder.itemImageView.setImageBitmap(bitmap);
                    holder.itemImageView.setVisibility(View.VISIBLE);
                } else {
                    holder.itemImageView.setVisibility(View.GONE);
                }
            } else {
                holder.itemImageView.setVisibility(View.GONE);
            }
        } else {
            holder.itemImageView.setVisibility(View.GONE);
        }
        
        // 点击事件
        holder.cardView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("item_id", item.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public void updateItems(List<Item> newItems) {
        this.itemList = newItems;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView titleTextView, categoryTextView, locationTextView, typeTextView, timeTextView;
        ImageView itemImageView;
        View resolvedOverlay, contentLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            categoryTextView = itemView.findViewById(R.id.categoryTextView);
            locationTextView = itemView.findViewById(R.id.locationTextView);
            typeTextView = itemView.findViewById(R.id.typeTextView);
            timeTextView = itemView.findViewById(R.id.timeTextView);
            itemImageView = itemView.findViewById(R.id.itemImageView);
            resolvedOverlay = itemView.findViewById(R.id.resolvedOverlay);
            contentLayout = itemView.findViewById(R.id.contentLayout);
        }
    }
} 