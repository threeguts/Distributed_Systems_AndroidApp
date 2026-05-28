package com.example.fooddeliveryapp.AppUser;

import java.io.Serializable;

public class AppUser implements Serializable {
    private String username;
    private String password;
    private String email;
    private boolean isManager;
    public float Latitude;
    public float Longitude;

    public AppUser(){}

    public AppUser(String username, String password){
        this.username = username;
        this.password = password;
        this.isManager = false;
        this.Latitude = 0;
        this.Longitude = 0;
    }
    public AppUser(String username, String password, boolean isManager, float latitude, float longitude) {
        this.username = username;
        this.password = password;
        this.isManager = isManager;
        this.Latitude = latitude;
        this.Longitude = longitude;
    }
    //Used mainly for managers instead of simple clients.
    public AppUser(String username, String password, boolean isManager){
        this.username = username;
        this.password = password;
        this.isManager = isManager;
        this.Latitude = 0;
        this.Longitude = 0;
    }

    public String getUsername(){
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public float getLatitude() {
        return Latitude;
    }

    public void setLatitude(float latitude) {
        Latitude = latitude;
    }

    public float getLongitude() {
        return Longitude;
    }

    public void setLongitude(float longitude) {
        Longitude = longitude;
    }

}
