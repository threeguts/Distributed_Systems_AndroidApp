package com.example.fooddeliveryapp.ui.login;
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

import com.example.fooddeliveryapp.AppUser.AppUser;
import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.ui.ManagerMainActivity.activity_manager_ui;
import com.example.fooddeliveryapp.ui.UserMainScreen.UserMainActivity;

public class activity_user_login extends AppCompatActivity {

    private static final String PREFS_FILE_NAME = "app_login_prefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_TYPE = "user_type";
    private static final String USER_TYPE_CLIENT = "client";

    private SharedPreferences sharedPreferences;
    private EditText usernameEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button registerButton;
    private ProgressBar loadingProgressBar;

    private static final String KEY_USER_PASSWORD_PREFIX = "user_password_";
    private static final String KEY_USER_TYPE_FOR_USERNAME_PREFIX = "user_type_for_";

    @Override
    public void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sharedPreferences = getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE);
        defaultUsers(); //initializes the default users

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.login);
        registerButton = findViewById(R.id.Register);
        loadingProgressBar = findViewById(R.id.loading);

        TextWatcher afterTextChangedListener = new TextWatcher(){
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s){
                boolean isUsernameEntered = !usernameEditText.getText().toString().trim().isEmpty();
                boolean isPasswordEntered = !passwordEditText.getText().toString().trim().isEmpty();
                loginButton.setEnabled(isUsernameEntered && isPasswordEntered);
                registerButton.setEnabled(isUsernameEntered && isPasswordEntered);
            }
        };
        usernameEditText.addTextChangedListener(afterTextChangedListener);
        passwordEditText.addTextChangedListener(afterTextChangedListener);

        loginButton.setOnClickListener(v->{
            loadingProgressBar.setVisibility(View.VISIBLE);
            final String username = usernameEditText.getText().toString().trim();
            final String password = passwordEditText.getText().toString().trim();

            new Handler().postDelayed(()->{
                loadingProgressBar.setVisibility(View.GONE);

                String storedPassword = sharedPreferences.getString(KEY_USER_PASSWORD_PREFIX + username, null);
                String storedUserType = sharedPreferences.getString(KEY_USER_TYPE_FOR_USERNAME_PREFIX + username, null);

                if(storedPassword!=null && storedUserType!=null) {
                    if(storedPassword.equals(password)){
                        saveLoginState(true, storedUserType, username);
                        Toast.makeText(activity_user_login.this, storedUserType + " Login Successful!", Toast.LENGTH_SHORT).show();

                        Intent intent;
                        if(storedUserType.equals("manager")){
                            intent = new Intent(activity_user_login.this, activity_manager_ui.class);
                        }else{
                            float lat = Float.parseFloat(sharedPreferences.getString("user_lat_" + username, "0"));
                            float lon = Float.parseFloat(sharedPreferences.getString("user_lon_" + username, "0"));
                            AppUser loggedInUser = new AppUser(username, password, false, lat, lon);
                            intent = new Intent(activity_user_login.this, UserMainActivity.class);
                            intent.putExtra("user", loggedInUser);
                        }
                        startActivity(intent);
                        finish();
                    }else{
                        Toast.makeText(activity_user_login.this, "Login Failed: Invalid password.", Toast.LENGTH_LONG).show();
                    }
                }else{
                    Toast.makeText(activity_user_login.this, "Login Failed: User not found or incorrect type.", Toast.LENGTH_LONG).show();
                }
            }, 2000);
        });

        registerButton.setOnClickListener(view ->{
            Intent registerIntent = new Intent(activity_user_login.this, activity_register_user.class);
            startActivity(registerIntent);
        });
    }

    private void saveLoginState(boolean isLoggedIn, String userType, String username) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.putString(KEY_USER_TYPE, userType);
        editor.putString("logged_in_username", username);
        editor.apply();
    }

    private void defaultUsers(){
        boolean usersInitialized = sharedPreferences.getBoolean("users_initialized", false);
        if (usersInitialized) return;
        SharedPreferences.Editor editor = sharedPreferences.edit();

        AppUser baseClient_1 = new AppUser("Alex", "12345", false, 37.9932963f, 23.733413f);
        AppUser baseClient_2 = new AppUser("Pandelis", "abcde", false, 34.048000f, -118.250000f);
        AppUser baseClient_3 = new AppUser("Anais", "abc123", false, 17.990f, 43.730f);

        editor.putString("user_password_" + baseClient_1.getUsername(), baseClient_1.getPassword());
        editor.putString("user_type_for_" + baseClient_1.getUsername(), "client");
        editor.putString("user_lat_" + baseClient_1.getUsername(), String.valueOf(baseClient_1.getLatitude()));
        editor.putString("user_lon_" + baseClient_1.getUsername(), String.valueOf(baseClient_1.getLongitude()));

        editor.putString("user_password_" + baseClient_2.getUsername(), baseClient_2.getPassword());
        editor.putString("user_type_for_" + baseClient_2.getUsername(), "client");
        editor.putString("user_lat_" + baseClient_2.getUsername(), String.valueOf(baseClient_2.getLatitude()));
        editor.putString("user_lon_" + baseClient_2.getUsername(), String.valueOf(baseClient_2.getLongitude()));

        editor.putString("user_password_" + baseClient_3.getUsername(), baseClient_3.getPassword());
        editor.putString("user_type_for_" + baseClient_3.getUsername(), "client");
        editor.putString("user_lat_" + baseClient_3.getUsername(), String.valueOf(baseClient_3.getLatitude()));
        editor.putString("user_lon_" + baseClient_3.getUsername(), String.valueOf(baseClient_3.getLongitude()));

        AppUser manager1 = new AppUser("admin", "skibidi", true);
        AppUser manager2 = new AppUser("manager", "toilet123", true);

        editor.putString("user_password_" + manager1.getUsername(), manager1.getPassword());
        editor.putString("user_type_for_" + manager1.getUsername(), "manager");

        editor.putString("user_password_" + manager2.getUsername(), manager2.getPassword());
        editor.putString("user_type_for_" + manager2.getUsername(), "manager");

        editor.putBoolean("users_initialized", true);
        editor.apply();
    }

}