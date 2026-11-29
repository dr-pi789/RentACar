package com.example.rentacar;

import com.example.rentacar.alishba.Customer;

import java.io.Serializable;

public class Reservation implements Serializable {

    final private int bookingId;
    final private Customer customer;
    final private Car car;
    private String bookingStatus;

    public Reservation(int bookingId, Customer customer, Car car, String bookingStatus) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.car = car;
        this.bookingStatus = bookingStatus;
    }

    public int getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Car getCar() {
        return car;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "bookingId=" + bookingId +
                ", customer=" + customer +
                ", car=" + car +
                ", bookingStatus='" + bookingStatus + '\'' +
                '}';
    }
}
