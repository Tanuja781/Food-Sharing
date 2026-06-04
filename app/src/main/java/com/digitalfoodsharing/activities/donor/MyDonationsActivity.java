package com.digitalfoodsharing.activities.donor;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.adapters.FoodItemAdapter;
import com.digitalfoodsharing.activities.models.FoodItem;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MyDonationsActivity extends AppCompatActivity implements FoodItemAdapter.OnFoodItemClickListener {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textViewEmpty;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private List<FoodItem> foodItems;
    private FoodItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_donations);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        foodItems = new ArrayList<>();

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Donations");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewDonations);
        progressBar = findViewById(R.id.progressBar);
        textViewEmpty = findViewById(R.id.textViewEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FoodItemAdapter(foodItems, this);
        recyclerView.setAdapter(adapter);

        loadDonations();
    }

    private void loadDonations() {
        String donorId = mAuth.getCurrentUser().getUid();
        // Debug toast: show which donor ID is being queried
        Toast.makeText(this, "Querying donations for donor: " + donorId, Toast.LENGTH_SHORT).show();

        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        textViewEmpty.setVisibility(View.GONE);

        db.collection("foodItems")
                .whereEqualTo("donorId", donorId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        progressBar.setVisibility(View.GONE);

                        if (task.isSuccessful()) {
                            int docCount = task.getResult().size();
                            // Debug toast: show number of documents found
                            Toast.makeText(MyDonationsActivity.this,
                                    "Found " + docCount + " food items for this donor",
                                    Toast.LENGTH_SHORT).show();

                            foodItems.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                FoodItem item = document.toObject(FoodItem.class);
                                item.setFoodId(document.getId());

                                // Check if food is expired and update status if needed
                                if (item.isExpired() && "available".equals(item.getStatus())) {
                                    // Update expired food status
                                    document.getReference().update("status", "expired");
                                    item.setStatus("expired");
                                }

                                foodItems.add(item);
                            }

                            // Sort by expiry time (soonest first)
                            Collections.sort(foodItems, new Comparator<FoodItem>() {
                                @Override
                                public int compare(FoodItem f1, FoodItem f2) {
                                    return Long.compare(f1.getExpiryTime(), f2.getExpiryTime());
                                }
                            });

                            if (foodItems.isEmpty()) {
                                textViewEmpty.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            } else {
                                textViewEmpty.setVisibility(View.GONE);
                                recyclerView.setVisibility(View.VISIBLE);
                                adapter.notifyDataSetChanged();
                            }
                        } else {
                            String errorMsg = task.getException().getMessage();
                            Toast.makeText(MyDonationsActivity.this,
                                    "Error loading donations: " + errorMsg,
                                    Toast.LENGTH_LONG).show();
                            textViewEmpty.setVisibility(View.VISIBLE);
                            textViewEmpty.setText("Error loading donations");
                        }
                    }
                });
    }

    @Override
    public void onUpdateClick(FoodItem foodItem) {
        // Check if food is expired before allowing update
        if (foodItem.isExpired()) {
            new AlertDialog.Builder(this)
                    .setTitle("Cannot Update")
                    .setMessage("This food has expired and cannot be updated.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        Intent intent = new Intent(MyDonationsActivity.this, UpdateFoodActivity.class);
        intent.putExtra("foodItem", foodItem);
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(FoodItem foodItem) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Donation")
                .setMessage("Are you sure you want to delete " + foodItem.getFoodName() + "?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteFoodItem(foodItem.getFoodId());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteFoodItem(String foodId) {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("foodItems").document(foodId)
                .delete()
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        progressBar.setVisibility(View.GONE);
                        if (task.isSuccessful()) {
                            Toast.makeText(MyDonationsActivity.this,
                                    "Deleted successfully",
                                    Toast.LENGTH_SHORT).show();
                            loadDonations();
                        } else {
                            Toast.makeText(MyDonationsActivity.this,
                                    "Delete failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDonations();
    }
}