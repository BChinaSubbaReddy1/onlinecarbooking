package com.carbooking.model;

public class Car {
    private int id;
    private String brand;
    private String model;
    private String type;      // Sedan, SUV, Hatchback, Electric
    private String fuelType;  // Petrol, Diesel, Electric
    private int year;
    private double dailyRate;
    private boolean available;
    private String plateNumber;

    public Car() {}

    public Car(int id, String brand, String model, String type,
               String fuelType, int year, double dailyRate,
               boolean available, String plateNumber) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.type = type;
        this.fuelType = fuelType;
        this.year = year;
        this.dailyRate = dailyRate;
        this.available = available;
        this.plateNumber = plateNumber;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getFullName() { return brand + " " + model; }

    @Override
    public String toString() {
        return String.format("Car{id=%d, name=%s %s, type=%s, rate=%.2f, available=%b}",
            id, brand, model, type, dailyRate, available);
    }
}
