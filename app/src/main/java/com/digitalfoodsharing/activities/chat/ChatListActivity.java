package com.digitalfoodsharing.activities.chat;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.adapters.ChatAdapter;
import com.digitalfoodsharing.activities.models.ChatRoom;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChatListActivity extends AppCompatActivity implements ChatAdapter.OnChatClickListener {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textViewEmpty;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private List<ChatRoom> chatRooms;
    private ChatAdapter adapter;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUserId = mAuth.getCurrentUser().getUid();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerViewChats);
        progressBar = findViewById(R.id.progressBar);
        textViewEmpty = findViewById(R.id.textViewEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRooms = new ArrayList<>();
        // Updated adapter creation – pass currentUserId
        adapter = new ChatAdapter(chatRooms, this, currentUserId);
        recyclerView.setAdapter(adapter);

        loadChats();
    }

    private void loadChats() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        textViewEmpty.setVisibility(View.GONE);

        // Use a temporary list and a set to avoid duplicates
        List<ChatRoom> tempList = new ArrayList<>();
        Set<String> chatIds = new HashSet<>();

        // Query where current user is donor
        db.collection("chats")
                .whereEqualTo("donorId", currentUserId)
                .get()
                .addOnCompleteListener(task1 -> {
                    if (task1.isSuccessful()) {
                        for (QueryDocumentSnapshot doc : task1.getResult()) {
                            ChatRoom chat = doc.toObject(ChatRoom.class);
                            chat.setChatId(doc.getId());
                            if (!chatIds.contains(chat.getChatId())) {
                                chatIds.add(chat.getChatId());
                                tempList.add(chat);
                            }
                        }
                    }
                    // Query where current user is receiver
                    db.collection("chats")
                            .whereEqualTo("receiverId", currentUserId)
                            .get()
                            .addOnCompleteListener(task2 -> {
                                progressBar.setVisibility(View.GONE);
                                if (task2.isSuccessful()) {
                                    for (QueryDocumentSnapshot doc : task2.getResult()) {
                                        ChatRoom chat = doc.toObject(ChatRoom.class);
                                        chat.setChatId(doc.getId());
                                        if (!chatIds.contains(chat.getChatId())) {
                                            chatIds.add(chat.getChatId());
                                            tempList.add(chat);
                                        }
                                    }
                                    chatRooms.clear();
                                    chatRooms.addAll(tempList);
                                    // Sort by lastMessageTime descending
                                    chatRooms.sort((c1, c2) -> Long.compare(c2.getLastMessageTime(), c1.getLastMessageTime()));
                                    if (chatRooms.isEmpty()) {
                                        textViewEmpty.setVisibility(View.VISIBLE);
                                        recyclerView.setVisibility(View.GONE);
                                    } else {
                                        textViewEmpty.setVisibility(View.GONE);
                                        recyclerView.setVisibility(View.VISIBLE);
                                        adapter.notifyDataSetChanged();
                                    }
                                } else {
                                    Toast.makeText(ChatListActivity.this, "Error loading chats", Toast.LENGTH_SHORT).show();
                                    textViewEmpty.setVisibility(View.VISIBLE);
                                }
                            });
                });
    }

    @Override
    public void onChatClick(ChatRoom chatRoom) {
        Intent intent = new Intent(ChatListActivity.this, ChatActivity.class);
        intent.putExtra("chatId", chatRoom.getChatId());
        intent.putExtra("foodName", chatRoom.getFoodName());
        intent.putExtra("otherPartyId", chatRoom.getDonorId().equals(currentUserId) ? chatRoom.getReceiverId() : chatRoom.getDonorId());
        intent.putExtra("otherPartyName", chatRoom.getDonorId().equals(currentUserId) ? chatRoom.getReceiverName() : chatRoom.getDonorName());
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}