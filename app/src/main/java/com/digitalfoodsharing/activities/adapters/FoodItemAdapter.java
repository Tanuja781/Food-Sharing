package com.digitalfoodsharing.activities.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.models.FoodItem;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FoodItemAdapter extends RecyclerView.Adapter<FoodItemAdapter.ViewHolder> {

    private List<FoodItem> foodItems;
    private OnFoodItemClickListener listener;

    public interface OnFoodItemClickListener {
        void onUpdateClick(FoodItem foodItem);
        void onDeleteClick(FoodItem foodItem);
    }

    public FoodItemAdapter(List<FoodItem> foodItems, OnFoodItemClickListener listener) {
        this.foodItems = foodItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodItem item = foodItems.get(position);

        holder.textViewFoodName.setText(item.getFoodName());
        holder.textViewQuantity.setText("Quantity: " + item.getQuantity());
        holder.textViewServes.setText("Serves: " + item.getServes() + " people");

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String expiry = sdf.format(new Date(item.getExpiryTime()));
        holder.textViewExpiry.setText("Expires: " + expiry);

        // Set status and colors
        String status = item.getStatus();

        // Check if food is expired
        if (item.isExpired()) {
            holder.textViewStatus.setText("EXPIRED");
            holder.textViewStatus.setTextColor(Color.RED);
            holder.textViewStatus.setBackgroundColor(Color.parseColor("#FFEBEE"));
            holder.buttonUpdate.setEnabled(false);
            holder.buttonUpdate.setAlpha(0.5f);
        } else if (item.isExpiringSoon()) {
            holder.textViewStatus.setText("EXPIRING SOON!");
            holder.textViewStatus.setTextColor(Color.RED);
            holder.textViewStatus.setBackgroundColor(Color.parseColor("#FFF3E0"));
            holder.buttonUpdate.setEnabled(true);
            holder.buttonUpdate.setAlpha(1f);

            // Show expiry warning text
            if (holder.textViewExpiryWarning != null) {
                holder.textViewExpiryWarning.setVisibility(View.VISIBLE);
                holder.textViewExpiryWarning.setText("⚠️ Expires in " + item.getHoursUntilExpiry() + " hours!");
                holder.textViewExpiryWarning.setTextColor(Color.RED);
            }
        } else if ("available".equals(status)) {
            holder.textViewStatus.setText("Available");
            holder.textViewStatus.setTextColor(Color.parseColor("#4CAF50"));
            holder.textViewStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.buttonUpdate.setEnabled(true);
            holder.buttonUpdate.setAlpha(1f);
            if (holder.textViewExpiryWarning != null) {
                holder.textViewExpiryWarning.setVisibility(View.GONE);
            }
        } else if ("approved".equals(status)) {
            holder.textViewStatus.setText("Approved");
            holder.textViewStatus.setTextColor(Color.parseColor("#FF9800"));
            holder.textViewStatus.setBackgroundColor(Color.parseColor("#FFF3E0"));
            holder.buttonUpdate.setEnabled(false);
            holder.buttonUpdate.setAlpha(0.5f);
            if (holder.textViewExpiryWarning != null) {
                holder.textViewExpiryWarning.setVisibility(View.GONE);
            }
        } else if ("completed".equals(status)) {
            holder.textViewStatus.setText("Completed ✓");
            holder.textViewStatus.setTextColor(Color.parseColor("#4CAF50"));
            holder.textViewStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.buttonUpdate.setEnabled(false);
            holder.buttonUpdate.setAlpha(0.5f);
            if (holder.textViewExpiryWarning != null) {
                holder.textViewExpiryWarning.setVisibility(View.GONE);
            }
        } else {
            holder.textViewStatus.setText(status.toUpperCase());
            holder.textViewStatus.setTextColor(Color.GRAY);
            holder.buttonUpdate.setEnabled(false);
            holder.buttonUpdate.setAlpha(0.5f);
        }

        holder.buttonUpdate.setOnClickListener(v -> listener.onUpdateClick(item));
        holder.buttonDelete.setOnClickListener(v -> listener.onDeleteClick(item));
    }

    @Override
    public int getItemCount() {
        return foodItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewFoodName, textViewQuantity, textViewServes, textViewExpiry, textViewStatus;
        TextView textViewExpiryWarning;
        Button buttonUpdate, buttonDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.textViewFoodName);
            textViewQuantity = itemView.findViewById(R.id.textViewQuantity);
            textViewServes = itemView.findViewById(R.id.textViewServes);
            textViewExpiry = itemView.findViewById(R.id.textViewExpiry);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            buttonUpdate = itemView.findViewById(R.id.buttonUpdate);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
            textViewExpiryWarning = itemView.findViewById(R.id.textViewExpiryWarning);
        }
    }
}