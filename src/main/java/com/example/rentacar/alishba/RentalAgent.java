package com.example.rentacar.alishba;

import com.example.rentacar.User;

public class RentalAgent extends User {

    public RentalAgent(int id, String name, String userType, String password) {
        super(id, name, userType, password);
    }

    @Override
    public String toString() {
        return "RentalAgent{}";
    }
}
