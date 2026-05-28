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
import androidx.appcompat.app.AppCompatActivity;
import com.example.fooddeliveryapp.AppConstants;
import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.Requests.FilterSearch;
import com.example.fooddeliveryapp.Requests.Statistics;
import com.example.fooddeliveryapp.Model.Store;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class activity_food_category_stats extends AppCompatActivity {

    private static final String TAG = "FoodCatStatsActivity";
    private LinearLayout categoriesContainer;
    private TextView statisticsDisplay;
    private ProgressBar loadingSpinner;

    private ArrayList<Store> fetchedStores;

    private Set<String> food_categories = new HashSet<>();

    private ExecutorService executorService;
    private Handler mainHandler;

    private ImageButton backbtn;
    private static final String SERVER_RESPONSE_NO_SALES_SUFFIX = ", totalSales: 0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_category_stats);

        categoriesContainer = findViewById(R.id.categories_container);
        statisticsDisplay = findViewById(R.id.statistics_display);
        loadingSpinner = findViewById(R.id.loading_spinner);

        backbtn = findViewById(R.id.back_button_custom);
        backbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_food_category_stats.this,activity_view_statistics.class);
                startActivity(intent);
            }
        });

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        loadCategoriesFromJson();
    }

    private void loadCategoriesFromJson() {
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


                    food_categories.clear();
                    for (Store store : fetchedStores) {
                        Log.d(TAG, "  Processing store: " + store.getStoreName());
                        if (store.getFoodCategory() != null) {
                            food_categories.add(store.getFoodCategory());
                            Log.e(TAG, "Food category added successfully: " + store.getFoodCategory());
                        } else {
                            Log.d(TAG, "No food category found for store: " + store.getStoreName());
                        }
                    }

                    Log.d(TAG, "All unique food categories collected: " + food_categories);

                    mainHandler.post(() -> {
                        addCategoryButtons(food_categories);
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

    private void addCategoryButtons(Set<String> categories) {
        categoriesContainer.removeAllViews();

        if (categories.isEmpty()) {
            TextView noCategoriesText = new TextView(this);
            noCategoriesText.setText("No categories found.");
            noCategoriesText.setGravity(Gravity.CENTER);
            noCategoriesText.setPadding(0, 32, 0, 0);
            categoriesContainer.addView(noCategoriesText);
            return;
        }

        for (final String category : categories) {
            Button button = new Button(this);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            layoutParams.setMargins(0, 8, 0, 8);
            button.setLayoutParams(layoutParams);
            button.setText(category);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Statistics statsRequest = new Statistics(category);
                    fetchCategoryStatistics(statsRequest);
                }
            });
            categoriesContainer.addView(button);
        }
    }

    private void fetchCategoryStatistics(Statistics statsRequest) {
        statisticsDisplay.setText("");
        loadingSpinner.setVisibility(View.VISIBLE);

        executorService.execute(() -> {
            String responseText = null;
            String toastMessage;
            String displayedResultText;
            Object masterResponse = null;

            try (Socket socket = new Socket(AppConstants.MASTER_IP, AppConstants.MASTER_PORT);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                Log.d(TAG, "Connecting to Master for Food Category Stats");
                out.writeObject(statsRequest);
                out.flush();
                Log.d(TAG, "Stats request sent for category: " + statsRequest.getFoodCategory());

                masterResponse = in.readObject();
                Log.d(TAG, "Response received from Master. Type: " + (masterResponse != null ? masterResponse.getClass().getSimpleName() : "null"));

                if (masterResponse instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Integer> statsMap = (Map<String, Integer>) masterResponse;

                    StringBuilder sb = new StringBuilder();
                    boolean allZeroSales = true;

                    for (Map.Entry<String, Integer> entry : statsMap.entrySet()) {
                        int sales = entry.getValue();
                        sb.append(entry.getKey())
                                .append(", totalSales: ")
                                .append(sales)
                                .append("\n");

                        if (sales > 0) {
                            allZeroSales = false;
                        }
                    }

                    responseText = sb.toString().trim();

                    if (statsMap.isEmpty() || allZeroSales) {
                        displayedResultText = "Food category '" + statsRequest.getFoodCategory() + "' found, but has no sales recorded for any restaurant.";
                        toastMessage = "No sales found!";
                    } else {
                        displayedResultText = responseText;
                        toastMessage = "Statistics loaded!";
                    }

                } else if (masterResponse instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<String> responses = (List<String>) masterResponse;
                    responseText = String.join("\n", responses);

                    boolean allZeroSales = responses.isEmpty();
                    for (String line : responses) {
                        if (!line.endsWith(SERVER_RESPONSE_NO_SALES_SUFFIX)) {
                            allZeroSales = false;
                            break;
                        }
                    }

                    if (allZeroSales) {
                        displayedResultText = "Food category '" + statsRequest.getFoodCategory() + "' found, but has no sales recorded for any restaurant.";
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
                    responseText = "Master returned unexpected response type: " + (masterResponse != null ? masterResponse.getClass().getSimpleName() : "null");
                    displayedResultText = responseText;
                    toastMessage = "Error fetching statistics!";
                }

            } catch (Exception e) {
                Log.e(TAG, "Error fetching food category statistics: " + e.getMessage(), e);
                responseText = "Network/Data error: " + e.getMessage();
                displayedResultText = responseText;
                toastMessage = "Error fetching statistics!";
            }

            // Fallback if responseText is null
            if (responseText == null) {
                displayedResultText = "An unknown error occurred.";
                toastMessage = "Operation failed!";
            }

            final String finalToastMessage = toastMessage;
            final String finalDisplayedResultText = displayedResultText;

            mainHandler.post(() -> {
                loadingSpinner.setVisibility(View.GONE);
                statisticsDisplay.setText(finalDisplayedResultText);
                Toast.makeText(activity_food_category_stats.this, finalToastMessage, Toast.LENGTH_SHORT).show();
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