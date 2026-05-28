//package com.example.fooddeliveryapp.ui.login;
//
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.os.Handler;
//import android.text.Editable;
//import android.text.TextWatcher;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ProgressBar;
//import android.widget.Toast;
//import androidx.appcompat.app.AppCompatActivity;
//import com.example.fooddeliveryapp.R;
//import com.example.fooddeliveryapp.ui.ManagerMainActivity.activity_manager_ui;
//import com.example.fooddeliveryapp.ui.register.*;
//
//public class activity_manager_login extends AppCompatActivity {
//
//    private static final String PREFS_FILE_NAME = "app_login_prefs";
//    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
//    private static final String KEY_USER_TYPE = "user_type";
//    private static final String USER_TYPE_MANAGER = "manager";
//    private SharedPreferences sharedPreferences;
//    private EditText usernameEditText;
//    private EditText passwordEditText;
//    private Button loginButton;
//    private Button registerButton;
//    private Button userLoginButton;
//    private ProgressBar loadingProgressBar;
//    private static final String KEY_USER_PASSWORD_PREFIX = "user_password_";
//    private static final String KEY_USER_TYPE_FOR_USERNAME_PREFIX = "user_type_for_";
//
//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_login);
//
//        sharedPreferences = getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE);
//
//        usernameEditText = findViewById(R.id.username);
//        passwordEditText = findViewById(R.id.password);
//        loginButton = findViewById(R.id.login);
//        registerButton = findViewById(R.id.Register);
//        loadingProgressBar = findViewById(R.id.loading);
//
//        TextWatcher afterTextChangedListener = new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//            }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//                boolean isUsernameEntered = !usernameEditText.getText().toString().trim().isEmpty();
//                boolean isPasswordEntered = !passwordEditText.getText().toString().trim().isEmpty();
//                loginButton.setEnabled(isUsernameEntered && isPasswordEntered);
//                registerButton.setEnabled(isUsernameEntered && isPasswordEntered);
//            }
//        };
//        usernameEditText.addTextChangedListener(afterTextChangedListener);
//        passwordEditText.addTextChangedListener(afterTextChangedListener);
//
//        loginButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                loadingProgressBar.setVisibility(View.VISIBLE);
//                final String username = usernameEditText.getText().toString().trim();
//                final String password = passwordEditText.getText().toString().trim();
//
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        loadingProgressBar.setVisibility(View.GONE);
//
//                        String storedPassword = sharedPreferences.getString(KEY_USER_PASSWORD_PREFIX + username, null);
//                        String storedUserType = sharedPreferences.getString(KEY_USER_TYPE_FOR_USERNAME_PREFIX + username, null);
//
//                        if (storedPassword != null && storedUserType != null && storedUserType.equals(USER_TYPE_MANAGER)) {
//                            if (storedPassword.equals(password)) {
//                                Toast.makeText(activity_manager_login.this, "Manager Login Successful!", Toast.LENGTH_SHORT).show();
//                                saveLoginState(true, USER_TYPE_MANAGER);
//                                Intent mainIntent = new Intent(activity_manager_login.this, activity_manager_ui.class);
//                                startActivity(mainIntent);
//                                finish();
//                            } else {
//                                Toast.makeText(activity_manager_login.this, "Manager Login Failed: Invalid password.", Toast.LENGTH_LONG).show();
//                            }
//                        } else {
//                            Toast.makeText(activity_manager_login.this, "Manager Login Failed: User not found or incorrect type.", Toast.LENGTH_LONG).show();
//                        }
//                    }
//                }, 2000);
//            }
//        });
//
//        registerButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(activity_manager_login.this, activity_register_manager.class);
//            }
//        });
//
//        userLoginButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent intent = new Intent(activity_manager_login.this,activity_user_login.class);
//            }
//        });
//    }
//
//    private void saveLoginState(boolean isLoggedIn, String userType) {
//        SharedPreferences.Editor editor = sharedPreferences.edit();
//        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
//        editor.putString(KEY_USER_TYPE, userType);
//        editor.apply();
//    }
//
//}