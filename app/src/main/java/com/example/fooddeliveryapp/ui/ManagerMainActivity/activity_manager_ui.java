package com.example.fooddeliveryapp.ui.ManagerMainActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.ui.login.activity_user_login;

public class activity_manager_ui extends AppCompatActivity {

    Button stats_button,update_av,add_prod,remove_prod,add_store;
    ImageButton back_to_login;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manager_ui);

        stats_button = (Button)findViewById(R.id.view_statistics);
        update_av = (Button)findViewById(R.id.update_availability);
        add_prod = (Button)findViewById(R.id.add_product);
        remove_prod = (Button)findViewById(R.id.remove_product);
        add_store = (Button)findViewById(R.id.add_store);
        back_to_login = (ImageButton)findViewById(R.id.back_login);

        stats_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_manager_ui.this,activity_view_statistics.class);
                startActivity(intent);
            }
        });

        update_av.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_manager_ui.this, activity_update_stock.class);
                startActivity(intent);
            }
        });

        add_prod.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_manager_ui.this,activity_add_product.class);
                startActivity(intent);
            }
        });

        remove_prod.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_manager_ui.this,activity_remove_product.class);
                startActivity(intent);
            }
        });

        add_store.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_manager_ui.this,activity_add_store.class);
                startActivity(intent);
            }
        });

        back_to_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(activity_manager_ui.this, activity_user_login.class);
                startActivity(intent);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


    }
}