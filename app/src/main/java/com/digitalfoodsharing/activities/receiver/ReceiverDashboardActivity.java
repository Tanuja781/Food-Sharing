package com.digitalfoodsharing.activities.receiver;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.auth.LoginActivity;
import com.digitalfoodsharing.activities.chat.ChatListActivity;
import com.digitalfoodsharing.activities.utils.SharedPrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class ReceiverDashboardActivity extends AppCompatActivity {

    private TextView textViewWelcome;
    private TextView textViewTotalRequests, textViewFoodReceived;
    private Button buttonBrowseFood, buttonMyRequests, buttonChats, buttonLogout;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receiver_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPrefManager = SharedPrefManager.getInstance(this);

        // Initialize views
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewTotalRequests = findViewById(R.id.totalRequests);
        textViewFoodReceived = findViewById(R.id.foodReceived);
        buttonBrowseFood = findViewById(R.id.buttonBrowseFood);
        buttonMyRequests = findViewById(R.id.buttonMyRequests);
        buttonChats = findViewById(R.id.buttonChats);
        buttonLogout = findViewById(R.id.buttonLogout);

        // Show welcome with name
        String userName = sharedPrefManager.getUserName();
        if (!userName.isEmpty()) {
            textViewWelcome.setText("Welcome " + userName + "!");
        } else {
            textViewWelcome.setText("Welcome Receiver!");
        }

        // Load stats
        loadStats();

        // Browse Food button
        buttonBrowseFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ReceiverDashboardActivity.this, BrowseFoodActivity.class));
            }
        });

        // My Requests button
        buttonMyRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ReceiverDashboardActivity.this, MyRequestsActivity.class));
            }
        });

        // Chats button
        buttonChats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ReceiverDashboardActivity.this, ChatListActivity.class));
            }
        });

        // Logout button
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                sharedPrefManager.clearUserSession();
                Toast.makeText(ReceiverDashboardActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ReceiverDashboardActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    /**
     * Load statistics: total requests made and total food received (completed requests).
     */
    private void loadStats() {
        String receiverId = mAuth.getCurrentUser().getUid();

        // Count total requests made by this receiver
        db.collection("requests")
                .whereEqualTo("requesterId", receiverId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int count = task.getResult().size();
                        textViewTotalRequests.setText(String.valueOf(count));
                    } else {
                        textViewTotalRequests.setText("0");
                    }
                });

        // Count completed requests (food received)
        db.collection("requests")
                .whereEqualTo("requesterId", receiverId)
                .whereEqualTo("status", "completed")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int count = task.getResult().size();
                        textViewFoodReceived.setText(String.valueOf(count));
                    } else {
                        textViewFoodReceived.setText("0");
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }
}