package com.example.rentacar;

import com.example.rentacar.alishba.Customer;

import java.io.Serializable;

public class Feedback implements Serializable {

    final private Car car;
    final private Customer customer;
    private String rating;
    private String review;

    public Feedback(Car car, Customer customer, String rating, String review) {
        this.car = car;
        this.customer = customer;
        this.rating = rating;
        this.review = review;
    }

    public Car getCar() {
        return car;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "car=" + car +
                ", customer=" + customer +
                ", rating='" + rating + '\'' +
                ", review='" + review + '\'' +
                '}';
    }
}
