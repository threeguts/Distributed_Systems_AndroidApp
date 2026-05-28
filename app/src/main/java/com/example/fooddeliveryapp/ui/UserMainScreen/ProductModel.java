package com.example.fooddeliveryapp.ui.UserMainScreen;

public class ProductModel{
    String productName;
    float productPrice;

    int quantity;
    public ProductModel(String productName, float productPrice, int quality) {
        this.productName = productName;
        this.productPrice = productPrice;
        this.quantity=0;
    }

    public String getDummyProductName() {
        return productName;
    }

    public float getDummyProductPrice() {
        return productPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}





