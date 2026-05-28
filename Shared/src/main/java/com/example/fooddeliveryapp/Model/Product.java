package com.example.fooddeliveryapp.Model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class Product implements Serializable {

    @SerializedName("ProductId")
    public String ProductId;

    @SerializedName("ProductName") // Matches "ProductName" in JSON
    public String ProductName;

    @SerializedName("ProductType") // Matches "ProductType" in JSON
    public String ProductType;

    @SerializedName("AvailableAmount") // Matches "AvailableAmount" in JSON
    public int AvailableAmount;

    @SerializedName("Price") // Matches "Price" in JSON
    public float Price;

    public int sales;

    public Product(String productName, String productType, int availableAmount, float price){
        this.ProductId = UUID.randomUUID().toString();
        this.ProductName = productName;
        this.ProductType = productType;
        this.AvailableAmount = availableAmount;
        this.Price = price;
        this.sales = getSales();
    }

    public Product(String productName){
        this.ProductName = productName;
    }

    public String getProductId() { return ProductId; }
    public float getPrice() {
        return Price;
    }

    public void setPrice(float price) {
        this.Price = price;
    }

    public void updateSales(int soldAmount){
        sales = sales + soldAmount;
    }

    public int getSales() {
        return sales;
    }

    public String getProductName() {
        return ProductName;
    }

    public void setProductName(String productName){
        this.ProductName = productName;
    }

    public int getAvailableAmount(){
        return AvailableAmount;
    }

    public void setAvailableAmount(int availableAmount) {
        this.AvailableAmount = availableAmount;
    }

    public String getProductType() {
        return ProductType;
    }

    public void setProductType(String productType) {
        this.ProductType = productType;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Product product = (Product) o;
        return Objects.equals(ProductId, product.ProductId) &&
                Objects.equals(ProductName, product.ProductName) &&
                Objects.equals(ProductType, product.ProductType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ProductId, ProductName, ProductType);
    }


    @Override
    public String toString() {
        return "  Product Details:\n" +
                "    Name            : " + ProductName + "\n" +
                "    Type            : " + ProductType + "\n" +
                "    Available Amount: " + AvailableAmount + "\n" +
                "    Price           : $" + String.format("%.2f", Price) + "\n";
    }
}