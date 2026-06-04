package com.digitalfoodsharing.activities.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.admin.AdminDashboardActivity;
import com.digitalfoodsharing.activities.donor.DonorDashboardActivity;
import com.digitalfoodsharing.activities.receiver.ReceiverDashboardActivity;
import com.digitalfoodsharing.activities.services.ExpiryCheckService;
import com.digitalfoodsharing.activities.utils.SharedPrefManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin;
    private TextView textViewRegister;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPrefManager = SharedPrefManager.getInstance(this);

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        textViewRegister = findViewById(R.id.textViewRegister);
        progressBar = findViewById(R.id.progressBar);

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        textViewRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });

        // Start expiry check service
        ExpiryCheckService.startExpiryCheck(this);
    }

    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            editTextEmail.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            editTextPassword.setError("Password is required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        buttonLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                getUserRoleAndRedirect(user.getUid());
                            }
                        } else {
                            progressBar.setVisibility(View.GONE);
                            buttonLogin.setEnabled(true);
                            Toast.makeText(LoginActivity.this,
                                    "Login failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void getUserRoleAndRedirect(String userId) {
        db.collection("users").document(userId).get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        progressBar.setVisibility(View.GONE);
                        buttonLogin.setEnabled(true);

                        if (task.isSuccessful()) {
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                String userType = document.getString("userType");
                                // Fallback: if userType is "ngo", treat as "receiver"
                                if ("ngo".equals(userType)) {
                                    userType = "receiver";
                                    // Optional: update the document to fix it for future logins
                                    document.getReference().update("userType", "receiver");
                                }

                                String name = document.getString("name");
                                String email = document.getString("email");
                                String phone = document.getString("phone");
                                if (phone == null) phone = ""; // handle missing phone

                                // Save to SharedPreferences
                                sharedPrefManager.saveUserSession(userId, name, email, phone, userType);

                                // Save FCM token (optional, keep as is)
                                try {
                                    com.google.firebase.messaging.FirebaseMessaging.getInstance().getToken()
                                            .addOnCompleteListener(new OnCompleteListener<String>() {
                                                @Override
                                                public void onComplete(@NonNull Task<String> tokenTask) {
                                                    if (tokenTask.isSuccessful()) {
                                                        String token = tokenTask.getResult();
                                                        if (token != null && !token.isEmpty()) {
                                                            db.collection("users").document(userId)
                                                                    .update("fcmToken", token)
                                                                    .addOnSuccessListener(aVoid ->
                                                                            Log.d("LOGIN", "FCM Token saved for user: " + userId))
                                                                    .addOnFailureListener(e ->
                                                                            Log.e("LOGIN", "Failed to save token: " + e.getMessage()));
                                                        }
                                                    }
                                                }
                                            });
                                } catch (Exception e) {
                                    Log.e("LOGIN", "FCM error: " + e.getMessage());
                                }

                                Intent intent;
                                if ("donor".equals(userType)) {
                                    intent = new Intent(LoginActivity.this, DonorDashboardActivity.class);
                                } else if ("receiver".equals(userType)) {
                                    intent = new Intent(LoginActivity.this, ReceiverDashboardActivity.class);
                                } else if ("admin".equals(userType)) {
                                    intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                                } else {
                                    Toast.makeText(LoginActivity.this,
                                            "Unknown user type: " + userType,
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(LoginActivity.this,
                                        "User data not found. Please register again.",
                                        Toast.LENGTH_LONG).show();
                                mAuth.signOut();
                            }
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}