package com.digitalfoodsharing.activities.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.models.ChatRoom;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private List<ChatRoom> chatRooms;
    private OnChatClickListener listener;
    private String currentUserId;   // to determine other party's name

    public interface OnChatClickListener {
        void onChatClick(ChatRoom chatRoom);
    }

    // Updated constructor to accept currentUserId
    public ChatAdapter(List<ChatRoom> chatRooms, OnChatClickListener listener, String currentUserId) {
        this.chatRooms = chatRooms;
        this.listener = listener;
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatRoom chat = chatRooms.get(position);
        holder.textViewFoodName.setText(chat.getFoodName());

        // Determine the other party's name
        String otherPartyName;
        if (currentUserId.equals(chat.getDonorId())) {
            otherPartyName = chat.getReceiverName();
        } else {
            otherPartyName = chat.getDonorName();
        }
        holder.textViewOtherParty.setText("With: " + otherPartyName);

        holder.textViewLastMessage.setText(chat.getLastMessage());
        holder.itemView.setOnClickListener(v -> listener.onChatClick(chat));
    }

    @Override
    public int getItemCount() {
        return chatRooms.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewFoodName, textViewOtherParty, textViewLastMessage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.textViewFoodName);
            textViewOtherParty = itemView.findViewById(R.id.textViewOtherParty);
            textViewLastMessage = itemView.findViewById(R.id.textViewLastMessage);
        }
    }
}