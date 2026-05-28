package com.example.fooddeliveryapp.Requests;

import com.example.fooddeliveryapp.Model.Product;

import java.io.Serial;
import java.io.Serializable;

public class Statistics implements Serializable {

    String id;
    String foodCategory;     //eg. pizzeria
    Product productCategory; //eg. salad
    int numOfWorkers;

    public Statistics(Product productCategory) {
        this.productCategory = productCategory;
        this.id = null;
        this.numOfWorkers = 0;
    }

    public Statistics(String foodCategory){
        this.foodCategory=foodCategory;
        this.id = null;
        this.numOfWorkers = 0;
    }

    public String getFoodCategory() {
        return foodCategory;
    }

    public void setFoodCategory(String foodCategory) {
        this.foodCategory = foodCategory;
    }

    public Product getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(Product productCategory) {
        this.productCategory = productCategory;
    }


    //The idea is that the manager will either request the statistics based on FoodCategory or ProductCategory

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public int getNumOfWorkers() { return numOfWorkers; }

    public void setNumOfWorkers(int numOfWorkers) { this.numOfWorkers = numOfWorkers; }


    @Override
    public String toString() {
        return "Statistics{" +
                "id='" + id + '\'' +
                ", foodCategory='" + foodCategory + '\'' +
                ", productCategory=" + productCategory +
                ", numOfWorkers=" + numOfWorkers +
                '}';
    }
}