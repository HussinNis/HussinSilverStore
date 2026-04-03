package com.hussein.silverstore.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.hussein.silverstore.R;
import com.hussein.silverstore.firebase.AuthManager;
import com.hussein.silverstore.firebase.FirestoreManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Seed products on first launch
        FirestoreManager.getInstance().seedProducts(new FirestoreManager.Callback<Void>() {
            @Override public void onSuccess(Void result) {}
            @Override public void onFailure(String error) {}
        });

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (AuthManager.getInstance().isLoggedIn()) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, WelcomeActivity.class));
            }
            finish();
        }, 2200);
    }
}
