package com.hussein.silverstore.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.hussein.silverstore.R;
import com.hussein.silverstore.firebase.AuthManager;
import com.hussein.silverstore.utils.ValidationUtils;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private MaterialButton btnCreate;
    private CircularProgressIndicator progressBar;
    private TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnCreate = findViewById(R.id.btn_create_account);
        progressBar = findViewById(R.id.progress_bar);
        tvLogin = findViewById(R.id.tv_login);
    }

    private void setupClickListeners() {
        btnCreate.setOnClickListener(v -> attemptRegister());

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        findViewById(R.id.iv_back).setOnClickListener(v -> onBackPressed());
    }

    private void attemptRegister() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        boolean valid = true;
        clearErrors();

        if (name.isEmpty()) { tilName.setError("الرجاء إدخال الاسم"); valid = false; }
        if (email.isEmpty()) { tilEmail.setError(getString(R.string.err_empty_email)); valid = false; }
        else if (!ValidationUtils.isValidEmail(email)) { tilEmail.setError(getString(R.string.err_invalid_email)); valid = false; }
        if (password.isEmpty()) { tilPassword.setError(getString(R.string.err_empty_password)); valid = false; }
        else if (!ValidationUtils.isValidPassword(password)) { tilPassword.setError(getString(R.string.err_short_password)); valid = false; }
        if (!password.equals(confirmPassword)) { tilConfirmPassword.setError(getString(R.string.err_password_mismatch)); valid = false; }

        if (!valid) return;

        setLoading(true);

        AuthManager.getInstance().register(email, password, name, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                setLoading(false);
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(String error) {
                setLoading(false);
                tilEmail.setError(error);
            }
        });
    }

    private void clearErrors() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
    }

    private void setLoading(boolean loading) {
        btnCreate.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
