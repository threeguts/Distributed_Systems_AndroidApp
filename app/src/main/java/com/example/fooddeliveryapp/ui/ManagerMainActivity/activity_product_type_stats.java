package com.example.fooddeliveryapp.ui.ManagerMainActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fooddeliveryapp.AppConstants;
import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.Requests.*;
import com.example.fooddeliveryapp.Model.Product;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class activity_product_type_stats extends AppCompatActivity {

    private static final String TAG = "ProdTypeStatsActivity";
    private LinearLayout prodTypeContainer;
    private TextView statisticsDisplay;
    private ProgressBar loadingSpinner;

    private ImageButton backbtn;

    private ExecutorService executorService;
    private Handler mainHandler;

    private ArrayList<Store> fetchedStores;
    private Set<String> product_types = new HashSet<String>();

    private static final String SERVER_RESPONSE_NO_SALES_SUFFIX = ", totalSales: 0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_type_stats);

        prodTypeContainer = findViewById(R.id.prodtype_container);
        statisticsDisplay = findViewById(R.id.statistics_display);
        loadingSpinner = findViewById(R.id.loading_spinner);

        backbtn = findViewById(R.id.back_button_custom);
        backbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_product_type_stats.this,activity_view_statistics.class);
                startActivity(intent);
            }
        });

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        fetchProdTypesFromServer();
    }


    private void fetchProdTypesFromServer() {

        executorService.execute(() -> {
            Object masterResponse = null; // Stays null or becomes ArrayList<Store> or String error
            String errorMessage = null;   // Only set if an error occurs

            try (Socket socket = new Socket(AppConstants.MASTER_IP, AppConstants.MASTER_PORT);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                Log.d(TAG, "Successfully connected to Master Server: " + AppConstants.MASTER_IP + ":" + AppConstants.MASTER_PORT);

                FilterSearch Store_request = new FilterSearch(null, 0.0f, 0);

                out.reset();
                out.writeObject(Store_request);
                out.flush();
                Log.d(TAG, "Sent FilterSearch request for all stores.");

                masterResponse = in.readObject();

                if (masterResponse instanceof ArrayList) {
                    fetchedStores = (ArrayList<Store>) masterResponse;
                    Log.d(TAG, "Successfully received " + fetchedStores.size() + " stores from server.");


                    product_types.clear();
                    for (Store store : fetchedStores) {
                        Log.d(TAG, "  Processing store: " + store.getStoreName());
                        if (store.getProducts() != null && !store.getProducts().isEmpty()) {
                            for (Product product : store.getProducts()) {
                                String productType = product.getProductType();
                                if (productType != null && !productType.isEmpty()) {
                                    product_types.add(productType); // HashSet handles uniqueness
                                    Log.d(TAG, "    Added unique product type: " + productType);
                                }
                            }
                        } else {
                            Log.d(TAG, "    No products found for store: " + store.getStoreName());
                        }
                    }

                    Log.d(TAG, "All unique product types collected: " + product_types);

                    mainHandler.post(() -> {
                        addProdTypeBtn(product_types);
                    });

                } else if (masterResponse instanceof String) {
                    errorMessage = (String) masterResponse;
                    Log.e(TAG, "Server returned an error message: " + errorMessage);
                } else {
                    errorMessage = "Received unexpected response type: " + (masterResponse != null ? masterResponse.getClass().getName() : "null");
                    Log.e(TAG, errorMessage);
                }

            } catch (Exception e) {
                errorMessage = "Network communication error: " + e.getMessage();
                Log.e(TAG, errorMessage, e);
            }

        });

    }



    private void addProdTypeBtn(Set<String> prodtypes) {
        prodTypeContainer.removeAllViews();
        Log.d(TAG, "addProdTypeBtn called. Number of product types to add: " + prodtypes.size());

        if (prodtypes.isEmpty()) {
            TextView noProdTypeText = new TextView(this);
            noProdTypeText.setText("No product types found.");
            noProdTypeText.setGravity(Gravity.CENTER);
            noProdTypeText.setPadding(0, 32, 0, 0);
            prodTypeContainer.addView(noProdTypeText);
            Log.d(TAG, "Displayed 'No product types found.' message.");
            return;
        }

        for (final String prodtype : prodtypes) {
            Button button = new Button(this);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            layoutParams.setMargins(0, 8, 0, 8);
            button.setLayoutParams(layoutParams);
            button.setText(prodtype);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Product productForStats = new Product(null, prodtype, 0, 0f);
                    Statistics statsRequest = new Statistics(productForStats);
                    Log.d(TAG, "Button clicked for product type: " + prodtype + ". Sending request with ProductType: " + statsRequest.getProductCategory().getProductType());
                    Log.d(TAG, "Stats request to be sent: " + statsRequest);
                    fetchProdTypeStatistics(statsRequest);
                }
            });
            prodTypeContainer.addView(button);
        }
        Log.d(TAG, "Successfully added product type buttons.");
    }

    @SuppressLint("SetTextI18n")
    private void fetchProdTypeStatistics(Statistics statsRequest) {
        statisticsDisplay.setText("");
        loadingSpinner.setVisibility(View.VISIBLE);
        Log.d(TAG, "Fetching statistics for ProductType: " + statsRequest.getProductCategory().getProductType());

        executorService.execute(() -> {
            String responseText = null;
            String toastMessage = null;
            String displayedResultText = null;
            Object masterResponse = null;

            try (Socket socket = new Socket(AppConstants.MASTER_IP, AppConstants.MASTER_PORT);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                Log.d(TAG, "Attempting to connect to Master at " + AppConstants.MASTER_IP + ":" + AppConstants.MASTER_PORT);
                out.writeObject(statsRequest);
                out.flush();
                Log.d(TAG, "Request object sent to Master.");

                masterResponse = in.readObject();
                Log.d(TAG, "Response received from Master. Type: " + (masterResponse != null ? masterResponse.getClass().getSimpleName() : "null"));

            } catch (Exception e) {
                Log.e(TAG, "Error fetching product type statistics from Master: " + e.getMessage(), e);
                responseText = "Network/Data error: " + e.getMessage();
            }

            // Now determine how to handle the response
            if (responseText != null) {
                // Response was already set from an exception
                displayedResultText = responseText;
                toastMessage = "Error fetching statistics!";
            } else if (masterResponse instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Integer> statsMap = (Map<String, Integer>) masterResponse;

                StringBuilder sb = new StringBuilder();
                boolean allZeroSales = true;

                for (Map.Entry<String, Integer> entry : statsMap.entrySet()) {
                    int sales = entry.getValue();
                    sb.append(entry.getKey()).append(", totalSales: ").append(sales).append("\n");
                    if (sales > 0) allZeroSales = false;
                }

                responseText = sb.toString().trim();
                if (statsMap.isEmpty() || allZeroSales) {
                    displayedResultText = "Product Type '" + statsRequest.getProductCategory().getProductType() +
                            "' found, but has no sales recorded for any restaurant.";
                    toastMessage = "No sales found!";
                } else {
                    displayedResultText = responseText;
                    toastMessage = "Statistics loaded!";
                }


            } else if (masterResponse instanceof String) {
                responseText = (String) masterResponse;
                displayedResultText = responseText;
                toastMessage = "Statistics loaded!";
            } else {
                responseText = "Master returned unexpected response type: " +
                        (masterResponse != null ? masterResponse.getClass().getSimpleName() : "null");
                displayedResultText = responseText;
                toastMessage = "Error fetching statistics!";
            }

            Log.d(TAG, "Final displayed text: " + displayedResultText);
            Log.d(TAG, "Final toast message: " + toastMessage);

            final String finalToastMessage = toastMessage;
            final String finalDisplayedResultText = displayedResultText;

            mainHandler.post(() -> {
                loadingSpinner.setVisibility(View.GONE);
                statisticsDisplay.setText(finalDisplayedResultText);
                Toast.makeText(activity_product_type_stats.this, finalToastMessage, Toast.LENGTH_SHORT).show();
            });
        });
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdownNow();
        }
    }
}