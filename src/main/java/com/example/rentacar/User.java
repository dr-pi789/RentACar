package com.example.rentacar;

import java.io.Serializable;

public abstract class User implements Serializable {

    final private int id;
    final private String name;
    final private String userType;
    private String password;

    public User(int id, String name, String userType, String password) {
        this.id = id;
        this.name = name;
        this.userType = userType;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUserType() {
        return userType;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", userType='" + userType + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
