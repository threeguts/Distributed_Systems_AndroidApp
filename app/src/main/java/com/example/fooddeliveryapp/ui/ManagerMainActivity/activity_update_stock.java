package com.example.fooddeliveryapp.ui.ManagerMainActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.fooddeliveryapp.Model.Product;
import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.Requests.FilterSearch;
import com.example.fooddeliveryapp.Requests.ManagerRequest;
import com.example.fooddeliveryapp.R; // Make sure R is imported

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class activity_update_stock extends AppCompatActivity {

    private static final String TAG = "UpdateStockActivity";
    private static final String MASTER_IP = "10.0.2.2";
    private static final int MASTER_PORT = 9090;

    // UI Elements
    private TextView titleTextView;
    private TextView statusTextView;
    private ProgressBar loadingSpinner;
    private LinearLayout dynamicContentContainer;
    private Button updateButton;
    private ImageButton backbtn;


    private ArrayList<Store> storeList;
    private Product selectedProduct = null;
    private EditText newQuantityEditText = null;


    private ExecutorService executorService;
    private Handler mainHandler;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_stock);

        titleTextView = findViewById(R.id.title_text_view);
        statusTextView = findViewById(R.id.status_text_view);
        loadingSpinner = findViewById(R.id.loading_spinner);
        dynamicContentContainer = findViewById(R.id.dynamic_content_container);
        updateButton = findViewById(R.id.update_button);

        backbtn = findViewById(R.id.back_button_custom);
        backbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_update_stock.this,activity_manager_ui.class);
                startActivity(intent);
            }
        });

        titleTextView.setText("Update Product Stock");
        updateButton.setEnabled(false);

        storeList = new ArrayList<>();

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        fetchStoresAndDisplay();
    }

    private void fetchStoresAndDisplay() {
        Log.d(TAG, "fetchStoresAndDisplay() called for refresh.");
        mainHandler.post(() -> {
            loadingSpinner.setVisibility(View.VISIBLE);
            statusTextView.setText("Fetching restaurants and their products...");
            dynamicContentContainer.removeAllViews();
        });

        executorService.execute(() -> {
            try (Socket socket = new Socket(MASTER_IP, MASTER_PORT);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                Log.d(TAG, "Connected to Master Server: " + MASTER_IP + ":" + MASTER_PORT);

                FilterSearch request = new FilterSearch(null, 0.0f, 0);
                out.reset();
                out.writeObject(request);
                out.flush();
                Log.d(TAG, "Sent FilterSearch request for all stores.");

                Object response = in.readObject();

                if (response instanceof ArrayList) {
                    storeList = (ArrayList<Store>) response;
                    Log.d(TAG, "Received " + storeList.size() + " stores.");

                    if (storeList.isEmpty()) {
                        mainHandler.post(() -> {
                            statusTextView.setText("No restaurants available.");
                            loadingSpinner.setVisibility(View.GONE);
                        });
                        return;
                    }

                    mainHandler.post(() -> {
                        loadingSpinner.setVisibility(View.GONE);
                        statusTextView.setText("Select a product to update:");
                        displayRestaurantsAndProducts(storeList);
                    });

                } else if (response instanceof String) {
                    String serverErrorMessage = (String) response;
                    Log.e(TAG, "SERVER ERROR: " + serverErrorMessage);
                    mainHandler.post(() -> {
                        statusTextView.setText("Error: " + serverErrorMessage);
                        loadingSpinner.setVisibility(View.GONE);
                    });
                } else {
                    Log.e(TAG, "UNEXPECTED RESPONSE TYPE: " + (response != null ? response.getClass().getName() : "null"));
                    mainHandler.post(() -> {
                        statusTextView.setText("Error: Unexpected server response.");
                        loadingSpinner.setVisibility(View.GONE);
                    });
                }

            } catch (IOException | ClassNotFoundException e) {
                Log.e(TAG, "NETWORK/DATA ERROR: " + e.getMessage(), e);
                mainHandler.post(() -> {
                    statusTextView.setText("Network error. Check connection/server.");
                    loadingSpinner.setVisibility(View.GONE);
                });
            } catch (Exception e) {
                Log.e(TAG, "UNHANDLED EXCEPTION: " + e.getClass().getSimpleName(), e);
                mainHandler.post(() -> {
                    statusTextView.setText("An unexpected error occurred.");
                    loadingSpinner.setVisibility(View.GONE);
                });
            }
        });
    }

    private void displayRestaurantsAndProducts(List<Store> stores) {
        dynamicContentContainer.removeAllViews();
        selectedProduct = null;
        newQuantityEditText = null;
        updateButton.setEnabled(false);

        for (Store store : stores) {
            TextView storeNameTextView = new TextView(this);
            storeNameTextView.setText(store.getStoreName() + " (" + store.getFoodCategory() + ")");
            storeNameTextView.setTextSize(20);
            storeNameTextView.setTextColor(Color.DKGRAY);
            storeNameTextView.setPadding(0, 16, 0, 8);
            dynamicContentContainer.addView(storeNameTextView);

            if (store.getProducts() == null || store.getProducts().isEmpty()) {
                TextView noProductsText = new TextView(this);
                noProductsText.setText("   No products listed for this restaurant.");
                noProductsText.setPadding(24, 0, 0, 8);
                dynamicContentContainer.addView(noProductsText);
            } else {

                LinearLayout productButtonsContainer = new LinearLayout(this);
                productButtonsContainer.setOrientation(LinearLayout.VERTICAL);

                productButtonsContainer.setPadding(24, 0, 0, 0);

                for (Product product : store.getProducts()) {
                    Button productButton = new Button(this);
                    productButton.setText(product.getProductName() + " (Type: " + product.getProductType() + ", Price: $" + String.format("%.2f", product.getPrice()) + ", Current Stock: " + product.getAvailableAmount() + ")");
                    productButton.setTag(new ProductSelectionTag(store, product));
                    styleButton(productButton, false);

                    productButton.setOnClickListener(v -> {

                        for (int i = 0; i < dynamicContentContainer.getChildCount(); i++) {
                            View child = dynamicContentContainer.getChildAt(i);
                            if (child instanceof LinearLayout) {
                                LinearLayout productsInnerLayout = (LinearLayout) child;
                                for (int j = 0; j < productsInnerLayout.getChildCount(); j++) {
                                    View productChild = productsInnerLayout.getChildAt(j);
                                    if (productChild instanceof Button) {
                                        styleButton((Button) productChild, false);
                                    } else if (productChild instanceof EditText) {
                                        productsInnerLayout.removeView(productChild);
                                    } else if (productChild instanceof TextView && ((TextView)productChild).getText().toString().contains("Enter new available amount")) {
                                        productsInnerLayout.removeView(productChild);
                                    }
                                }
                            }
                        }


                        styleButton(productButton, true);

                        ProductSelectionTag tag = (ProductSelectionTag) v.getTag();
                        selectedProduct = tag.product;

                        LinearLayout parentLayout = (LinearLayout) productButton.getParent();
                        displayQuantityInput(parentLayout, selectedProduct);

                        statusTextView.setText("Selected: " + tag.store.getStoreName() + " -> " + selectedProduct.getProductName() + ". Enter new quantity:");
                        updateButton.setEnabled(true);
                        updateButton.setOnClickListener(button -> attemptUpdateStock(tag.store, selectedProduct));
                    });
                    productButtonsContainer.addView(productButton);
                }
                dynamicContentContainer.addView(productButtonsContainer);
            }
        }
    }


    private static class ProductSelectionTag {
        Store store;
        Product product;

        ProductSelectionTag(Store store, Product product) {
            this.store = store;
            this.product = product;
        }
    }

    private void displayQuantityInput(LinearLayout parentLayout, Product productToUpdate) {
        if (newQuantityEditText != null && newQuantityEditText.getParent() instanceof LinearLayout) {
            ((LinearLayout) newQuantityEditText.getParent()).removeView(newQuantityEditText);
        }
        View existingPrompt = parentLayout.findViewWithTag("quantity_prompt_tag");
        if (existingPrompt != null) {
            parentLayout.removeView(existingPrompt);
        }


        TextView quantityPrompt = new TextView(this);
        quantityPrompt.setText("Enter new available amount (current: " + productToUpdate.getAvailableAmount() + "):");
        quantityPrompt.setPadding(0, 16, 0, 4);
        quantityPrompt.setTag("quantity_prompt_tag"); // Add a tag to easily find and remove later
        parentLayout.addView(quantityPrompt);


        newQuantityEditText = new EditText(this);
        newQuantityEditText.setHint("e.g., 100");
        newQuantityEditText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); // Only numbers
        newQuantityEditText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        parentLayout.addView(newQuantityEditText);
    }

    private void attemptUpdateStock(Store store, Product product) {
        if (store == null || product == null) {
            Toast.makeText(this, "Internal error: Store or product not selected correctly.", Toast.LENGTH_SHORT).show();
            return;
        }

        String quantityStr = newQuantityEditText.getText().toString();
        if (quantityStr.isEmpty()) {
            Toast.makeText(this, "Please enter a new quantity.", Toast.LENGTH_SHORT).show();
            return;
        }

        int newAvailableAmount;
        try {
            newAvailableAmount = Integer.parseInt(quantityStr);
            if (newAvailableAmount < 0) {
                Toast.makeText(this, "Quantity must be non-negative.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid quantity. Please enter a valid number.", Toast.LENGTH_SHORT).show();
            return;
        }


        updateButton.setEnabled(false);
        loadingSpinner.setVisibility(View.VISIBLE);
        statusTextView.setText("Updating stock...");

        sendUpdateRequest(store, product, newAvailableAmount);
    }

    private void sendUpdateRequest(Store store, Product product, int newAmount) {
        executorService.execute(() -> {
            try (Socket socket = new Socket(MASTER_IP, MASTER_PORT);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                Log.d(TAG, "Connected to Master Server for update.");

                ManagerRequest managerRequest = new ManagerRequest(
                        ManagerRequest.ActionType.UPDATE_AVAILABILITY,
                        store,
                        product,
                        newAmount
                );

                out.reset();
                out.writeObject(managerRequest);
                out.flush();
                Log.d(TAG, "Sent UPDATE_AVAILABILITY request for " + product.getProductName() + " to " + newAmount);

                Object response = in.readObject();

                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    updateButton.setEnabled(true);

                    if (response instanceof String && ((String) response).equals("Product updated successfully")) {
                        Toast.makeText(activity_update_stock.this, "Stock updated successfully!", Toast.LENGTH_LONG).show();
                        statusTextView.setText("Stock updated for " + product.getProductName() + ". Select another product to update.");
                        product.setAvailableAmount(newAmount);
                        fetchStoresAndDisplay();
                    } else if (response instanceof String) {
                        Toast.makeText(activity_update_stock.this, "Update failed: " + response, Toast.LENGTH_LONG).show();
                        statusTextView.setText("Update failed. " + response);
                        Log.e(TAG, "Update failed from server: " + response);
                    } else {
                        Toast.makeText(activity_update_stock.this, "Update failed: Unexpected response.", Toast.LENGTH_LONG).show();
                        statusTextView.setText("Update failed. Unexpected response.");
                        Log.e(TAG, "Unexpected response type during update: " + (response != null ? response.getClass().getName() : "null"));
                    }
                });

            } catch (IOException | ClassNotFoundException e) {
                Log.e(TAG, "NETWORK/DATA ERROR during update: " + e.getMessage(), e);
                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    updateButton.setEnabled(true);
                    Toast.makeText(activity_update_stock.this, "Network error during update.", Toast.LENGTH_LONG).show();
                    statusTextView.setText("Network error during update. Check connection/server.");
                });
            } catch (Exception e) {
                Log.e(TAG, "UNHANDLED EXCEPTION during update: " + e.getClass().getSimpleName(), e);
                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    updateButton.setEnabled(true);
                    Toast.makeText(activity_update_stock.this, "An unexpected error occurred during update.", Toast.LENGTH_LONG).show();
                    statusTextView.setText("An unexpected error occurred during update.");
                });
            }
        });
    }

    private void styleButton(Button button, boolean isSelected) {
        if (isSelected) {
            button.setBackgroundColor(ContextCompat.getColor(this, com.google.android.material.R.color.design_default_color_primary));
            button.setTextColor(Color.WHITE);
        } else {
            button.setBackgroundColor(Color.LTGRAY);
            button.setTextColor(Color.BLACK);
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdownNow();
            Log.d(TAG, "ExecutorService shut down.");
        }
    }
}