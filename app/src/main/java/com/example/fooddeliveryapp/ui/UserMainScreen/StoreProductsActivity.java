package com.example.fooddeliveryapp.ui.UserMainScreen;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.fooddeliveryapp.Model.Product;
import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.Requests.Purchase;
import com.example.fooddeliveryapp.ui.SocketManager;

import java.io.IOException;
import java.util.ArrayList;

public class StoreProductsActivity extends AppCompatActivity {

    private Store currentStore;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_details);

        TextView storeNameTextView = findViewById(R.id.StoreName);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewProduct);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("selected_store")) {
            Object receivedObject = intent.getSerializableExtra("selected_store");
            if (receivedObject instanceof Store) {
                currentStore = (Store) receivedObject;
            } else {
                currentStore = null;
            }
        } else {
            Log.e("StoreProductsActivity", "ERROR: Intent does NOT have 'selected_store' extra.");
            Toast.makeText(this, "Error: Store data not provided.", Toast.LENGTH_LONG).show();
        }

        if (currentStore != null) {
            storeNameTextView.setText(currentStore.getStoreName());

            ArrayList<Product> productsForStore = currentStore.getProducts();
            if (productsForStore == null) {
                productsForStore = new ArrayList<>();
            }

            adapter = new ProductAdapter(this, productsForStore);
            recyclerView.setAdapter(adapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));

            if (productsForStore.isEmpty()) {
                Toast.makeText(this, "No products available for this store.", Toast.LENGTH_LONG).show();
            } else {
                Log.d("StoreProductsActivity", "Found " + productsForStore.size() + " products for " + currentStore.getStoreName());
            }

        } else {
            storeNameTextView.setText("Store Not Found/Error");
        }

        ImageButton goBackButton0 = findViewById(R.id.exit_button);
        goBackButton0.setOnClickListener(v -> {
            Intent intent1 = new Intent(StoreProductsActivity.this, UserMainActivity.class);
            startActivity(intent1);
        });

        Button purchaseButton = findViewById(R.id.Purchase);
        purchaseButton.setOnClickListener(v -> {

            ArrayList<Purchase> purchases = adapter.getSelectedPurchases(currentStore); //Get the products of choice

            SocketManager socketManager = SocketManager.getInstance();
            if (!socketManager.isConnected()){
                socketManager.connect();
            }

            if(purchases.isEmpty()){
                Toast.makeText(this, "No products selected.", Toast.LENGTH_SHORT).show();
                return;
            }

            socketManager.networkExecutor.execute(() -> {
                try{
                    for(Purchase purchase : purchases){
                        String response = socketManager.makePurchase(purchase);
                        Log.d("Purchase", "Server response: " + response);
                    }

                    runOnUiThread(() -> {
                        Intent reviewIntent = new Intent(StoreProductsActivity.this, PurchasePopup.class);
                        reviewIntent.putExtra("selected_store", currentStore);
                        startActivity(reviewIntent);
                        finish();
                    });

                } catch (IOException | ClassNotFoundException | IllegalStateException e) {
                    Log.e("SocketManager", "Failed to send purchases", e);
                    runOnUiThread(() -> Toast.makeText(this, "Failed to complete purchase.", Toast.LENGTH_SHORT).show());
                }
            });
        });
    }
}