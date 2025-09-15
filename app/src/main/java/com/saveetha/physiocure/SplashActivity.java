package com.saveetha.physiocure;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;


public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DISPLAY_LENGTH = 2500; // 2.5 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        SharedPreferences prefs = getSharedPreferences("PhysiocurePrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            // User is already logged in, move to MainActivity

            if (prefs.getString("selected_category", null) != null) {
                new Handler().postDelayed(() -> {
                    Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }, SPLASH_DISPLAY_LENGTH);

            } else {
                new Handler().postDelayed(() -> {

                    Intent intent = new Intent(SplashActivity.this, ActivityInjurySelection.class);
                    startActivity(intent);
                    finish();
                }, SPLASH_DISPLAY_LENGTH);
            }
        } else {
            // Delay and move to MainActivity
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(SplashActivity.this, AuthActivity.class);
                startActivity(intent);
                finish();
            }, SPLASH_DISPLAY_LENGTH);
        }


    }
}
