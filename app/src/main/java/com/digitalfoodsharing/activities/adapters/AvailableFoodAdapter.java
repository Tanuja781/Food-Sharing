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

public class AvailableFoodAdapter extends RecyclerView.Adapter<AvailableFoodAdapter.ViewHolder> {

    private List<FoodItem> foodItems;
    private OnFoodRequestListener listener;

    public interface OnFoodRequestListener {
        void onRequestClick(FoodItem foodItem);
    }

    public AvailableFoodAdapter(List<FoodItem> foodItems, OnFoodRequestListener listener) {
        this.foodItems = foodItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_available_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodItem item = foodItems.get(position);
        holder.textViewFoodName.setText(item.getFoodName());
        holder.textViewDonor.setText("Donor: " + item.getDonorName());
        holder.textViewQuantity.setText("Quantity: " + item.getQuantity());
        holder.textViewServes.setText("Serves: " + item.getServes() + " people");
        holder.textViewAddress.setText("Pickup: " + item.getPickupAddress());

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String expiry = sdf.format(new Date(item.getExpiryTime()));
        holder.textViewExpiry.setText("Expires: " + expiry);

        holder.buttonRequest.setOnClickListener(v -> listener.onRequestClick(item));
    }

    @Override
    public int getItemCount() {
        return foodItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewFoodName, textViewDonor, textViewQuantity, textViewServes;
        TextView textViewAddress, textViewExpiry;
        Button buttonRequest;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.textViewFoodName);
            textViewDonor = itemView.findViewById(R.id.textViewDonor);
            textViewQuantity = itemView.findViewById(R.id.textViewQuantity);
            textViewServes = itemView.findViewById(R.id.textViewServes);
            textViewAddress = itemView.findViewById(R.id.textViewAddress);
            textViewExpiry = itemView.findViewById(R.id.textViewExpiry);
            buttonRequest = itemView.findViewById(R.id.buttonRequest);
        }
    }
}