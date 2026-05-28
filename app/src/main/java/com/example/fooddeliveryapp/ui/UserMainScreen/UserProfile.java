package com.example.fooddeliveryapp.ui.UserMainScreen;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fooddeliveryapp.AppUser.AppUser;
import com.example.fooddeliveryapp.R;

public class UserProfile extends AppCompatActivity {
    private TextView usernameText, latitudeText, longitudeText;
    private ImageButton exitButton;
    private AppUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);
        SharedPreferences sharedPreferences = getSharedPreferences("app_login_prefs", Context.MODE_PRIVATE);
        String lastLoggedUsername = sharedPreferences.getString("logged_in_username", null);
        ImageButton exit_btn = findViewById(R.id.exit_button);
        if(lastLoggedUsername!=null){
            TextView usernameText = findViewById(R.id.usernameText);
            TextView latitudeText = findViewById(R.id.latitudeText);
            TextView longitudeText = findViewById(R.id.longitudeText);

            usernameText.setText(lastLoggedUsername);

            String lat = sharedPreferences.getString("user_lat_" + lastLoggedUsername, "0");
            String lon = sharedPreferences.getString("user_lon_" + lastLoggedUsername, "0");

            latitudeText.setText(lat);
            longitudeText.setText(lon);
        }else{
            TextView usernameText = findViewById(R.id.usernameText);
            TextView latitudeText = findViewById(R.id.latitudeText);
            TextView longitudeText = findViewById(R.id.longitudeText);

            usernameText.setText("User info not available.");
            latitudeText.setText("-");
            longitudeText.setText("-");
        }

        exit_btn.setOnClickListener(view ->{
            Intent exitIntent = new Intent(UserProfile.this, UserMainActivity.class);
            startActivity(exitIntent);
        });

    }
}
