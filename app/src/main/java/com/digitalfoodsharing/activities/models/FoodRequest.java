package com.digitalfoodsharing.activities.models;

import java.io.Serializable;

public class FoodRequest implements Serializable {
    private String requestId;
    private String foodId;
    private String foodName;
    private String donorId;
    private String donorName;
    private String donorPhone;
    private String requesterId;
    private String requesterName;
    private String status; // pending, approved, completed, cancelled
    private long requestTime;
    private long pickupTime;

    public FoodRequest() {
    }

    // Getters and Setters
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getFoodId() { return foodId; }
    public void setFoodId(String foodId) { this.foodId = foodId; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public String getDonorId() { return donorId; }
    public void setDonorId(String donorId) { this.donorId = donorId; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public String getDonorPhone() { return donorPhone; }
    public void setDonorPhone(String donorPhone) { this.donorPhone = donorPhone; }

    public String getRequesterId() { return requesterId; }
    public void setRequesterId(String requesterId) { this.requesterId = requesterId; }

    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getRequestTime() { return requestTime; }
    public void setRequestTime(long requestTime) { this.requestTime = requestTime; }

    public long getPickupTime() { return pickupTime; }
    public void setPickupTime(long pickupTime) { this.pickupTime = pickupTime; }
}