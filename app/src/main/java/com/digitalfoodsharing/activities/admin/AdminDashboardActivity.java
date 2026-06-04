package com.digitalfoodsharing.activities.admin;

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
import com.digitalfoodsharing.activities.utils.SharedPrefManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView textViewWelcome;
    private TextView textViewTotalUsers, textViewTotalFood, textViewTotalRequests;
    private Button buttonManageUsers, buttonManageFood, buttonManageRequests, buttonLogout;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPrefManager = SharedPrefManager.getInstance(this);

        // Initialize views
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewTotalUsers = findViewById(R.id.textViewTotalUsers);
        textViewTotalFood = findViewById(R.id.textViewTotalFood);
        textViewTotalRequests = findViewById(R.id.textViewTotalRequests);
        buttonManageUsers = findViewById(R.id.buttonManageUsers);
        buttonManageFood = findViewById(R.id.buttonManageFood);
        buttonManageRequests = findViewById(R.id.buttonManageRequests);
        buttonLogout = findViewById(R.id.buttonLogout);

        // Show welcome message with admin name
        String userName = sharedPrefManager.getUserName();
        if (userName != null && !userName.isEmpty()) {
            textViewWelcome.setText("Welcome Admin " + userName + "!");
        } else {
            textViewWelcome.setText("Welcome Admin!");
        }

        // Load statistics
        loadStatistics();

        // Manage Users button
        buttonManageUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminDashboardActivity.this, ManageUsersActivity.class));
            }
        });

        // Manage Food button
        buttonManageFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminDashboardActivity.this, ManageFoodActivity.class));
            }
        });

        // Manage Requests button
        buttonManageRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminDashboardActivity.this, ManageRequestsActivity.class));
            }
        });

        // Logout button
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                sharedPrefManager.clearUserSession();
                Toast.makeText(AdminDashboardActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void loadStatistics() {
        // Load Total Users
        db.collection("users")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int count = task.getResult().size();
                            textViewTotalUsers.setText(String.valueOf(count));
                        } else {
                            textViewTotalUsers.setText("0");
                        }
                    }
                });

        // Load Total Food
        db.collection("foodItems")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int count = task.getResult().size();
                            textViewTotalFood.setText(String.valueOf(count));
                        } else {
                            textViewTotalFood.setText("0");
                        }
                    }
                });

        // Load Total Requests
        db.collection("requests")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            int count = task.getResult().size();
                            textViewTotalRequests.setText(String.valueOf(count));
                        } else {
                            textViewTotalRequests.setText("0");
                        }
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }
}