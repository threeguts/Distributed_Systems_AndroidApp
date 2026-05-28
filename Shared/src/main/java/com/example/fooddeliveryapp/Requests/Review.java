package com.example.fooddeliveryapp.Requests;

import com.example.fooddeliveryapp.Model.Store;
import java.io.Serializable;

public class Review implements Serializable{

    protected Store store;
    int stars;

    public Review(Store store, int stars){
        this.store = store;
        this.stars = stars;
    }

    public Store getStore() {return store; }
    public int getStars() { return stars; }

    public void setStore(Store store) { this.store = store; }
    public void setStars(int stars) { this.stars = stars;}
    }
