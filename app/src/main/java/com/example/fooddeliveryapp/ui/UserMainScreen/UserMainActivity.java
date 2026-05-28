package com.example.fooddeliveryapp.ui.UserMainScreen;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.example.fooddeliveryapp.AppUser.AppUser;
import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.Requests.FilterSearch;
import com.example.fooddeliveryapp.ui.SocketManager;
import com.example.fooddeliveryapp.ui.login.activity_user_login;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class UserMainActivity extends AppCompatActivity {
    ArrayList<Store> allStores = new ArrayList<>();
    ArrayList<Store> displayedStores = new ArrayList<>();//after filtering
    StoreAdapter adapter;
    RecyclerView recyclerView;
    private SocketManager socketManager;
    AppUser user;
    private static final String PREFS_FILE_NAME = "app_login_prefs";
    private static final String KEY_LOGGED_IN_USERNAME = "logged_in_username";
    private static final String KEY_USER_PASSWORD_PREFIX = "user_password_";
    private static final String KEY_USER_TYPE_FOR_USERNAME_PREFIX = "user_type_for_";
    private static final String KEY_USER_LAT_PREFIX = "user_lat_";
    private static final String KEY_USER_LON_PREFIX = "user_lon_";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_main);

        user = (AppUser) getIntent().getSerializableExtra("user");

        if (user == null) {
            Log.w("UserMainActivity", "User not passed via Intent. Attempting to load from SharedPreferences.");
            SharedPreferences sharedPreferences = getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE);
            String loggedInUsername = sharedPreferences.getString(KEY_LOGGED_IN_USERNAME, null);

            if (loggedInUsername!=null) {
                String password = sharedPreferences.getString(KEY_USER_PASSWORD_PREFIX + loggedInUsername, "");
                String userType = sharedPreferences.getString(KEY_USER_TYPE_FOR_USERNAME_PREFIX + loggedInUsername, "client");
                float lat = Float.parseFloat(sharedPreferences.getString(KEY_USER_LAT_PREFIX + loggedInUsername, "0.0"));
                float lon = Float.parseFloat(sharedPreferences.getString(KEY_USER_LON_PREFIX + loggedInUsername, "0.0"));

                boolean isManager = userType.equals("manager");
                user = new AppUser(loggedInUsername, password, isManager, lat, lon);
                Log.d("UserMainActivity", "User loaded from SharedPreferences: " + user.getUsername());
            } else {
                Toast.makeText(this, "Error: User not found. Please log in again.", Toast.LENGTH_LONG).show();
                Log.e("UserMainActivity", "No user found in Intent or SharedPreferences. Redirecting to login.");
                Intent loginIntent = new Intent(UserMainActivity.this, activity_user_login.class);
                loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(loginIntent);
                finish();
                return;
            }
        }
        socketManager = SocketManager.getInstance();

        recyclerView = findViewById(R.id.recyclerView);
        adapter = new StoreAdapter(this, displayedStores);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        SetUpStores();//setup our stores

        Button filterButton = findViewById(R.id.search_bar);
        filterButton.setOnClickListener(v -> {
            Intent intent = new Intent(UserMainActivity.this, FilteringActivity.class);
            startActivityForResult(intent, FilteringActivity.FILTER_REQUEST_CODE);
        });

        ImageButton profileButton = findViewById(R.id.profile_button);
        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(UserMainActivity.this, UserProfile.class);
            intent.putExtra("currentUser", user);
            startActivity(intent);
        });

        ImageButton exitButton = findViewById(R.id.exit_button);
        exitButton.setOnClickListener(v -> logoutPopup());
    }

    private void SetUpStores() {
        if (socketManager == null) {
            Log.e("UserMainActivity", "SocketManager is null in SetUpStores - cannot proceed.");
            Toast.makeText(this, "Application error: Socket not initialized.", Toast.LENGTH_LONG).show();
            return;
        }

        socketManager.connect();

        Future<ArrayList<Store>> storesFuture = socketManager.networkExecutor.submit(() -> {
            try {
                if (socketManager.isConnected()) {
                    Log.d("UserMainActivity", "Fetching all stores from server with user location: " + user.getLatitude() + ", " + user.getLongitude());
                    return socketManager.getFilteredStores(user.getLatitude(),user.getLongitude());
                } else {
                    Log.e("UserMainActivity", "Not connected -> cannot fetch stores.");
                    throw new IOException("Not connected to server.");
                }
            } catch (IOException | ClassNotFoundException | IllegalStateException e) {
                Log.e("UserMainActivity", "Error fetching stores: " + e.getMessage(), e);
                throw e;
            }
        });

        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                ArrayList<Store> fetchedStores = storesFuture.get();
                if (fetchedStores != null && !fetchedStores.isEmpty()) {
                    Log.d("UserMainActivity", "Fetched " + fetchedStores.size() + " stores.");

                    allStores.clear();
                    allStores.addAll(fetchedStores);

                    displayedStores.clear();
                    displayedStores.addAll(allStores);
                    adapter.notifyDataSetChanged();
                } else {
                    Log.d("UserMainActivity", "No stores received (empty).");
                    allStores.clear();
                    displayedStores.clear();
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "No stores available.", Toast.LENGTH_LONG).show();
                }
            }catch(ExecutionException e){
                Throwable cause = e.getCause();
                String msg = "Failed to load stores: " + (cause != null ? cause.getMessage() : "Unknown");
                Log.e("UserMainActivity", msg, cause);
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
                Log.e("UserMainActivity", "Store loading interrupted: " + e.getMessage());
                Toast.makeText(this, "Loading interrupted.", Toast.LENGTH_LONG).show();
            }catch(Exception e){
                Log.e("UserMainActivity", "Unexpected error: " + e.getMessage(), e);
                Toast.makeText(this, "Unexpected error.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void logoutPopup() {
        View popup = getLayoutInflater().inflate(R.layout.exit_popup, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(UserMainActivity.this);
        builder.setView(popup);
        AlertDialog dialog = builder.create();
        dialog.show();

        Button yesButton = popup.findViewById(R.id.button_yes);
        Button cancelButton = popup.findViewById(R.id.button_cancel);

        yesButton.setOnClickListener(v -> {
            if (socketManager != null) {
                socketManager.disconnect();
            }
            SharedPreferences sharedPreferences = getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE);
            sharedPreferences.edit().remove(KEY_LOGGED_IN_USERNAME).apply();

            Intent intent = new Intent(UserMainActivity.this, activity_user_login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            dialog.dismiss();
        });
        cancelButton.setOnClickListener(v -> dialog.dismiss());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FilteringActivity.FILTER_REQUEST_CODE){
            if(resultCode == RESULT_OK && data != null){
                FilterSearch filter = (FilterSearch) data.getSerializableExtra(FilteringActivity.EXTRA_FILTER_SEARCH);
                if(filter != null){
                    applyLocalFilters(filter);
                }else{
                    displayedStores.clear();
                    displayedStores.addAll(allStores);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "No filter data received. Displaying all nearby stores.", Toast.LENGTH_SHORT).show();
                }
            }else if(resultCode == RESULT_CANCELED){
                displayedStores.clear();
                displayedStores.addAll(allStores); //location filtered list
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Filtering cancelled. Displaying all nearby stores.", Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void applyLocalFilters(FilterSearch filter){
        ArrayList<Store> tempFilteredList = new ArrayList<>(allStores);

        String foodCategory = filter.getFoodCategory();
        float stars = filter.getStars();
        int priceRange = filter.getPriceRange();

        Log.d("UserMainActivity", "Applying local filters: Category=" + foodCategory + ", Stars=" + stars + ", Price=" + priceRange);

        if (foodCategory != null && !foodCategory.equalsIgnoreCase("All")) {
            tempFilteredList = (ArrayList<Store>) tempFilteredList.stream()
                    .filter(store -> store.getFoodCategory() != null && store.getFoodCategory().equalsIgnoreCase(foodCategory))
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        if (stars > 0) {
            tempFilteredList = (ArrayList<Store>) tempFilteredList.stream()
                    .filter(store -> {
                        if (stars == 1.0f) {
                            return store.getStars() < 3.0f;
                        } else if (stars == 2.0f) {
                            return store.getStars() >= 3.0f;
                        }
                        return true;
                    })
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        if (priceRange > 0) {
            tempFilteredList = (ArrayList<Store>) tempFilteredList.stream()
                    .filter(store -> store.getPriceRange() == priceRange)
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        ArrayList<Store> finalTempFilteredList = tempFilteredList;
        new Handler(Looper.getMainLooper()).post(() -> {
            displayedStores.clear();
            if (finalTempFilteredList != null && !finalTempFilteredList.isEmpty()) {
                displayedStores.addAll(finalTempFilteredList);
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Found " + displayedStores.size() + " store(s) matching filters.", Toast.LENGTH_SHORT).show();
            } else {
                displayedStores.clear();
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "No stores match your filters in this area.", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (socketManager != null) {
            socketManager.disconnect();
        }
    }
}