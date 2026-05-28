package com.example.fooddeliveryapp.ui.UserMainScreen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.Requests.FilterSearch;

public class FilteringActivity extends AppCompatActivity {

    private String selectedFoodCategory = "All";
    private int selectedPriceRange = 0;
    private float selectedMinRating = 0;

    public static final int FILTER_REQUEST_CODE = 1;
    public static final String EXTRA_FILTER_SEARCH = "extra_filter_search";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_window);

        ImageButton goBackButton = findViewById(R.id.exit_button);
        Button applyFiltersButton = findViewById(R.id.applyFiltersButton);
        ImageButton clearFiltersButton = findViewById(R.id.clearFiltersButton);

        setupCategoryButton(R.id.buttonPizzeria, "Pizzeria");
        setupCategoryButton(R.id.buttonJapanese, "Japanese");
        setupCategoryButton(R.id.buttonMexican, "Mexican");
        setupCategoryButton(R.id.buttonBurger, "Burger");
        setupCategoryButton(R.id.buttonItalian, "Italian");
        setupCategoryButton(R.id.buttonAll, "All");

        setupPriceButton(R.id.buttonPrice1, 1); // $
        setupPriceButton(R.id.buttonPrice2, 2); // $$
        setupPriceButton(R.id.buttonPrice3, 3); // $$$

        setupRatingButton(R.id.buttonRating1, 1.0f);
        setupRatingButton(R.id.buttonRating2, 2.0f);

        goBackButton.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        applyFiltersButton.setOnClickListener(v -> {
            FilterSearch filter = new FilterSearch(selectedFoodCategory, selectedMinRating, selectedPriceRange);

            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_FILTER_SEARCH, filter);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        clearFiltersButton.setOnClickListener(v -> {
            selectedFoodCategory = "All";
            selectedPriceRange = 0;
            selectedMinRating = 0;
            Toast.makeText(this, "Filters cleared!", Toast.LENGTH_SHORT).show();
            FilterSearch emptyFilter = new FilterSearch("All", 0.0f, 0);
            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_FILTER_SEARCH, emptyFilter);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
    private void setupCategoryButton(int buttonId, String category) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(v -> {
            selectedFoodCategory = category;
            Toast.makeText(this, "Category selected: " + category, Toast.LENGTH_SHORT).show();
        });
    }

    private void setupPriceButton(int buttonId, int priceRange) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(v -> {
            selectedPriceRange = priceRange;
            String priceText = "";
            for (int i = 0; i < priceRange; i++) priceText += "$";
            Toast.makeText(this, "Price selected: " + priceText, Toast.LENGTH_SHORT).show();
        });
    }

    private void setupRatingButton(int buttonId, float minRating) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(v -> {
            selectedMinRating = minRating;
            Toast.makeText(this, "Min Rating selected: " + minRating + " stars", Toast.LENGTH_SHORT).show();
        });
    }
}