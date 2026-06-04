package com.digitalfoodsharing.activities.donor;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.models.FoodItem;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class UpdateFoodActivity extends AppCompatActivity {

    private EditText editTextFoodName, editTextQuantity, editTextServes, editTextDescription;
    private EditText editTextExpiryTime, editTextPickupAddress;
    private RadioGroup radioGroupFoodType;
    private RadioButton radioVegetarian, radioNonVegetarian;
    private Button buttonUpdate;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private FoodItem foodItem;
    private Calendar expiryCalendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_food);

        db = FirebaseFirestore.getInstance();
        expiryCalendar = Calendar.getInstance();

        // Get food item from intent
        foodItem = (FoodItem) getIntent().getSerializableExtra("foodItem");

        if (foodItem == null) {
            Toast.makeText(this, "Error loading food data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        editTextFoodName = findViewById(R.id.editTextFoodName);
        editTextQuantity = findViewById(R.id.editTextQuantity);
        editTextServes = findViewById(R.id.editTextServes);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextExpiryTime = findViewById(R.id.editTextExpiryTime);
        editTextPickupAddress = findViewById(R.id.editTextPickupAddress);
        radioGroupFoodType = findViewById(R.id.radioGroupFoodType);
        radioVegetarian = findViewById(R.id.radioVegetarian);
        radioNonVegetarian = findViewById(R.id.radioNonVegetarian);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        progressBar = findViewById(R.id.progressBar);

        // Set existing data
        editTextFoodName.setText(foodItem.getFoodName());
        editTextQuantity.setText(foodItem.getQuantity());
        editTextServes.setText(String.valueOf(foodItem.getServes()));
        editTextDescription.setText(foodItem.getDescription());
        editTextPickupAddress.setText(foodItem.getPickupAddress());

        // Set expiry time
        if (foodItem.getExpiryTime() > 0) {
            expiryCalendar.setTimeInMillis(foodItem.getExpiryTime());
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            editTextExpiryTime.setText(sdf.format(expiryCalendar.getTime()));
        }

        // Set food type
        if ("Non-Vegetarian".equals(foodItem.getFoodType())) {
            radioNonVegetarian.setChecked(true);
        } else {
            radioVegetarian.setChecked(true);
        }

        // Set click listener for expiry time
        editTextExpiryTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showExpiryDateTimePicker();
            }
        });

        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateFoodItem();
            }
        });
    }

    private void showExpiryDateTimePicker() {
        android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    expiryCalendar.set(Calendar.YEAR, year);
                    expiryCalendar.set(Calendar.MONTH, month);
                    expiryCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    showExpiryTimePicker();
                },
                expiryCalendar.get(Calendar.YEAR),
                expiryCalendar.get(Calendar.MONTH),
                expiryCalendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showExpiryTimePicker() {
        android.app.TimePickerDialog timePickerDialog = new android.app.TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    expiryCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    expiryCalendar.set(Calendar.MINUTE, minute);

                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    editTextExpiryTime.setText(sdf.format(expiryCalendar.getTime()));
                },
                expiryCalendar.get(Calendar.HOUR_OF_DAY),
                expiryCalendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void updateFoodItem() {
        String foodName = editTextFoodName.getText().toString().trim();
        String quantity = editTextQuantity.getText().toString().trim();
        String servesStr = editTextServes.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String address = editTextPickupAddress.getText().toString().trim();
        String expiryTime = editTextExpiryTime.getText().toString().trim();

        String foodType = "Vegetarian";
        int selectedId = radioGroupFoodType.getCheckedRadioButtonId();
        if (selectedId == R.id.radioNonVegetarian) {
            foodType = "Non-Vegetarian";
        }

        // Validate
        if (TextUtils.isEmpty(foodName)) {
            editTextFoodName.setError("Food name is required");
            return;
        }

        if (TextUtils.isEmpty(quantity)) {
            editTextQuantity.setError("Quantity is required");
            return;
        }

        if (TextUtils.isEmpty(servesStr)) {
            editTextServes.setError("Number of serves is required");
            return;
        }

        if (TextUtils.isEmpty(expiryTime)) {
            editTextExpiryTime.setError("Expiry time is required");
            return;
        }

        if (TextUtils.isEmpty(address)) {
            editTextPickupAddress.setError("Pickup address is required");
            return;
        }

        int serves = Integer.parseInt(servesStr);

        progressBar.setVisibility(View.VISIBLE);
        buttonUpdate.setEnabled(false);

        // Update food item
        foodItem.setFoodName(foodName);
        foodItem.setQuantity(quantity);
        foodItem.setServes(serves);
        foodItem.setDescription(description);
        foodItem.setExpiryTime(expiryCalendar.getTimeInMillis());
        foodItem.setPickupAddress(address);
        foodItem.setFoodType(foodType);

        db.collection("foodItems")
                .document(foodItem.getFoodId())
                .set(foodItem)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(UpdateFoodActivity.this, "Updated successfully!", Toast.LENGTH_LONG).show();
                        finish();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        progressBar.setVisibility(View.GONE);
                        buttonUpdate.setEnabled(true);
                        Toast.makeText(UpdateFoodActivity.this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}