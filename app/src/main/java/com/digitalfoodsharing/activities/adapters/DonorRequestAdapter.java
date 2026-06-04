package com.digitalfoodsharing.activities.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.models.FoodRequest;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DonorRequestAdapter extends RecyclerView.Adapter<DonorRequestAdapter.ViewHolder> {

    private List<FoodRequest> requests;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onAccept(FoodRequest request);
        void onReject(FoodRequest request);
    }

    public DonorRequestAdapter(List<FoodRequest> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donor_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (requests == null || position >= requests.size()) return;
        FoodRequest request = requests.get(position);
        if (request == null) return;

        // Food name
        holder.textViewFoodName.setText(request.getFoodName() != null ? request.getFoodName() : "Unknown");

        // Requester name
        holder.textViewRequester.setText("Requested by: " + (request.getRequesterName() != null ? request.getRequesterName() : "Unknown"));

        // Request time
        if (request.getRequestTime() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            holder.textViewRequestTime.setText("Requested on: " + sdf.format(new Date(request.getRequestTime())));
        } else {
            holder.textViewRequestTime.setText("Requested on: Unknown");
        }

        // Quantity – optional, hide if not needed
        if (holder.textViewQuantity != null) {
            holder.textViewQuantity.setVisibility(View.GONE);
        }

        // Status chip (the TextView with id "statusChip")
        String status = request.getStatus() != null ? request.getStatus() : "pending";
        holder.statusChip.setText(status.toUpperCase());

        // Set chip background and button visibility based on status
        if ("pending".equals(status)) {
            holder.statusChip.setBackgroundColor(Color.parseColor("#FF9800")); // orange
            holder.statusChip.setTextColor(Color.WHITE);
            holder.layoutButtons.setVisibility(View.VISIBLE);
        } else if ("approved".equals(status)) {
            holder.statusChip.setBackgroundColor(Color.parseColor("#4CAF50")); // green
            holder.statusChip.setTextColor(Color.WHITE);
            holder.layoutButtons.setVisibility(View.GONE);
        } else if ("completed".equals(status)) {
            holder.statusChip.setBackgroundColor(Color.parseColor("#4CAF50")); // green
            holder.statusChip.setTextColor(Color.WHITE);
            holder.statusChip.setText("COMPLETED ✓");
            holder.layoutButtons.setVisibility(View.GONE);
        } else if ("rejected".equals(status)) {
            holder.statusChip.setBackgroundColor(Color.parseColor("#F44336")); // red
            holder.statusChip.setTextColor(Color.WHITE);
            holder.layoutButtons.setVisibility(View.GONE);
        } else {
            holder.layoutButtons.setVisibility(View.GONE);
        }

        // Button listeners
        holder.buttonAccept.setOnClickListener(v -> {
            if (listener != null) listener.onAccept(request);
        });
        holder.buttonReject.setOnClickListener(v -> {
            if (listener != null) listener.onReject(request);
        });
    }

    @Override
    public int getItemCount() {
        return requests == null ? 0 : requests.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewFoodName;
        TextView textViewRequester;
        TextView textViewRequestTime;
        TextView statusChip;          // ← matches your layout's id "statusChip"
        TextView textViewQuantity;    // optional
        LinearLayout layoutButtons;
        Button buttonAccept;
        Button buttonReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.textViewFoodName);
            textViewRequester = itemView.findViewById(R.id.textViewRequester);
            textViewRequestTime = itemView.findViewById(R.id.textViewRequestTime);
            statusChip = itemView.findViewById(R.id.statusChip);
            textViewQuantity = itemView.findViewById(R.id.textViewQuantity);
            layoutButtons = itemView.findViewById(R.id.layoutButtons);
            buttonAccept = itemView.findViewById(R.id.buttonAccept);
            buttonReject = itemView.findViewById(R.id.buttonReject);
        }
    }
}