package com.carbooking.model;

import java.util.Date;

public class Booking {
    public enum Status { ACTIVE, COMPLETED, CANCELLED }

    private int id;
    private int userId;
    private int carId;
    private String carName;
    private Date fromDate;
    private Date toDate;
    private int days;
    private double dailyRate;
    private double subtotal;
    private double tax;
    private double totalAmount;
    private Status status;
    private String pickupLocation;
    private String paymentMethod;

    public Booking() {}

    public Booking(int id, int userId, int carId, String carName,
                   Date fromDate, Date toDate, double dailyRate, String pickupLocation) {
        this.id = id;
        this.userId = userId;
        this.carId = carId;
        this.carName = carName;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.dailyRate = dailyRate;
        this.pickupLocation = pickupLocation;
        this.status = Status.ACTIVE;
        calculateAmount();
    }

    public void calculateAmount() {
        long diffMs = toDate.getTime() - fromDate.getTime();
        this.days = (int) (diffMs / (1000L * 60 * 60 * 24));
        this.subtotal = days * dailyRate;
        this.tax = subtotal * 0.18;  // 18% GST
        this.totalAmount = subtotal + tax;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getCarId() { return carId; }
    public void setCarId(int carId) { this.carId = carId; }
    public String getCarName() { return carName; }
    public void setCarName(String carName) { this.carName = carName; }
    public Date getFromDate() { return fromDate; }
    public void setFromDate(Date fromDate) { this.fromDate = fromDate; }
    public Date getToDate() { return toDate; }
    public void setToDate(Date toDate) { this.toDate = toDate; }
    public int getDays() { return days; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public double getSubtotal() { return subtotal; }
    public double getTax() { return tax; }
    public double getTotalAmount() { return totalAmount; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    @Override
    public String toString() {
        return String.format("Booking{id=%d, car=%s, days=%d, total=%.2f, status=%s}",
            id, carName, days, totalAmount, status);
    }
}
