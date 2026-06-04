package com.digitalfoodsharing.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.digitalfoodsharing.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class TestFirestore extends AppCompatActivity {

    private TextView textViewStatus;
    private Button buttonTest;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_firestore);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize views
        textViewStatus = findViewById(R.id.textViewStatus);
        buttonTest = findViewById(R.id.buttonTest);

        buttonTest.setOnClickListener(v -> testFirestoreConnection());
    }

    private void testFirestoreConnection() {
        textViewStatus.setText("Testing connection...");
        buttonTest.setEnabled(false);

        // Create simple test data
        Map<String, Object> testData = new HashMap<>();
        testData.put("message", "Hello Firebase!");
        testData.put("timestamp", System.currentTimeMillis());
        testData.put("device", "Android");

        // Try to write to Firestore
        db.collection("test_connection")
                .document("test_doc")
                .set(testData)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        textViewStatus.setText("✅ SUCCESS! Check Firebase Console");
                        Toast.makeText(TestFirestore.this,
                                "✅ Data written successfully!",
                                Toast.LENGTH_LONG).show();
                        buttonTest.setEnabled(true);

                        // Now try to read it back
                        readTestData();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        String error = e.getMessage();
                        textViewStatus.setText("❌ FAILED: " + error);
                        Toast.makeText(TestFirestore.this,
                                "❌ Error: " + error,
                                Toast.LENGTH_LONG).show();
                        buttonTest.setEnabled(true);
                    }
                });
    }

    private void readTestData() {
        db.collection("test_connection")
                .document("test_doc")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String message = documentSnapshot.getString("message");
                        textViewStatus.append("\n✅ Read back: " + message);
                    }
                })
                .addOnFailureListener(e -> {
                    textViewStatus.append("\n❌ Read failed: " + e.getMessage());
                });
    }
}