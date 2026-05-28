package com.example.fooddeliveryapp.ui.ManagerMainActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.fooddeliveryapp.Model.Product;
import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.Requests.ManagerRequest;
import com.example.fooddeliveryapp.R;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class activity_add_store extends AppCompatActivity {

    private static final String TAG = "AddStoreActivity";
    private static final String MASTER_IP = "10.0.2.2";
    private static final int MASTER_PORT = 9090;

    // UI Elements
    private TextView titleTextView;
    private TextView statusTextView;
    private ProgressBar loadingSpinner;
    private EditText storeNameEditText;
    private EditText foodCategoryEditText;
    private EditText latitudeEditText;
    private EditText longitudeEditText;
    private Button addStoreButton;
    private ImageButton backbtn;
    private TextView helperTextView;//after successfull registration of the new store, guide the manager to add_product activity to add the restaurants products

    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_store);

        titleTextView = findViewById(R.id.title_text_view_add_store);
        statusTextView = findViewById(R.id.status_text_view_add_store);
        loadingSpinner = findViewById(R.id.loading_spinner_add_store);
        storeNameEditText = findViewById(R.id.edit_text_store_name);
        foodCategoryEditText = findViewById(R.id.edit_text_food_category);
        latitudeEditText = findViewById(R.id.edit_text_latitude);
        longitudeEditText = findViewById(R.id.edit_text_longitude);
        addStoreButton = findViewById(R.id.add_store_button);

        backbtn = findViewById(R.id.back_button_custom);
        backbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_add_store.this, activity_manager_ui.class);
                startActivity(intent);
            }
        });

        helperTextView = findViewById(R.id.helper_text_add_store);

        titleTextView.setText("Add New Restaurant");
        statusTextView.setText("Enter details for the new restaurant.");
        helperTextView.setVisibility(View.GONE);

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        addStoreButton.setOnClickListener(v -> attemptAddStore());
    }

    private void attemptAddStore() {
        String storeName = storeNameEditText.getText().toString().trim();
        String foodCategory = foodCategoryEditText.getText().toString().trim();
        String latitudeStr = latitudeEditText.getText().toString().trim();
        String longitudeStr = longitudeEditText.getText().toString().trim();

        if (storeName.isEmpty() || foodCategory.isEmpty() || latitudeStr.isEmpty() || longitudeStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        double latitude;
        double longitude;

        try {
            latitude = Double.parseDouble(latitudeStr);
            if (latitude < -90 || latitude > 90) {
                Toast.makeText(this, "Latitude must be between -90 and 90.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid latitude. Please enter a valid number.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            longitude = Double.parseDouble(longitudeStr);
            if (longitude < -180 || longitude > 180) {
                Toast.makeText(this, "Longitude must be between -180 and 180.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid longitude. Please enter a valid number.", Toast.LENGTH_SHORT).show();
            return;
        }

        addStoreButton.setEnabled(false);
        loadingSpinner.setVisibility(View.VISIBLE);
        statusTextView.setText("Adding restaurant...");
        helperTextView.setVisibility(View.GONE);

        Store newStore = new Store(storeName, latitude, longitude, foodCategory, 0.0f, 0, "", new ArrayList<>()
        );

        sendAddStoreRequest(newStore);
    }

    private void sendAddStoreRequest(Store newStore) {
        executorService.execute(() -> {
            try (Socket socket = new Socket(MASTER_IP, MASTER_PORT);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                Log.d(TAG, "Connected to Master Server for adding store.");

                ManagerRequest managerRequest = new ManagerRequest(ManagerRequest.ActionType.ADD_STORE, newStore);

                out.reset();
                out.writeObject(managerRequest);
                out.flush();
                Log.d(TAG, "Sent ADD_STORE request for " + newStore.getStoreName());

                Object response = in.readObject();

                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    addStoreButton.setEnabled(true);

                    if (response instanceof String && ((String) response).equals("Store added successfully")) {
                        Toast.makeText(activity_add_store.this, "Restaurant added successfully!", Toast.LENGTH_LONG).show();
                        statusTextView.setText("Restaurant '" + newStore.getStoreName() + "' added. Add another one!");
                        clearInputFields(); // Clear inputs
                        helperTextView.setVisibility(View.VISIBLE);
                    } else if (response instanceof String) {
                        Toast.makeText(activity_add_store.this, "Add restaurant failed: " + response, Toast.LENGTH_LONG).show();
                        statusTextView.setText("Add restaurant failed. " + response);
                        Log.e(TAG, "Add store failed from server: " + response);
                        helperTextView.setVisibility(View.GONE);
                    } else {
                        Toast.makeText(activity_add_store.this, "Add restaurant failed: Unexpected response.", Toast.LENGTH_LONG).show();
                        statusTextView.setText("Add restaurant failed. Unexpected response.");
                        Log.e(TAG, "Unexpected response type during add store: " + (response != null ? response.getClass().getName() : "null"));
                        helperTextView.setVisibility(View.GONE);
                    }
                });

            } catch (IOException | ClassNotFoundException e) {
                Log.e(TAG, "NETWORK/DATA ERROR during add store: " + e.getMessage(), e);
                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    addStoreButton.setEnabled(true);
                    Toast.makeText(activity_add_store.this, "Network error during restaurant addition.", Toast.LENGTH_LONG).show();
                    statusTextView.setText("Network error during restaurant addition. Check connection/server.");
                    helperTextView.setVisibility(View.GONE);
                });
            } catch (Exception e) {
                Log.e(TAG, "UNHANDLED EXCEPTION during add store: " + e.getClass().getSimpleName(), e);
                mainHandler.post(() -> {
                    loadingSpinner.setVisibility(View.GONE);
                    addStoreButton.setEnabled(true);
                    Toast.makeText(activity_add_store.this, "An unexpected error occurred during restaurant addition.", Toast.LENGTH_LONG).show();
                    statusTextView.setText("An unexpected error occurred during restaurant addition.");
                    helperTextView.setVisibility(View.GONE);
                });
            }
        });
    }

    private void clearInputFields() {
        if (storeNameEditText != null) storeNameEditText.setText("");
        if (foodCategoryEditText != null) foodCategoryEditText.setText("");
        if (latitudeEditText != null) latitudeEditText.setText("");
        if (longitudeEditText != null) longitudeEditText.setText("");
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