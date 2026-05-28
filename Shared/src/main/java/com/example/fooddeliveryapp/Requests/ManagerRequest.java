package com.example.fooddeliveryapp.Requests;

import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.Model.Product;
import java.io.Serializable;
public class ManagerRequest implements Serializable {

    public enum ActionType {ADD_PRODUCT, REMOVE_PRODUCT, UPDATE_AVAILABILITY, ADD_STORE}

    private ActionType action;
    private Store store;
    private Product product;
    private int newAvailableAmount;


    public ManagerRequest(ActionType action, Store store, Product product){                         //Generic constructor for ADD and REMOVE
        this.action = action;
        this.store = store;
        this.product = product;
    }


    public ManagerRequest(ActionType action, Store store, Product product, int newAvailableAmount){  //Special constructor for updating availability
        this.action = action;
        this.store = store;
        this.product = product;
        this.newAvailableAmount = newAvailableAmount;
    }


    public ManagerRequest(ActionType action, Store store){                                           //Special constructor for adding a new restaurant
        this.action = action;
        this.store = store;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ActionType getAction() {
        return action;
    }

    public void setAction(ActionType action) {
        this.action = action;
    }

    public int getNewAvailableAmount() {
        return newAvailableAmount;
    }

}
