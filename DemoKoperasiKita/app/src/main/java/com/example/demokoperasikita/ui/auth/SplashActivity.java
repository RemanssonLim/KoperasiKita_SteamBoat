package com.example.demokoperasikita.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.utils.WindowInsetsHelper;

public class SplashActivity extends AppCompatActivity {

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable openLogin = () -> {

        Intent intent = new Intent(
                SplashActivity.this,
                LoginActivity.class
        );

        startActivity(intent);
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_kk_splash);

        // SAFE AREA SPLASH SCREEN

        WindowInsetsHelper.apply(
                this,
                R.color.kk_teal_dark,
                R.color.kk_splash_bottom,
                false,
                false
        );

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        handler.postDelayed(openLogin, 2000);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacks(openLogin);

        super.onDestroy();
    }
}