package com.digitalfoodsharing.activities.utils;

import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class FCMTokenManager {
    private static final String TAG = "FCM_TOKEN";
    private static String currentToken = null;

    public interface TokenCallback {
        void onTokenReceived(String token);
        void onError(String error);
    }

    public static void getFCMToken(TokenCallback callback) {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        currentToken = task.getResult();
                        Log.d(TAG, "FCM Token: " + currentToken);
                        if (callback != null) {
                            callback.onTokenReceived(currentToken);
                        }
                    } else {
                        Log.e(TAG, "Failed to get token", task.getException());
                        if (callback != null) {
                            callback.onError(task.getException().getMessage());
                        }
                    }
                });
    }

    public static void saveTokenToFirestore(String userId, String token) {
        if (userId == null || token == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> tokenData = new HashMap<>();
        tokenData.put("fcmToken", token);
        tokenData.put("updatedAt", System.currentTimeMillis());

        db.collection("users").document(userId)
                .update("fcmToken", token)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Token saved for user: " + userId);
                    } else {
                        Log.e(TAG, "Failed to save token", task.getException());
                    }
                });
    }

    public static String getCurrentToken() {
        return currentToken;
    }
}