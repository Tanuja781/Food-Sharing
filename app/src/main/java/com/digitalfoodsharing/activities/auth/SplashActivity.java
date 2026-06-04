package com.digitalfoodsharing.activities.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.admin.AdminDashboardActivity;
import com.digitalfoodsharing.activities.donor.DonorDashboardActivity;
import com.digitalfoodsharing.activities.receiver.ReceiverDashboardActivity;
import com.digitalfoodsharing.activities.utils.SharedPrefManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Wait 2 seconds, then decide where to go
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                SharedPrefManager prefManager = SharedPrefManager.getInstance(SplashActivity.this);
                if (prefManager.isLoggedIn()) {
                    // User already logged in – go directly to the appropriate dashboard
                    String userType = prefManager.getUserType();
                    Intent intent;
                    if ("donor".equals(userType)) {
                        intent = new Intent(SplashActivity.this, DonorDashboardActivity.class);
                    } else if ("receiver".equals(userType)) {
                        intent = new Intent(SplashActivity.this, ReceiverDashboardActivity.class);
                    } else if ("admin".equals(userType)) {
                        intent = new Intent(SplashActivity.this, AdminDashboardActivity.class);
                    } else {
                        intent = new Intent(SplashActivity.this, LoginActivity.class);
                    }
                    startActivity(intent);
                } else {
                    // Not logged in – show login screen
                    startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                }
                finish();
            }
        }, 2000); // 2 seconds delay
    }
}