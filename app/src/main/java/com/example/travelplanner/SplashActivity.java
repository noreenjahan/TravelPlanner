package com.example.travelplanner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("users", MODE_PRIVATE);
            boolean loggedIn = prefs.getBoolean("isLoggedIn", false);

            Intent intent = new Intent(SplashActivity.this,
                    loggedIn ? DashboardActivity.class : MainActivity.class);
            startActivity(intent);
            finish();
        }, 2000);
    }
}