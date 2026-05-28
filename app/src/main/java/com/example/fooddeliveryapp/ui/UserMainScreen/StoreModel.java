package com.example.fooddeliveryapp.ui.UserMainScreen;

public class StoreModel{
    String storeName;
    String storeCategory;
    int priceRange;
    int logo;

    public StoreModel(String storeName, String storeCategory, int priceRange, int logo) {
        this.storeName = storeName;
        this.storeCategory = storeCategory;
        this.priceRange = priceRange;
        this.logo = logo;
    }

    public String getDummyStoreName() {
        return storeName;
    }

    public String getDummyStoreCategory() {
        return storeCategory;
    }

    public int getDummyPriceRange() {
        return priceRange;
    }

    public int getLogo() {
        return logo;
    }
}



