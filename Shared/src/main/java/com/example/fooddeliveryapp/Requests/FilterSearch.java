package com.example.fooddeliveryapp.Requests;
import java.io.Serializable;
public class FilterSearch implements Serializable{

    protected String id;
    protected String foodCategory;
    protected float stars;
    protected int priceRange; //1=$, 2=$$, 3=$$$
    protected double Latitude;
    protected double Longitude;
    protected int numOfWorkers = 0;

    public FilterSearch(String foodCategory, float stars, int priceRange){
        this.id = null;
        this.foodCategory = foodCategory;
        this.stars = stars;
        this.priceRange = priceRange;
    }

    public FilterSearch(String foodCategory, float stars, int priceRange, String id){
        this.foodCategory = foodCategory;
        this.stars = stars;
        this.priceRange = priceRange;
        this.id = id;
    }

    public FilterSearch(double latitude, double longitude){
        this.Latitude = latitude;
        this.Longitude = longitude;
    }

    public FilterSearch(String foodCategory){
        this.foodCategory = foodCategory;
    }
    public FilterSearch(int priceRange){
        this.priceRange = priceRange;
    }
    public FilterSearch(float stars){
        this.stars = stars;
    }

    public String getFoodCategory() {
        return foodCategory;
    }

    public int getPriceRange() {
        return priceRange;
    }

    public float getStars() {
        return stars;
    }

    public double getLatitude() {
        return Latitude;
    }

    public double getLongitude() {
        return Longitude;
    }


    public void setPriceRange(int i) {
        priceRange = i;
    }

    public void setFoodCategory(String foodCategory){
        foodCategory = foodCategory;
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public int getNumOfWorkers() { return numOfWorkers; }

    public void setNumOfWorkers(int numOfWorkers) { this.numOfWorkers = numOfWorkers; }

}