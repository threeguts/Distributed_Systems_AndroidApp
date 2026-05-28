package com.example.fooddeliveryapp.ui.login;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fooddeliveryapp.R;

public class activity_register_user extends AppCompatActivity {

    private static final String PREFS_FILE_NAME = "app_login_prefs";
    private static final String KEY_USER_PASSWORD_PREFIX = "user_password_";
    private static final String KEY_USER_TYPE_FOR_USERNAME_PREFIX = "user_type_for_";
    private static final String USER_TYPE_CLIENT = "client";

    private EditText name, lastName, userName, password, latitudeEditText, longitudeEditText;
    private Button btnRegister;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        name = findViewById(R.id.et_register_name);
        lastName = findViewById(R.id.et_register_last_name);
        userName = findViewById(R.id.et_register_username);
        password = findViewById(R.id.et_register_password);
        btnRegister = findViewById(R.id.btn_register);
        latitudeEditText = findViewById(R.id.latitude);
        longitudeEditText = findViewById(R.id.longitude);
        sharedPreferences = getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnRegister.setEnabled(allFieldsFilled());
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        name.addTextChangedListener(watcher);
        lastName.addTextChangedListener(watcher);
        userName.addTextChangedListener(watcher);
        password.addTextChangedListener(watcher);

        btnRegister.setOnClickListener(view -> registerUser());
    }

    private boolean allFieldsFilled(){
        return !name.getText().toString().trim().isEmpty() &&
                !lastName.getText().toString().trim().isEmpty() &&
                !userName.getText().toString().trim().isEmpty() &&
                !password.getText().toString().trim().isEmpty();
    }

    private void registerUser(){
        String username = userName.getText().toString().trim();
        String password = this.password.getText().toString().trim();
        String latitude = latitudeEditText.getText().toString().trim();
        String longitude = longitudeEditText.getText().toString().trim();

        if (latitude.isEmpty() || longitude.isEmpty()) {
            Toast.makeText(this, "Please enter both latitude and longitude.", Toast.LENGTH_SHORT).show();
            return;
        }

        double latitudeD = Double.parseDouble(latitude);
        double longitudeD = Double.parseDouble(longitude);

        if (sharedPreferences.contains(KEY_USER_PASSWORD_PREFIX + username)) {
            Toast.makeText(this, "Username already exists!", Toast.LENGTH_SHORT).show();
            return;
        }

        //Saving info
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_PASSWORD_PREFIX + username, password);
        editor.putString(KEY_USER_TYPE_FOR_USERNAME_PREFIX + username, USER_TYPE_CLIENT);
        editor.putString("user_lat_" + username, latitude);
        editor.putString("user_lon_" + username, longitude);
        editor.apply();

        Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show();

        //Back to login
        Intent intent = new Intent(activity_register_user.this, activity_user_login.class);
        startActivity(intent);
        finish();
    }
}
