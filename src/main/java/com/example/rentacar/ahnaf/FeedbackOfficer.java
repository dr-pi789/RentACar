package com.example.rentacar.ahnaf;

import com.example.rentacar.User;

public class FeedbackOfficer extends User {

    public FeedbackOfficer(int id, String name, String userType, String password) {
        super(id, name, userType, password);
    }

    @Override
    public String toString() {
        return "FeedbackOfficer{}";
    }
}
