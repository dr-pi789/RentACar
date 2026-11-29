package com.example.rentacar;

import com.example.rentacar.alishba.Customer;

import java.io.Serializable;

public class Payment implements Serializable {

    final private Customer customer;
    final private Car car;
    private float paymentAmount;

    public Payment(Customer customer, Car car, float paymentAmount) {
        this.customer = customer;
        this.car = car;
        this.paymentAmount = paymentAmount;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Car getCar() {
        return car;
    }

    public float getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(float paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "customer=" + customer +
                ", car=" + car +
                ", paymentAmount=" + paymentAmount +
                '}';
    }
}
