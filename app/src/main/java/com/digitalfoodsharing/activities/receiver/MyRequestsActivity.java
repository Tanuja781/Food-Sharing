package com.digitalfoodsharing.activities.receiver;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.adapters.RequestAdapter;
import com.digitalfoodsharing.activities.models.FoodRequest;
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

public class MyRequestsActivity extends AppCompatActivity implements RequestAdapter.OnRequestActionListener {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textViewEmpty;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private List<FoodRequest> requests;
    private RequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_requests);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        requests = new ArrayList<>();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerViewRequests);
        progressBar = findViewById(R.id.progressBar);
        textViewEmpty = findViewById(R.id.textViewEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RequestAdapter(requests, this);
        recyclerView.setAdapter(adapter);

        loadRequests();
    }

    private void loadRequests() {
        String requesterId = mAuth.getCurrentUser().getUid();

        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        textViewEmpty.setVisibility(View.GONE);

        // Query without .orderBy() to avoid requiring a composite index
        db.collection("requests")
                .whereEqualTo("requesterId", requesterId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        progressBar.setVisibility(View.GONE);

                        if (task.isSuccessful()) {
                            requests.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                FoodRequest request = document.toObject(FoodRequest.class);
                                request.setRequestId(document.getId());
                                requests.add(request);
                            }

                            // Sort manually by requestTime (newest first)
                            Collections.sort(requests, new Comparator<FoodRequest>() {
                                @Override
                                public int compare(FoodRequest r1, FoodRequest r2) {
                                    return Long.compare(r2.getRequestTime(), r1.getRequestTime());
                                }
                            });

                            if (requests.isEmpty()) {
                                textViewEmpty.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            } else {
                                textViewEmpty.setVisibility(View.GONE);
                                recyclerView.setVisibility(View.VISIBLE);
                                adapter.notifyDataSetChanged();
                            }
                        } else {
                            Toast.makeText(MyRequestsActivity.this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                            textViewEmpty.setVisibility(View.VISIBLE);
                            textViewEmpty.setText("Error loading requests");
                        }
                    }
                });
    }

    @Override
    public void onMarkReceived(FoodRequest request) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Received")
                .setMessage("Have you received " + request.getFoodName() + "?")
                .setPositiveButton("Yes, Received", (dialog, which) -> markAsReceived(request))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void markAsReceived(FoodRequest request) {
        progressBar.setVisibility(View.VISIBLE);

        // Update request status to "completed"
        db.collection("requests")
                .document(request.getRequestId())
                .update("status", "completed")
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // Also update food status to "completed"
                            db.collection("foodItems")
                                    .document(request.getFoodId())
                                    .update("status", "completed")
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task2) {
                                            progressBar.setVisibility(View.GONE);
                                            Toast.makeText(MyRequestsActivity.this,
                                                    "✓ Food marked as received! Thank you.",
                                                    Toast.LENGTH_LONG).show();
                                            loadRequests();
                                        }
                                    });
                        } else {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(MyRequestsActivity.this,
                                    "Error: " + task.getException().getMessage(),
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
        loadRequests();
    }
}