package com.example.rentacar;

import java.io.Serializable;

public class Car implements Serializable {

    final private int carId;
    final private String model;
    private float rentalPrice;
    private String rentalStatus;
    private String availabilityStatus;

    public Car(int carId, String model, float rentalPrice, String rentalStatus, String availabilityStatus) {
        this.carId = carId;
        this.model = model;
        this.rentalPrice = rentalPrice;
        this.rentalStatus = rentalStatus;
        this.availabilityStatus = availabilityStatus;
    }

    public int getCarId() {
        return carId;
    }

    public String getModel() {
        return model;
    }

    public float getRentalPrice() {
        return rentalPrice;
    }

    public void setRentalPrice(float rentalPrice) {
        this.rentalPrice = rentalPrice;
    }

    public String getRentalStatus() {
        return rentalStatus;
    }

    public void setRentalStatus(String rentalStatus) {
        this.rentalStatus = rentalStatus;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    @Override
    public String toString() {
        return "Car{" +
                "carId=" + carId +
                ", model='" + model + '\'' +
                ", rentalPrice=" + rentalPrice +
                ", rentalStatus='" + rentalStatus + '\'' +
                ", availabilityStatus='" + availabilityStatus + '\'' +
                '}';
    }
}
