package com.digitalfoodsharing.activities.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.donor.DonorDashboardActivity;
import com.digitalfoodsharing.activities.models.FoodItem;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.concurrent.TimeUnit;

public class ExpiryCheckService extends Worker {

    private static final String TAG = "EXPIRY_CHECK";
    private static final String CHANNEL_ID = "expiry_alerts_channel";
    private static final String CHANNEL_NAME = "Expiry Alerts";
    private FirebaseFirestore db;

    public ExpiryCheckService(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Checking for expiring food...");
        checkExpiringFood();
        return Result.success();
    }

    private void checkExpiringFood() {
        long currentTime = System.currentTimeMillis();
        long threeHoursLater = currentTime + (3 * 60 * 60 * 1000);

        // Find food that expires within next 3 hours and is still available
        db.collection("foodItems")
                .whereEqualTo("status", "available")
                .whereLessThan("expiryTime", threeHoursLater)
                .whereGreaterThan("expiryTime", currentTime)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            FoodItem food = document.toObject(FoodItem.class);
                            food.setFoodId(document.getId());
                            sendExpiryNotification(food);
                        }
                    }
                });
    }

    private void sendExpiryNotification(FoodItem food) {
        long hoursUntilExpiry = food.getHoursUntilExpiry();
        String title;
        String message;

        if (hoursUntilExpiry <= 1) {
            title = "⚠️ Food Expiring Soon!";
            message = food.getFoodName() + " expires in " + food.getMinutesUntilExpiry() + " minutes!";
        } else {
            title = "⏰ Food Expiry Alert";
            message = food.getFoodName() + " expires in " + hoursUntilExpiry + " hours!";
        }

        createNotificationChannel();

        Intent intent = new Intent(getApplicationContext(), DonorDashboardActivity.class);
        intent.putExtra("open_my_donations", true);
        PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());
        notificationManager.notify(food.getFoodId().hashCode(), builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Alerts when food is about to expire");
            NotificationManager manager = getApplicationContext().getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    // Method to start the periodic check
    public static void startExpiryCheck(Context context) {
        PeriodicWorkRequest expiryCheckWork = new PeriodicWorkRequest.Builder(
                ExpiryCheckService.class,
                1, TimeUnit.HOURS  // Check every hour
        ).build();

        WorkManager.getInstance(context).enqueue(expiryCheckWork);
        Log.d(TAG, "Expiry check service started");
    }
}