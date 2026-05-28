
package com.example.fooddeliveryapp.ui.UserMainScreen;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.Requests.Review;
import com.example.fooddeliveryapp.ui.SocketManager;

import java.io.IOException;
import java.util.concurrent.Executors;

public class PurchasePopup extends AppCompatActivity {
    private ImageButton[] stars = new ImageButton[5];
    private int currentRating = 0;
    private Store selectedStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.purchase_popup);

        // Retrieve the Store object from the Intent:
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("selected_store")) {
            Object obj = intent.getSerializableExtra("selected_store");
            if (obj instanceof Store) {
                selectedStore = (Store) obj;
            }
        }
        if (selectedStore == null) {
            Toast.makeText(this, "Error: Store not provided for rating", Toast.LENGTH_LONG).show();
        }

        // Find each star ImageButton by ID
        stars[0] = findViewById(R.id.star1);
        stars[1] = findViewById(R.id.star2);
        stars[2] = findViewById(R.id.star3);
        stars[3] = findViewById(R.id.star4);
        stars[4] = findViewById(R.id.star5);

        for (int i = 0; i < stars.length; i++) {
            final int starIndex = i + 1;
            stars[i].setOnClickListener(v ->{
                currentRating = starIndex;
                updateStarIcons();
            });
        }

        Button goBackButton = findViewById(R.id.goBackButton);
        goBackButton.setOnClickListener(v -> {

            if (currentRating > 0 && selectedStore != null) {
                sendReview(selectedStore, currentRating);
            }
            Intent nav = new Intent(PurchasePopup.this, UserMainActivity.class);
            nav.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(nav);
            finish();
        });
    }

    private void updateStarIcons() {
        for (int i = 0; i < stars.length; i++) {
            if (i < currentRating) {
                stars[i].setImageResource(android.R.drawable.btn_star_big_on);
            } else {
                stars[i].setImageResource(android.R.drawable.btn_star_big_off);
            }
        }
    }
    private void sendReview(Store store, int starsCount) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                SocketManager sm = SocketManager.getInstance();
                if (!sm.isConnected()) {
                    sm.connect();
                }
                Review r = new Review(store, starsCount);
                String response = sm.submitReview(r);
                Log.d("PurchasePopup", "Review sent, server said: " + response);
            } catch (IOException | ClassNotFoundException | IllegalStateException e) {
                Log.e("PurchasePopup", "Failed to send review", e);
            }
        });
    }
}
