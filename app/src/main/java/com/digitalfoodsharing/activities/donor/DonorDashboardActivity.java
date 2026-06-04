package com.digitalfoodsharing.activities.donor;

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
import com.digitalfoodsharing.activities.services.ExpiryCheckService;
import com.digitalfoodsharing.activities.utils.SharedPrefManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class DonorDashboardActivity extends AppCompatActivity {

    private TextView textViewWelcome;
    private TextView textViewTotalDonations, textViewLivesImpacted;
    private Button buttonAddFood, buttonMyDonations, buttonViewRequests, buttonLogout, buttonChats;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPrefManager = SharedPrefManager.getInstance(this);

        // Initialize views
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewTotalDonations = findViewById(R.id.totalDonations);
        textViewLivesImpacted = findViewById(R.id.livesImpacted);
        buttonAddFood = findViewById(R.id.buttonAddFood);
        buttonMyDonations = findViewById(R.id.buttonMyDonations);
        buttonViewRequests = findViewById(R.id.buttonViewRequests);
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonChats = findViewById(R.id.buttonChats);

        // Show welcome with name
        String userName = sharedPrefManager.getUserName();
        if (!userName.isEmpty()) {
            textViewWelcome.setText("Welcome " + userName + "!");
        } else {
            String userEmail = mAuth.getCurrentUser().getEmail();
            textViewWelcome.setText("Welcome Donor!\n" + userEmail);
        }

        // Load statistics
        loadStats();

        // Check for expiring food and show warning
        checkForExpiringFood();

        // Start expiry check service (if not already running)
        ExpiryCheckService.startExpiryCheck(this);

        // Add Food button
        buttonAddFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DonorDashboardActivity.this, AddFoodActivity.class));
            }
        });

        // My Donations button
        buttonMyDonations.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DonorDashboardActivity.this, MyDonationsActivity.class));
            }
        });

        // View Requests button
        buttonViewRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DonorDashboardActivity.this, DonorRequestsActivity.class));
            }
        });

        // Chats button
        buttonChats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DonorDashboardActivity.this, ChatListActivity.class));
            }
        });

        // Logout button
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                sharedPrefManager.clearUserSession();
                Toast.makeText(DonorDashboardActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(DonorDashboardActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    /**
     * Loads total donation count and lives impacted (sum of serves from completed food items).
     */
    private void loadStats() {
        String donorId = mAuth.getCurrentUser().getUid();

        // Count total donations (all food items added by this donor)
        db.collection("foodItems")
                .whereEqualTo("donorId", donorId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int count = task.getResult().size();
                            textViewTotalDonations.setText(String.valueOf(count));
                        } else {
                            textViewTotalDonations.setText("0");
                        }
                    }
                });

        // Lives impacted = sum of "serves" from all completed food items (where status = "completed")
        db.collection("foodItems")
                .whereEqualTo("donorId", donorId)
                .whereEqualTo("status", "completed")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int totalServes = 0;
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Long serves = document.getLong("serves");
                                if (serves != null) {
                                    totalServes += serves;
                                }
                            }
                            textViewLivesImpacted.setText(String.valueOf(totalServes));
                        } else {
                            textViewLivesImpacted.setText("0");
                        }
                    }
                });
    }

    /**
     * Checks if the donor has any food items expiring within the next 3 hours.
     */
    private void checkForExpiringFood() {
        String donorId = mAuth.getCurrentUser().getUid();
        long currentTime = System.currentTimeMillis();
        long threeHoursLater = currentTime + (3 * 60 * 60 * 1000);

        db.collection("foodItems")
                .whereEqualTo("donorId", donorId)
                .whereEqualTo("status", "available")
                .whereLessThan("expiryTime", threeHoursLater)
                .whereGreaterThan("expiryTime", currentTime)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int count = task.getResult().size();
                        if (count > 0) {
                            Toast.makeText(this,
                                    "⚠️ You have " + count + " food item(s) expiring soon! Check 'My Donations'.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh stats and expiry warning when returning to dashboard
        loadStats();
        checkForExpiringFood();
    }
}