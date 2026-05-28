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
import com.example.fooddeliveryapp.R;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class activity_add_product extends AppCompatActivity {

    private static final String TAG = "AddProductActivity";
    private static final String MASTER_IP = "10.0.2.2";
    private static final int MASTER_PORT = 9090;

    private TextView titleTextView;
    private TextView statusTextView;
    private ProgressBar loadingSpinner;
    private LinearLayout dynamicContentContainer;
    private Button addProductButton;

    private ImageButton backbtn;

    private ArrayList<Store> storeList;
    private Store selectedStore = null;

    private EditText productNameEditText;
    private EditText productTypeEditText;
    private EditText availableAmountEditText;
    private EditText priceEditText;

    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);


        titleTextView = findViewById(R.id.title_text_view_add_product);
        statusTextView = findViewById(R.id.status_text_view_add_product);
        loadingSpinner = findViewById(R.id.loading_spinner_add_product);
        dynamicContentContainer = findViewById(R.id.dynamic_content_container_add_product);
        addProductButton = findViewById(R.id.add_product_button);

        titleTextView.setText("Add New Product to Menu");
        addProductButton.setText("Add Product");
        addProductButton.setEnabled(false);

        backbtn = findViewById(R.id.back_button_custom);
        backbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_add_product.this, activity_manager_ui.class);
                startActivity(intent);

            }
        });

        storeList = new ArrayList<>();

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        fetchStoresAndDisplay();
    }

    private void fetchStoresAndDisplay() {
        Log.d(TAG, "fetchStoresAndDisplay() called for refresh.");
        mainHandler.post(() -> {
            loadingSpinner.setVisibility(View.VISIBLE);
            statusTextView.setText("Fetching restaurants...");
            dynamicContentContainer.removeAllViews();
            clearProductInputFields();
            selectedStore = null;
            addProductButton.setEnabled(false);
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
                        statusTextView.setText("Select a restaurant to add a product to:");
                        displayRestaurants(storeList);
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

    private void displayRestaurants(List<Store> stores) {
        dynamicContentContainer.removeAllViews();
        clearProductInputFields();
        selectedStore = null;
        addProductButton.setEnabled(false);

        for (Store store : stores) {
            Button storeButton = new Button(this);
            storeButton.setText(store.getStoreName() + " (" + store.getFoodCategory() + ")");
            storeButton.setTextSize(18);
            styleButton(storeButton, false);

            storeButton.setTag(store);

            storeButton.setOnClickListener(v -> {
                for (int i = 0; i < dynamicContentContainer.getChildCount(); i++) {
                    View child = dynamicContentContainer.getChildAt(i);
                    if (child instanceof Button) {
                        styleButton((Button) child, false);
                    }
                }

                styleButton(storeButton, true);

                selectedStore = (Store) v.getTag();
                statusTextView.setText("Selected restaurant: " + selectedStore.getStoreName() + ". Enter new product details:");
                displayNewProductInputFields();
                addProductButton.setEnabled(true);
                addProductButton.setOnClickListener(button -> attemptAddProduct());
            });
            dynamicContentContainer.addView(storeButton);
        }
    }

    private void displayNewProductInputFields() {
        clearProductInputFields();


        TextView promptName = new TextView(this);
        promptName.setText("Product Name:");
        promptName.setPadding(0, 16, 0, 4);
        promptName.setTag("prompt_name_tag");
        dynamicContentContainer.addView(promptName);
        productNameEditText = new EditText(this);
        productNameEditText.setHint("e.g., Spicy Chicken Wings");
        productNameEditText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        dynamicContentContainer.addView(productNameEditText);

        TextView promptType = new TextView(this);
        promptType.setText("Product Type:");
        promptType.setPadding(0, 16, 0, 4);
        promptType.setTag("prompt_type_tag");
        dynamicContentContainer.addView(promptType);
        productTypeEditText = new EditText(this);
        productTypeEditText.setHint("e.g., Appetizer");
        productTypeEditText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        dynamicContentContainer.addView(productTypeEditText);

        TextView promptAmount = new TextView(this);
        promptAmount.setText("Initial Available Amount:");
        promptAmount.setPadding(0, 16, 0, 4);
        promptAmount.setTag("prompt_amount_tag");
        dynamicContentContainer.addView(promptAmount);
        availableAmountEditText = new EditText(this);
        availableAmountEditText.setHint("e.g., 50");
        availableAmountEditText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        availableAmountEditText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        dynamicContentContainer.addView(availableAmountEditText);

        TextView promptPrice = new TextView(this);
        promptPrice.setText("Price ($):");
        promptPrice.setPadding(0, 16, 0, 4);
        promptPrice.setTag("prompt_price_tag");
        dynamicContentContainer.addView(promptPrice);
        priceEditText = new EditText(this);
        priceEditText.setHint("e.g., 9.99");
        priceEditText.setInputType(android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL | android.text.InputType.TYPE_CLASS_NUMBER); // Decimal numbers
        priceEditText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        dynamicContentContainer.addView(priceEditText);
    }

    private void clearProductInputFields() {
        if (productNameEditText != null) productNameEditText.setText("");
        if (productTypeEditText != null) productTypeEditText.setText("");
        if (availableAmountEditText != null) availableAmountEditText.setText("");
        if (priceEditText != null) priceEditText.setText("");

        List<View> viewsToRemove = new ArrayList<>();
        for (int i = 0; i < dynamicContentContainer.getChildCount(); i++) {
            View child = dynamicContentContainer.getChildAt(i);
            if (child == productNameEditText || child == productTypeEditText ||
                    child == availableAmountEditText || child == priceEditText ||
                    (child instanceof TextView && child.getTag() != null && child.getTag().toString().startsWith("prompt_"))) {
                viewsToRemove.add(child);
            }
        }
        for (View view : viewsToRemove) {
            dynamicContentContainer.removeView(view);
        }

        productNameEditText = null;
        productTypeEditText = null;
        availableAmountEditText = null;
        priceEditText = null;
    }

    private void attemptAddProduct() {
        if (selectedStore == null) {
            Toast.makeText(this, "Please select a restaurant first.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (productNameEditText == null || productTypeEditText == null ||
                availableAmountEditText == null || priceEditText == null) {
            Toast.makeText(this, "Product input fields are not initialized. Please re-select a restaurant.", Toast.LENGTH_SHORT).show();
            return;
        }

        String productName = productNameEditText.getText().toString().trim();
        String productType = productTypeEditText.getText().toString().trim();
        String availableAmountStr = availableAmountEditText.getText().toString().trim();
        String priceStr = priceEditText.getText().toString().trim();

        if (productName.isEmpty() || productType.isEmpty() || availableAmountStr.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all product details.", Toast.LENGTH_SHORT).show();
            return;
        }

        int availableAmount;
        float price;

        try {
            availableAmount = Integer.parseInt(availableAmountStr);
            if (availableAmount < 0) {
                Toast.makeText(this, "Available amount must be non-negative.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount. Please enter a valid whole number.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            price = Float.parseFloat(priceStr);
            if (price < 0) {
                Toast.makeText(this, "Price must be non-negative.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price. Please enter a valid number (e.g., 12.99).", Toast.LENGTH_SHORT).show();
            return;
        }

        addProductButton.setEnabled(false);
        loadingSpinner.setVisibility(View.VISIBLE);
        statusTextView.setText("Adding product to " + selectedStore.getStoreName() + "...");

        // Create a new Product object
        Product newProduct = new Product(productName, productType, availableAmount, price);
        sendAddProductRequest(selectedStore, newProduct);
    }

    private void sendAddProductRequest(Store store, Product newProduct) {
        executorService.execute(() -> {
            try (Socket socket = new Socket(MASTER_IP, MASTER_PORT);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                Log.d(TAG, "Connected to Master Server for adding product.");

                ManagerRequest managerRequest = new ManagerRequest(ManagerRequest.ActionType.ADD_PRODUCT, store, newProduct);

                out.reset();
                out.writeObject(managerRequest);
                out.flush();
                Log.d(TAG, "Sent ADD_PRODUCT request for " + newProduct.getProductName() + " to " + store.getStoreName());

                Object response = in.readObject();

                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    addProductButton.setEnabled(true);

                    if (response instanceof String && ((String) response).equals("Product added successfully")) {
                        Toast.makeText(activity_add_product.this, "Product added successfully!", Toast.LENGTH_LONG).show();
                        statusTextView.setText("Product '" + newProduct.getProductName() + "' added to " + store.getStoreName() + ". Select another restaurant or add another product.");
                        clearProductInputFields();
                        selectedStore = null;
                        fetchStoresAndDisplay();
                    } else if (response instanceof String) {
                        Toast.makeText(activity_add_product.this, "Add product failed: " + response, Toast.LENGTH_LONG).show();
                        statusTextView.setText("Add product failed. " + response);
                        Log.e(TAG, "Add product failed from server: " + response);
                    } else {
                        Toast.makeText(activity_add_product.this, "Add product failed: Unexpected response.", Toast.LENGTH_LONG).show();
                        statusTextView.setText("Add product failed. Unexpected response.");
                        Log.e(TAG, "Unexpected response type during add product: " + (response != null ? response.getClass().getName() : "null"));
                    }
                });

            } catch (IOException | ClassNotFoundException e) {
                Log.e(TAG, "NETWORK/DATA ERROR during add product: " + e.getMessage(), e);
                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    addProductButton.setEnabled(true);
                    Toast.makeText(activity_add_product.this, "Network error during product addition.", Toast.LENGTH_LONG).show();
                    statusTextView.setText("Network error during product addition. Check connection/server.");
                });
            } catch (Exception e) {
                Log.e(TAG, "UNHANDLED EXCEPTION during add product: " + e.getClass().getSimpleName(), e);
                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    addProductButton.setEnabled(true);
                    Toast.makeText(activity_add_product.this, "An unexpected error occurred during product addition.", Toast.LENGTH_LONG).show();
                    statusTextView.setText("An unexpected error occurred during product addition.");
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