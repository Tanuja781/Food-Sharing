package com.digitalfoodsharing.activities.chat;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.adapters.MessageAdapter;
import com.digitalfoodsharing.activities.models.Message;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EditText editTextMessage;
    private Button buttonSend;
    private MessageAdapter adapter;
    private List<Message> messageList;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String chatId;
    private String otherPartyId;
    private String otherPartyName;
    private String currentUserId;
    private String currentUserName;
    private ListenerRegistration messagesListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUserId = mAuth.getCurrentUser().getUid();

        chatId = getIntent().getStringExtra("chatId");
        otherPartyId = getIntent().getStringExtra("otherPartyId");
        otherPartyName = getIntent().getStringExtra("otherPartyName");
        String foodName = getIntent().getStringExtra("foodName");

        // Get current user's name from SharedPreferences (you can store name during login)
        currentUserName = getIntent().getStringExtra("currentUserName");
        if (currentUserName == null) currentUserName = "You";

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(foodName);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerViewMessages);
        editTextMessage = findViewById(R.id.editTextMessage);
        buttonSend = findViewById(R.id.buttonSend);

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList, currentUserId);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadMessages();

        buttonSend.setOnClickListener(v -> sendMessage());
    }

    private void loadMessages() {
        // Real-time listener for messages
        messagesListener = db.collection("chats").document(chatId)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading messages: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshots != null) {
                        messageList.clear();
                        for (QueryDocumentSnapshot doc : snapshots) {
                            Message msg = doc.toObject(Message.class);
                            msg.setMessageId(doc.getId());
                            messageList.add(msg);
                        }
                        adapter.notifyDataSetChanged();
                        // Scroll to bottom
                        if (messageList.size() > 0) {
                            recyclerView.smoothScrollToPosition(messageList.size() - 1);
                        }
                    }
                });
    }

    private void sendMessage() {
        String text = editTextMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        editTextMessage.setText("");
        buttonSend.setEnabled(false);

        long timestamp = System.currentTimeMillis();

        Map<String, Object> messageMap = new HashMap<>();
        messageMap.put("senderId", currentUserId);
        messageMap.put("senderName", currentUserName);
        messageMap.put("text", text);
        messageMap.put("timestamp", timestamp);

        db.collection("chats").document(chatId)
                .collection("messages")
                .add(messageMap)
                .addOnCompleteListener(task -> {
                    buttonSend.setEnabled(true);
                    if (task.isSuccessful()) {
                        // Update last message in chat room
                        Map<String, Object> update = new HashMap<>();
                        update.put("lastMessage", text);
                        update.put("lastMessageTime", timestamp);
                        db.collection("chats").document(chatId)
                                .update(update);
                    } else {
                        Toast.makeText(this, "Failed to send: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (messagesListener != null) {
            messagesListener.remove();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}