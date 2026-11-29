package com.example.rentacar;

import com.example.rentacar.alishba.Customer;

import java.io.Serializable;

public class Refund implements Serializable {

    final private Customer customer;
    final private Car car;
    final private Payment payment;
    final private Feedback feedback;
    private String refundStatus;

    public Refund(Customer customer, Car car, Payment payment, Feedback feedback, String refundStatus) {
        this.customer = customer;
        this.car = car;
        this.payment = payment;
        this.feedback = feedback;
        this.refundStatus = refundStatus;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Car getCar() {
        return car;
    }

    public Payment getPayment() {
        return payment;
    }

    public Feedback getFeedback() {
        return feedback;
    }

    public String getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(String refundStatus) {
        this.refundStatus = refundStatus;
    }

    @Override
    public String toString() {
        return "Refund{" +
                "customer=" + customer +
                ", car=" + car +
                ", payment=" + payment +
                ", feedback=" + feedback +
                ", refundStatus='" + refundStatus + '\'' +
                '}';
    }
}
