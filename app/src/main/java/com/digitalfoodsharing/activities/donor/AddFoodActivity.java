package com.digitalfoodsharing.activities.donor;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.digitalfoodsharing.R;
import com.digitalfoodsharing.activities.models.FoodItem;
import com.digitalfoodsharing.activities.utils.LocationHelper;
import com.digitalfoodsharing.activities.utils.SharedPrefManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddFoodActivity extends AppCompatActivity {

    private EditText editTextFoodName, editTextQuantity, editTextServes, editTextDescription;
    private EditText editTextPreparationTime, editTextExpiryTime, editTextPickupAddress;
    private ChipGroup chipGroupFoodType;
    private Chip chipVegetarian, chipNonVegetarian, chipVegan;
    private Button buttonGetLocation, buttonSubmit;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPrefManager sharedPrefManager;
    private LocationHelper locationHelper;

    private Calendar preparationCalendar;
    private Calendar expiryCalendar;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food);

        // Initialize
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPrefManager = SharedPrefManager.getInstance(this);
        locationHelper = new LocationHelper(this);

        preparationCalendar = Calendar.getInstance();
        expiryCalendar = Calendar.getInstance();

        // Initialize views
        editTextFoodName = findViewById(R.id.editTextFoodName);
        editTextQuantity = findViewById(R.id.editTextQuantity);
        editTextServes = findViewById(R.id.editTextServes);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextPreparationTime = findViewById(R.id.editTextPreparationTime);
        editTextExpiryTime = findViewById(R.id.editTextExpiryTime);
        editTextPickupAddress = findViewById(R.id.editTextPickupAddress);
        chipGroupFoodType = findViewById(R.id.chipGroupFoodType);
        chipVegetarian = findViewById(R.id.chipVegetarian);
        chipNonVegetarian = findViewById(R.id.chipNonVegetarian);
        chipVegan = findViewById(R.id.chipVegan);
        buttonGetLocation = findViewById(R.id.buttonGetLocation);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        progressBar = findViewById(R.id.progressBar);

        // Set click listeners for date/time pickers
        editTextPreparationTime.setOnClickListener(v -> showPreparationDateTimePicker());
        editTextExpiryTime.setOnClickListener(v -> showExpiryDateTimePicker());

        buttonGetLocation.setOnClickListener(v -> getCurrentLocation());
        buttonSubmit.setOnClickListener(v -> validateAndAddFood());
    }

    private void showPreparationDateTimePicker() {
        android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    preparationCalendar.set(Calendar.YEAR, year);
                    preparationCalendar.set(Calendar.MONTH, month);
                    preparationCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    showPreparationTimePicker();
                },
                preparationCalendar.get(Calendar.YEAR),
                preparationCalendar.get(Calendar.MONTH),
                preparationCalendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showPreparationTimePicker() {
        android.app.TimePickerDialog timePickerDialog = new android.app.TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    preparationCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    preparationCalendar.set(Calendar.MINUTE, minute);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    editTextPreparationTime.setText(sdf.format(preparationCalendar.getTime()));
                },
                preparationCalendar.get(Calendar.HOUR_OF_DAY),
                preparationCalendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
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
                    checkExpiryTimeWarning();
                },
                expiryCalendar.get(Calendar.HOUR_OF_DAY),
                expiryCalendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void checkExpiryTimeWarning() {
        final long currentTime = System.currentTimeMillis();
        final long expiryTimeMillis = expiryCalendar.getTimeInMillis();
        final long timeUntilExpiry = expiryTimeMillis - currentTime;
        final long oneHourInMillis = 60 * 60 * 1000;
        final long threeHoursInMillis = 3 * oneHourInMillis;

        if (timeUntilExpiry < oneHourInMillis) {
            new AlertDialog.Builder(this)
                    .setTitle("⚠️ Warning")
                    .setMessage("This food will expire in less than 1 hour! It may spoil before pickup. Do you still want to donate?")
                    .setPositiveButton("Yes, Donate", (dialog, which) -> {})
                    .setNegativeButton("Change Time", (dialog, which) -> {
                        editTextExpiryTime.setText("");
                        expiryCalendar.setTimeInMillis(currentTime + oneHourInMillis);
                    })
                    .show();
        } else if (timeUntilExpiry < threeHoursInMillis) {
            Toast.makeText(this,
                    "⚠️ Note: This food will expire in " + (timeUntilExpiry / oneHourInMillis) + " hours",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        buttonGetLocation.setEnabled(false);
        Toast.makeText(this, "Getting location...", Toast.LENGTH_SHORT).show();

        locationHelper.getCurrentLocation(new LocationHelper.LocationCallback() {
            @Override
            public void onLocationReceived(String address) {
                progressBar.setVisibility(View.GONE);
                buttonGetLocation.setEnabled(true);
                editTextPickupAddress.setText(address);
                Toast.makeText(AddFoodActivity.this, "Location found!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                buttonGetLocation.setEnabled(true);
                Toast.makeText(AddFoodActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void validateAndAddFood() {
        final String foodName = editTextFoodName.getText().toString().trim();
        final String quantity = editTextQuantity.getText().toString().trim();
        final String servesStr = editTextServes.getText().toString().trim();
        final String description = editTextDescription.getText().toString().trim();
        final String preparationTime = editTextPreparationTime.getText().toString().trim();
        final String expiryTimeText = editTextExpiryTime.getText().toString().trim();
        final String address = editTextPickupAddress.getText().toString().trim();

        // Determine food type from selected chip
        final String foodType;
        int checkedChipId = chipGroupFoodType.getCheckedChipId();
        if (checkedChipId == R.id.chipNonVegetarian) {
            foodType = "Non-Vegetarian";
        } else if (checkedChipId == R.id.chipVegan) {
            foodType = "Vegan";
        } else {
            foodType = "Vegetarian"; // chipVegetarian is default
        }

        // Basic validations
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
        if (TextUtils.isEmpty(preparationTime)) {
            editTextPreparationTime.setError("Preparation time is required");
            return;
        }
        if (TextUtils.isEmpty(expiryTimeText)) {
            editTextExpiryTime.setError("Expiry time is required");
            return;
        }
        if (TextUtils.isEmpty(address)) {
            editTextPickupAddress.setError("Pickup address is required");
            return;
        }

        // Check if expiry is after preparation
        if (expiryCalendar.getTimeInMillis() <= preparationCalendar.getTimeInMillis()) {
            editTextExpiryTime.setError("Expiry time must be after preparation time");
            return;
        }
        // Check if expiry is in the past
        if (expiryCalendar.getTimeInMillis() <= System.currentTimeMillis()) {
            editTextExpiryTime.setError("Expiry time cannot be in the past");
            return;
        }

        final int serves = Integer.parseInt(servesStr);

        // Final warning for very short expiry
        final long timeUntilExpiry = expiryCalendar.getTimeInMillis() - System.currentTimeMillis();
        final long oneHourInMillis = 60 * 60 * 1000;

        if (timeUntilExpiry < oneHourInMillis) {
            new AlertDialog.Builder(this)
                    .setTitle("⚠️ Critical Warning")
                    .setMessage("This food expires in less than 1 hour! It will likely spoil before anyone can pick it up. Are you sure you want to donate?")
                    .setPositiveButton("Yes, Donate", (dialog, which) -> addFoodItem(foodName, quantity, serves, description, foodType, address))
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            addFoodItem(foodName, quantity, serves, description, foodType, address);
        }
    }

    private void addFoodItem(String foodName, String quantity, int serves, String description,
                             String foodType, String address) {
        progressBar.setVisibility(View.VISIBLE);
        buttonSubmit.setEnabled(false);

        final String donorId = mAuth.getCurrentUser().getUid();
        final String donorName = sharedPrefManager.getUserName();
        final String donorPhone = sharedPrefManager.getUserPhone();

        Toast.makeText(this, "Saving as donor: " + donorId, Toast.LENGTH_SHORT).show();

        FoodItem foodItem = new FoodItem();
        foodItem.setDonorId(donorId);
        foodItem.setDonorName(donorName);
        foodItem.setDonorPhone(donorPhone);
        foodItem.setFoodName(foodName);
        foodItem.setFoodType(foodType);
        foodItem.setQuantity(quantity);
        foodItem.setServes(serves);
        foodItem.setDescription(description);
        foodItem.setPreparationTime(preparationCalendar.getTimeInMillis());
        foodItem.setExpiryTime(expiryCalendar.getTimeInMillis());
        foodItem.setPickupAddress(address);
        foodItem.setLatitude(0);
        foodItem.setLongitude(0);
        foodItem.setStatus("available");
        foodItem.setCreatedAt(System.currentTimeMillis());

        db.collection("foodItems")
                .add(foodItem)
                .addOnSuccessListener(documentReference -> {
                    progressBar.setVisibility(View.GONE);
                    buttonSubmit.setEnabled(true);
                    Toast.makeText(AddFoodActivity.this,
                            "✅ Food added! ID: " + documentReference.getId(),
                            Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    buttonSubmit.setEnabled(true);
                    Toast.makeText(AddFoodActivity.this, "❌ Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                });
    }
}
