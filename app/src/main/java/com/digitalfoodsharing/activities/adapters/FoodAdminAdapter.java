package com.digitalfoodsharing.activities.adapters;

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

public class FoodAdminAdapter extends RecyclerView.Adapter<FoodAdminAdapter.ViewHolder> {

    private List<FoodItem> foodItems;
    private OnFoodActionListener listener;

    public interface OnFoodActionListener {
        void onDeleteClick(FoodItem foodItem);
    }

    public FoodAdminAdapter(List<FoodItem> foodItems, OnFoodActionListener listener) {
        this.foodItems = foodItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodItem item = foodItems.get(position);

        holder.textViewFoodName.setText(item.getFoodName());
        holder.textViewDonor.setText("Donor: " + item.getDonorName());
        holder.textViewQuantity.setText("Quantity: " + item.getQuantity());

        String status = item.getStatus();
        holder.textViewStatus.setText(status.toUpperCase());

        if ("available".equals(status)) {
            holder.textViewStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.green));
        } else if ("requested".equals(status)) {
            holder.textViewStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.orange));
        } else {
            holder.textViewStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.gray));
        }

        holder.buttonDelete.setOnClickListener(v -> listener.onDeleteClick(item));
    }

    @Override
    public int getItemCount() {
        return foodItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewFoodName, textViewDonor, textViewQuantity, textViewStatus;
        Button buttonDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.textViewFoodName);
            textViewDonor = itemView.findViewById(R.id.textViewDonor);
            textViewQuantity = itemView.findViewById(R.id.textViewQuantity);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}