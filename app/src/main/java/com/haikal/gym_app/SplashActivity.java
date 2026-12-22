package com.haikal.gym_app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2000L;

    // SharedPreferences
    private static final String PREFS_NAME = "gym_prefs";
    private static final String KEY_USER_ID = "user_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            boolean isLoggedIn = prefs.contains(KEY_USER_ID);

            Intent intent = new Intent(
                    SplashActivity.this,
                    isLoggedIn ? MainActivity.class : LoginActivity.class
            );
            startActivity(intent);
            finish();
        }, SPLASH_DELAY_MS);
    }
}
