package com.hussein.silverstore.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.hussein.silverstore.R;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        MaterialButton btnLogin = findViewById(R.id.btn_login);
        btnLogin.setOnClickListener(v -> showAuthDialog());
    }

    private void showAuthDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_auth, null);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.Theme_HusseinSilver_Dialog)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        MaterialButton btnHaveAccount = dialogView.findViewById(R.id.btn_have_account);
        MaterialButton btnCreateAccount = dialogView.findViewById(R.id.btn_create_account);

        btnHaveAccount.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, LoginActivity.class));
        });

        btnCreateAccount.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, RegisterActivity.class));
        });

        dialog.show();
    }
}
