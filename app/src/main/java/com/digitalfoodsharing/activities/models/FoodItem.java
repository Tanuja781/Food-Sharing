package com.digitalfoodsharing.activities.models;

import java.io.Serializable;

public class FoodItem implements Serializable {  // Add implements Serializable
    private String foodId;
    private String donorId;
    private String donorName;
    private String donorPhone;
    private String foodName;
    private String foodType;
    private String quantity;
    private int serves;
    private String description;
    private long expiryTime;
    private String pickupAddress;
    private double latitude;
    private double longitude;
    private String status;
    private long createdAt;
    private long preparationTime;

    public FoodItem() {
    }
    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }

    public boolean isExpiringSoon() {
        long timeUntilExpiry = expiryTime - System.currentTimeMillis();
        long threeHoursInMillis = 3 * 60 * 60 * 1000; // 3 hours
        return timeUntilExpiry > 0 && timeUntilExpiry <= threeHoursInMillis;
    }

    public long getHoursUntilExpiry() {
        long timeUntilExpiry = expiryTime - System.currentTimeMillis();
        return timeUntilExpiry / (60 * 60 * 1000);
    }

    public long getMinutesUntilExpiry() {
        long timeUntilExpiry = expiryTime - System.currentTimeMillis();
        return timeUntilExpiry / (60 * 1000);
    }
    // Getters and Setters
    public long getPreparationTime() { return preparationTime; }
    public void setPreparationTime(long preparationTime) { this.preparationTime = preparationTime; }

    public String getFoodId() { return foodId; }
    public void setFoodId(String foodId) { this.foodId = foodId; }

    public String getDonorId() { return donorId; }
    public void setDonorId(String donorId) { this.donorId = donorId; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public String getDonorPhone() { return donorPhone; }
    public void setDonorPhone(String donorPhone) { this.donorPhone = donorPhone; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public String getFoodType() { return foodType; }
    public void setFoodType(String foodType) { this.foodType = foodType; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public int getServes() { return serves; }
    public void setServes(int serves) { this.serves = serves; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getExpiryTime() { return expiryTime; }
    public void setExpiryTime(long expiryTime) { this.expiryTime = expiryTime; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}