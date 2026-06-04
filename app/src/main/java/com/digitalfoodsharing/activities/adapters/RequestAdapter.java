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
import com.digitalfoodsharing.activities.models.FoodRequest;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    private List<FoodRequest> requests;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onMarkReceived(FoodRequest request);
    }

    public RequestAdapter(List<FoodRequest> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Prevent crash if list is null or position invalid
        if (requests == null || position >= requests.size()) return;

        FoodRequest request = requests.get(position);
        if (request == null) return;

        holder.textViewFoodName.setText(request.getFoodName() != null ? request.getFoodName() : "Unknown");
        holder.textViewDonor.setText("Donor: " + (request.getDonorName() != null ? request.getDonorName() : "Unknown"));

        if (request.getRequestTime() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            String requestTime = sdf.format(new Date(request.getRequestTime()));
            holder.textViewRequestTime.setText("Requested on: " + requestTime);
        } else {
            holder.textViewRequestTime.setText("Requested on: Unknown");
        }

        String status = request.getStatus() != null ? request.getStatus() : "pending";
        holder.textViewStatus.setText(status.toUpperCase());

        // Set status color and button visibility
        if ("pending".equals(status)) {
            holder.textViewStatus.setTextColor(Color.parseColor("#FF9800")); // orange
            holder.buttonReceived.setVisibility(View.GONE);
        } else if ("approved".equals(status)) {
            holder.textViewStatus.setTextColor(Color.parseColor("#4CAF50")); // green
            holder.buttonReceived.setVisibility(View.VISIBLE);
            holder.buttonReceived.setText("Mark as Received");
        } else if ("completed".equals(status)) {
            holder.textViewStatus.setTextColor(Color.parseColor("#4CAF50")); // green
            holder.buttonReceived.setVisibility(View.GONE);
            holder.textViewStatus.setText("COMPLETED ✓");
        } else if ("rejected".equals(status)) {
            holder.textViewStatus.setTextColor(Color.parseColor("#F44336")); // red
            holder.buttonReceived.setVisibility(View.GONE);
        } else {
            holder.buttonReceived.setVisibility(View.GONE);
        }

        holder.buttonReceived.setOnClickListener(v -> {
            if (listener != null) listener.onMarkReceived(request);
        });
    }

    @Override
    public int getItemCount() {
        return requests == null ? 0 : requests.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewFoodName, textViewDonor, textViewRequestTime, textViewStatus;
        Button buttonReceived;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.textViewFoodName);
            textViewDonor = itemView.findViewById(R.id.textViewDonor);
            textViewRequestTime = itemView.findViewById(R.id.textViewRequestTime);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            buttonReceived = itemView.findViewById(R.id.buttonReceived);
        }
    }
}