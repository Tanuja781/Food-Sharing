package com.digitalfoodsharing.activities.receiver;

import android.os.Bundle;
import android.util.Log;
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
import com.digitalfoodsharing.activities.adapters.AvailableFoodAdapter;
import com.digitalfoodsharing.activities.models.FoodItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class BrowseFoodActivity extends AppCompatActivity implements AvailableFoodAdapter.OnFoodRequestListener {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textViewEmpty;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private List<FoodItem> foodItems;
    private AvailableFoodAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_food);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        foodItems = new ArrayList<>();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerViewFood);
        progressBar = findViewById(R.id.progressBar);
        textViewEmpty = findViewById(R.id.textViewEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AvailableFoodAdapter(foodItems, this);
        recyclerView.setAdapter(adapter);

        loadAvailableFood();
    }

    private void loadAvailableFood() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        textViewEmpty.setVisibility(View.GONE);

        // IMPORTANT: For testing, fetch all food with status "available" – NO expiry filter yet
        db.collection("foodItems")
                .whereEqualTo("status", "available")
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        int count = task.getResult().size();
                        Toast.makeText(this, "Found " + count + " available food items", Toast.LENGTH_LONG).show();
                        Log.d("BROWSE_FOOD", "Total available count: " + count);

                        foodItems.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            FoodItem item = doc.toObject(FoodItem.class);
                            item.setFoodId(doc.getId());
                            foodItems.add(item);
                            Log.d("BROWSE_FOOD", "Added: " + item.getFoodName() + ", expiry: " + item.getExpiryTime());
                        }

                        if (foodItems.isEmpty()) {
                            textViewEmpty.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                            textViewEmpty.setText("No available food right now");
                        } else {
                            textViewEmpty.setVisibility(View.GONE);
                            recyclerView.setVisibility(View.VISIBLE);
                            adapter.notifyDataSetChanged();
                        }
                    } else {
                        String error = task.getException().getMessage();
                        Toast.makeText(this, "Error: " + error, Toast.LENGTH_LONG).show();
                        Log.e("BROWSE_FOOD", "Error loading: ", task.getException());
                        textViewEmpty.setVisibility(View.VISIBLE);
                        textViewEmpty.setText("Error loading food");
                    }
                });
    }

    @Override
    public void onRequestClick(FoodItem foodItem) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Request Food")
                .setMessage("Do you want to request " + foodItem.getFoodName() + "?")
                .setPositiveButton("Request", (dialog, which) -> requestFood(foodItem))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void requestFood(FoodItem foodItem) {
        progressBar.setVisibility(View.VISIBLE);
        String requesterId = mAuth.getCurrentUser().getUid();
        String requesterName = mAuth.getCurrentUser().getEmail();

        java.util.Map<String, Object> request = new java.util.HashMap<>();
        request.put("foodId", foodItem.getFoodId());
        request.put("foodName", foodItem.getFoodName());
        request.put("donorId", foodItem.getDonorId());
        request.put("donorName", foodItem.getDonorName());
        request.put("donorPhone", foodItem.getDonorPhone());
        request.put("requesterId", requesterId);
        request.put("requesterName", requesterName);
        request.put("status", "pending");
        request.put("requestTime", System.currentTimeMillis());

        db.collection("requests")
                .add(request)
                .addOnSuccessListener(docRef -> {
                    db.collection("foodItems")
                            .document(foodItem.getFoodId())
                            .update("status", "requested")
                            .addOnSuccessListener(aVoid -> {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, "Request sent!", Toast.LENGTH_SHORT).show();
                                loadAvailableFood(); // Refresh list
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Request failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}