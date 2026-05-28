package com.example.fooddeliveryapp.Model;


import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;

public class Store implements Serializable {

    @SerializedName("RestaurantName") // Matches "RestaurantName" in JSON
    public String StoreName;

    @SerializedName("Latitude") // Matches "Latitude" in JSON
    public double Latitude;

    @SerializedName("Longitude") // Matches "Longitude" in JSON
    public double Longitude;

    @SerializedName("FoodCategory") // Matches "FoodCategory" in JSON
    public String FoodCategory;

    @SerializedName("Stars") // Matches "Stars" in JSON
    public float Stars;

    @SerializedName("NoOfReviews") // Matches "NoOfReviews" in JSON
    public int noOfReviews;

    public float revenue;
    int LogoResourceId;
    public int sales;
    public int priceRange;

    @SerializedName("RestaurantLogo") // Matches "RestaurantLogo" in JSON
    public String Logo; //Logo's address

    @SerializedName("Products") // Matches "Products" in JSON
    private ArrayList<Product> products;

    public Store(String storeName, double Latitude, double Longitude, String FoodCategory, float Stars, int noOfReviews, String Logo, ArrayList<Product> products){
        this.StoreName = storeName;
        this.Latitude = Latitude;
        this.Longitude = Longitude;
        this.FoodCategory = FoodCategory;
        this.Stars = Stars;
        this.noOfReviews = noOfReviews;
        this.Logo = Logo;
        this.LogoResourceId = 0;
        this.sales = getSales();
        this.products = products;
        this.priceRange = getPriceRange();

    }

    public void updateSales(){
        sales++;
    }

    public String getStoreName() {
        return StoreName;
    }

    //Get products by their category
    public ArrayList<Product> getProductsByType(String productType){
        ArrayList<Product> result = new ArrayList<>();
        if (products != null) { // Added null check for safety
            for (Product p : products) {
                if (p.getProductType() != null && p.getProductType().equals(productType)) { // Added null check
                    result.add(p);
                }
            }
        }
        return result;
    }

    public void addRevenue(float revenue){
        this.revenue += revenue;
    }

    public String getFoodCategory() {
        return FoodCategory;
    }

    public void setFoodCategory(String foodCategory) {
        this.FoodCategory = foodCategory;
    }

    public  String addProduct(Product product){
        if (products == null) { // Initialize if null
            products = new ArrayList<>();
        }
        for (Product p : products){
            if (p.getProductName().equals(product.getProductName())){
                return "Product Already Exists";
            }
        }
        products.add(product);
        return "Product Added";
    }

    public String removeProduct(Product product){
        if (products != null) { // Added null check
            for (Product p : products) {
                if (p.getProductName().equals(product.getProductName())){
                    products.remove(p);
                    return "Product Removed";
                }
            }
        }
        return "Product Not Found";
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public int getProductIndex(Product product){
        if (products != null) { // Added null check
            for (int i = 0; i < products.size(); i++) {
                if (    products.get(i).getProductId().equals(product.getProductId()) &&
                        products.get(i).getProductName().equals(product.getProductName()) &&
                        products.get(i).getProductType().equals(product.getProductType())   ){
                    return i;
                }
            }
        }
        return -1;
    }

    public void setProducts(ArrayList<Product> products) {
        this.products = products;
    }

    public float getRevenue() {
        return revenue;
    }

    public int getSales() {
        return sales;
    }

    public void addVote(int newReview) {
        if (newReview < 1 || newReview > 5) {
            throw new IllegalArgumentException("Vote must be between 1 and 5");
        }
        float totalStars = this.Stars * this.noOfReviews;
        this.noOfReviews++;
        this.Stars = ((totalStars + newReview) / this.noOfReviews);
    }

    public float getStars() {
        return Stars;
    }

    public double getLatitude() {
        return Latitude;
    }

    public double getLongitude() {
        return Longitude;
    }

    public int getPriceRange(){
        float range = 0;
        if (products != null && !products.isEmpty()) { // Added null and empty check
            for (Product product : products) {
                range += product.getPrice();
            }
            range = range / products.size();
        } else {
            return 0; // Or some default value if no products
        }


        if(range <= 5.0f){
            priceRange = 1; //$
        }else if(range <= 15.0f){
            priceRange = 2; //$$
        }else{
            priceRange = 3; //$$$
        }
        return priceRange;
    }

    public void setPriceRange() {
        this.priceRange = getPriceRange();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        Store store = (Store) o;
        return Double.compare(Latitude, store.Latitude) == 0 && Double.compare(Longitude, store.Longitude) == 0 && StoreName.equals(store.StoreName) && FoodCategory.equals(store.FoodCategory);
    }

    @Override
    public int hashCode() {
        int result = StoreName.hashCode();
        result = 31 * result + Double.hashCode(Latitude);
        result = 31 * result + Double.hashCode(Longitude);
        result = 31 * result + FoodCategory.hashCode();
        return result;
    }

    public String getLogo() {
        return Logo;
    }

    public void setLogoResourceId(int logoResourceId) {
        LogoResourceId = logoResourceId;
    }

    public int getLogoResourceId() {
        return LogoResourceId;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nStore Details:\n");
        sb.append("  Name         : ").append(StoreName).append("\n");
        sb.append("  Location     : (").append(Latitude).append(", ").append(Longitude).append(")\n");
        sb.append("  Category     : ").append(FoodCategory).append("\n");
        sb.append("  Stars        : ").append(Stars).append(" ★ (").append(noOfReviews).append(" reviews)\n");
        sb.append("  Revenue      : $").append(String.format("%.2f", revenue)).append("\n");
        sb.append("  Logo         : ").append(Logo).append("\n");
        sb.append("  Sales        : ").append(sales).append("\n");
        sb.append("  Price Range  : ").append("$".repeat(priceRange)).append("\n");
        return sb.toString();
    }

    public String ClientToString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nStore Details:\n");
        sb.append("  Name         : ").append(StoreName).append("\n");
        sb.append("  Location     : (").append(Latitude).append(", ").append(Longitude).append(")\n");
        sb.append("  Category     : ").append(FoodCategory).append("\n");
        sb.append("  Stars        : ").append(Stars).append(" ★ (").append(noOfReviews).append(" reviews)\n");
        sb.append("  Logo         : ").append(Logo).append("\n");
        sb.append("  Price Range  : ").append("$".repeat(priceRange)).append("\n");
        return sb.toString();
    }


}