package com.example.fooddeliveryapp.ui.UserMainScreen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fooddeliveryapp.R;

public class filter_window extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_window);
        EdgeToEdge.enable(this);

        ImageButton goBackButton = findViewById(R.id.exit_button);
        goBackButton.setOnClickListener(v -> {
            Intent intent = new Intent(filter_window.this, UserMainActivity.class);
            startActivity(intent);
        });

    }
}