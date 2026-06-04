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

public class RequestAdminAdapter extends RecyclerView.Adapter<RequestAdminAdapter.ViewHolder> {

    private List<FoodRequest> requests;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onDeleteClick(FoodRequest request);
    }

    public RequestAdminAdapter(List<FoodRequest> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (requests == null || position >= requests.size()) return;
        FoodRequest request = requests.get(position);
        if (request == null) return;

        holder.textViewFoodName.setText(request.getFoodName() != null ? request.getFoodName() : "Unknown");
        holder.textViewRequester.setText("Requester: " + (request.getRequesterName() != null ? request.getRequesterName() : "Unknown"));
        holder.textViewDonor.setText("Donor: " + (request.getDonorName() != null ? request.getDonorName() : "Unknown"));

        if (request.getRequestTime() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            holder.textViewRequestTime.setText("Requested on: " + sdf.format(new Date(request.getRequestTime())));
        } else {
            holder.textViewRequestTime.setText("Requested on: Unknown");
        }

        String status = request.getStatus() != null ? request.getStatus() : "pending";
        holder.textViewStatus.setText(status.toUpperCase());
        switch (status) {
            case "pending":
                holder.textViewStatus.setTextColor(Color.parseColor("#FF9800"));
                break;
            case "approved":
                holder.textViewStatus.setTextColor(Color.parseColor("#4CAF50"));
                break;
            case "completed":
                holder.textViewStatus.setTextColor(Color.parseColor("#4CAF50"));
                break;
            case "rejected":
                holder.textViewStatus.setTextColor(Color.parseColor("#F44336"));
                break;
        }

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(request);
        });
    }

    @Override
    public int getItemCount() {
        return requests == null ? 0 : requests.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewFoodName, textViewDonor, textViewRequester, textViewRequestTime, textViewStatus;
        Button buttonDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.textViewFoodName);
            textViewDonor = itemView.findViewById(R.id.textViewDonor);
            textViewRequester = itemView.findViewById(R.id.textViewRequester);
            textViewRequestTime = itemView.findViewById(R.id.textViewRequestTime);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}