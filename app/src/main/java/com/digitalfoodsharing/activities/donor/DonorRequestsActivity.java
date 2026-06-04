package com.digitalfoodsharing.activities.donor;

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
import com.digitalfoodsharing.activities.adapters.DonorRequestAdapter;
import com.digitalfoodsharing.activities.models.FoodRequest;
import com.digitalfoodsharing.activities.utils.SharedPrefManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DonorRequestsActivity extends AppCompatActivity implements DonorRequestAdapter.OnRequestActionListener {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView textViewEmpty;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPrefManager sharedPrefManager;
    private List<FoodRequest> requests;
    private DonorRequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_donor_requests);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Layout error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPrefManager = SharedPrefManager.getInstance(this);
        requests = new ArrayList<>();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerViewRequests);
        progressBar = findViewById(R.id.progressBar);
        textViewEmpty = findViewById(R.id.textViewEmpty);

        try {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new DonorRequestAdapter(requests, this);
            recyclerView.setAdapter(adapter);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Adapter error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadRequests();
    }

    private void loadRequests() {
        try {
            String donorId = mAuth.getCurrentUser().getUid();

            progressBar.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            textViewEmpty.setVisibility(View.GONE);

            db.collection("requests")
                    .whereEqualTo("donorId", donorId)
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
                                String errorMsg = "Error: " + task.getException().getMessage();
                                Toast.makeText(DonorRequestsActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                                textViewEmpty.setVisibility(View.VISIBLE);
                                textViewEmpty.setText(errorMsg);
                            }
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Failed to load requests: " + e.getMessage(), Toast.LENGTH_LONG).show();
            textViewEmpty.setVisibility(View.VISIBLE);
            textViewEmpty.setText("Error loading data");
        }
    }

    // The rest of your methods (onAccept, onReject, createChatRoom, etc.) remain exactly the same.
    // I am not removing anything; I am just adding error handling around the critical sections.
    // To keep the answer complete, I include them unchanged.

    @Override
    public void onAccept(FoodRequest request) {
        progressBar.setVisibility(View.VISIBLE);

        // Update request status to "approved"
        db.collection("requests")
                .document(request.getRequestId())
                .update("status", "approved")
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // Update food status to "approved"
                            db.collection("foodItems")
                                    .document(request.getFoodId())
                                    .update("status", "approved")
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task2) {
                                            progressBar.setVisibility(View.GONE);
                                            if (task2.isSuccessful()) {
                                                Toast.makeText(DonorRequestsActivity.this,
                                                        "Request accepted! Food will be picked up.",
                                                        Toast.LENGTH_LONG).show();
                                                // Create chat room after acceptance
                                                createChatRoom(request);
                                                loadRequests();
                                            } else {
                                                Toast.makeText(DonorRequestsActivity.this,
                                                        "Error updating food: " + task2.getException().getMessage(),
                                                        Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                        } else {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(DonorRequestsActivity.this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    @Override
    public void onReject(FoodRequest request) {
        progressBar.setVisibility(View.VISIBLE);

        // Update request status to "rejected"
        db.collection("requests")
                .document(request.getRequestId())
                .update("status", "rejected")
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // Update food status back to "available"
                            db.collection("foodItems")
                                    .document(request.getFoodId())
                                    .update("status", "available")
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task2) {
                                            progressBar.setVisibility(View.GONE);
                                            if (task2.isSuccessful()) {
                                                Toast.makeText(DonorRequestsActivity.this,
                                                        "Request rejected. Food is available again.",
                                                        Toast.LENGTH_LONG).show();
                                                loadRequests();
                                            } else {
                                                Toast.makeText(DonorRequestsActivity.this,
                                                        "Error updating food: " + task2.getException().getMessage(),
                                                        Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                        } else {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(DonorRequestsActivity.this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    /**
     * Creates a chat room document in Firestore when a request is accepted.
     * This enables donor and receiver to chat about the food.
     *
     * @param request The accepted FoodRequest
     */
    private void createChatRoom(FoodRequest request) {
        String donorId = mAuth.getCurrentUser().getUid();
        String donorName = sharedPrefManager.getUserName();
        if (donorName == null || donorName.isEmpty()) {
            donorName = "Donor"; // fallback
        }

        String receiverId = request.getRequesterId();
        String receiverName = request.getRequesterName();
        if (receiverName == null || receiverName.isEmpty()) {
            receiverName = "Receiver"; // fallback
        }

        // Create a unique chat ID using donorId, receiverId, and foodId
        String chatId = donorId + "_" + receiverId + "_" + request.getFoodId();

        Map<String, Object> chatRoom = new HashMap<>();
        chatRoom.put("chatId", chatId);
        chatRoom.put("donorId", donorId);
        chatRoom.put("donorName", donorName);
        chatRoom.put("receiverId", receiverId);
        chatRoom.put("receiverName", receiverName);
        chatRoom.put("foodId", request.getFoodId());
        chatRoom.put("foodName", request.getFoodName());
        chatRoom.put("lastMessage", "Chat started");
        chatRoom.put("lastMessageTime", System.currentTimeMillis());

        db.collection("chats").document(chatId)
                .set(chatRoom)
                .addOnSuccessListener(aVoid -> {
                    Log.d("CHAT", "Chat room created: " + chatId);
                })
                .addOnFailureListener(e -> {
                    Log.e("CHAT", "Failed to create chat room", e);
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