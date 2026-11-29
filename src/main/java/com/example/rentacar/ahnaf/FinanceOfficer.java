package com.example.rentacar.ahnaf;

import com.example.rentacar.User;

public class FinanceOfficer extends User {

    public FinanceOfficer(int id, String name, String userType, String password) {
        super(id, name, userType, password);
    }

    @Override
    public String toString() {
        return "FinanceOfficer{}";
    }
}
