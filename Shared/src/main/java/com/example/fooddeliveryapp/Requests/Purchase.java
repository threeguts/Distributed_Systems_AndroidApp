package com.example.fooddeliveryapp.Requests;

import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.Model.Product;
import java.io.Serializable;

public class Purchase implements Serializable{

    protected Store store;
    protected Product product;
    protected int quantity;

    public Purchase(Store store, Product product, int quantity){
        this.store = store;
        this.product = product;
        this.quantity = quantity;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
