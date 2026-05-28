package com.example.fooddeliveryapp.ui.register;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.ui.login.activity_user_login;

public class activity_register_user extends AppCompatActivity {

    private static final String PREFS_FILE_NAME = "app_login_prefs";
    private static final String USER_TYPE_CLIENT = "client";
    private static final String KEY_USER_PASSWORD_PREFIX = "user_password_";
    private static final String KEY_USER_TYPE_FOR_USERNAME_PREFIX = "user_type_for_";

    private SharedPreferences sharedPreferences;

    private EditText etRegisterName;
    private EditText etRegisterLastName;
    private EditText etRegisterUsername;
    private EditText etRegisterPassword;
    private Button btnRegisterClient;
    private ProgressBar pbRegisterLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_register);

        sharedPreferences = getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE);

        etRegisterName = findViewById(R.id.et_register_name);
        etRegisterLastName = findViewById(R.id.et_register_last_name);
        etRegisterUsername = findViewById(R.id.et_register_username);
        etRegisterPassword = findViewById(R.id.et_register_password);
        btnRegisterClient = findViewById(R.id.btn_register_client);
        pbRegisterLoading = findViewById(R.id.pb_register_loading);

        TextWatcher afterTextChangedListener = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                boolean isNameEntered = !etRegisterName.getText().toString().trim().isEmpty();
                boolean isLastNameEntered = !etRegisterLastName.getText().toString().trim().isEmpty();
                boolean isUsernameEntered = !etRegisterUsername.getText().toString().trim().isEmpty();
                boolean isPasswordEntered = !etRegisterPassword.getText().toString().trim().isEmpty();

                btnRegisterClient.setEnabled(isNameEntered && isLastNameEntered && isUsernameEntered && isPasswordEntered);
            }
        };

        etRegisterName.addTextChangedListener(afterTextChangedListener);
        etRegisterLastName.addTextChangedListener(afterTextChangedListener);
        etRegisterUsername.addTextChangedListener(afterTextChangedListener);
        etRegisterPassword.addTextChangedListener(afterTextChangedListener);

        btnRegisterClient.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pbRegisterLoading.setVisibility(View.VISIBLE);

                final String name = etRegisterName.getText().toString().trim();
                final String lastName = etRegisterLastName.getText().toString().trim();
                final String username = etRegisterUsername.getText().toString().trim();
                final String password = etRegisterPassword.getText().toString().trim();

                new Handler().postDelayed(() -> {
                    pbRegisterLoading.setVisibility(View.GONE);

                    if (sharedPreferences.contains(KEY_USER_PASSWORD_PREFIX + username)) {
                        Toast.makeText(activity_register_user.this, "Registration Failed: Username already taken.", Toast.LENGTH_LONG).show();
                    } else {
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString(KEY_USER_PASSWORD_PREFIX + username, password);
                        editor.putString(KEY_USER_TYPE_FOR_USERNAME_PREFIX + username, USER_TYPE_CLIENT);
                        editor.apply();

                        Toast.makeText(activity_register_user.this, "Client " + name + " " + lastName + " Registered Successfully!", Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(activity_register_user.this, activity_user_login.class);
                        startActivity(intent);
                        finish();
                    }
                }, 2000);
            }
        });
    }

}