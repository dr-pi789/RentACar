package com.example.rentacar.alishba;

import com.example.rentacar.User;

public class Customer extends User {

    private float balance = 10000f;

    public Customer(int id, String name, String userType, String password) {
        super(id, name, userType, password);
    }

    public float getBalance() {
        return balance;
    }

    public void setBalance(float balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "balance=" + balance +
                '}';
    }
}
