package com.digitalfoodsharing.activities.adapters;

import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.models.User;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private List<User> users;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onDeleteClick(User user);
    }

    public UserAdapter(List<User> users, OnUserActionListener listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        holder.textViewName.setText(user.getName() != null ? user.getName() : "No name");
        holder.textViewEmail.setText(user.getEmail() != null ? user.getEmail() : "No email");
        holder.textViewPhone.setText(user.getPhone() != null ? user.getPhone() : "—");

        String role = user.getUserType();
        if (role == null || role.isEmpty()) {
            role = "unknown";
            Log.e("UserAdapter", "User " + user.getEmail() + " has null/empty userType");
        }
        holder.textViewRole.setText(role.toUpperCase());

        // Set colors and delete button based on role
        switch (role) {
            case "admin":
                holder.textViewRole.setTextColor(Color.RED);
                holder.buttonDelete.setEnabled(false);
                holder.buttonDelete.setText("Admin");
                break;
            case "donor":
                holder.textViewRole.setTextColor(Color.parseColor("#4CAF50"));
                holder.buttonDelete.setEnabled(true);
                holder.buttonDelete.setText("Delete");
                break;
            case "receiver":
                holder.textViewRole.setTextColor(Color.parseColor("#4CAF50"));
                holder.buttonDelete.setEnabled(true);
                holder.buttonDelete.setText("Delete");
                break;
            default:
                holder.textViewRole.setTextColor(Color.GRAY);
                holder.buttonDelete.setEnabled(true);
                holder.buttonDelete.setText("Delete");
        }

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(user);
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewEmail, textViewPhone, textViewRole;
        Button buttonDelete;

        public ViewHolder(@NonNull View v) {
            super(v);
            textViewName = v.findViewById(R.id.textViewName);
            textViewEmail = v.findViewById(R.id.textViewEmail);
            textViewPhone = v.findViewById(R.id.textViewPhone);
            textViewRole = v.findViewById(R.id.textViewRole);
            buttonDelete = v.findViewById(R.id.buttonDelete);
        }
    }
}