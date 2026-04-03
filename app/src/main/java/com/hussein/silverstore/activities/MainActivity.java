package com.hussein.silverstore.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.hussein.silverstore.R;
import com.hussein.silverstore.firebase.AuthManager;
import com.hussein.silverstore.firebase.FirestoreManager;
import com.hussein.silverstore.network.SilverPriceManager;
import com.hussein.silverstore.utils.FormatUtils;

public class MainActivity extends AppCompatActivity implements SilverPriceManager.PriceUpdateListener {

    private TextView tvSilverPrice, tvPriceStatus, tvLastUpdated, tvCartBadge;
    private View viewPricePulse;
    private SilverPriceManager priceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupClickListeners();

        priceManager = SilverPriceManager.getInstance(this);
        priceManager.setListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        priceManager.setListener(this);
        priceManager.startAutoUpdate();
        updateCartBadge();
    }

    @Override
    protected void onPause() {
        super.onPause();
        priceManager.stopAutoUpdate();
    }

    private void initViews() {
        tvSilverPrice = findViewById(R.id.tv_silver_price);
        tvPriceStatus = findViewById(R.id.tv_price_status);
        tvLastUpdated = findViewById(R.id.tv_last_updated);
        tvCartBadge = findViewById(R.id.tv_cart_badge);
        viewPricePulse = findViewById(R.id.view_price_pulse);
    }

    private void setupClickListeners() {
        // Category cards
        findViewById(R.id.card_bullion).setOnClickListener(v -> {
            startActivity(new Intent(this, BullionActivity.class));
        });

        findViewById(R.id.card_accessories).setOnClickListener(v -> {
            startActivity(new Intent(this, AccessoriesActivity.class));
        });

        findViewById(R.id.card_calculator).setOnClickListener(v -> {
            startActivity(new Intent(this, CalculatorActivity.class));
        });

        // Cart
        findViewById(R.id.btn_cart).setOnClickListener(v -> {
            startActivity(new Intent(this, CartActivity.class));
        });

        // Logout
        findViewById(R.id.btn_logout).setOnClickListener(v -> showLogoutDialog());
    }

    @Override
    public void onPriceUpdated(double priceUSD, String formattedTime) {
        runOnUiThread(() -> {
            tvSilverPrice.setText(FormatUtils.formatSilverOunce(priceUSD));
            tvPriceStatus.setText("مباشر ✦");
            tvPriceStatus.setTextColor(getColor(R.color.success));
            tvLastUpdated.setText("آخر تحديث: " + formattedTime);

            // Pulse animation
            if (viewPricePulse != null) {
                viewPricePulse.animate().alpha(1f).setDuration(200)
                        .withEndAction(() -> viewPricePulse.animate().alpha(0f).setDuration(600).start())
                        .start();
            }
        });
    }

    @Override
    public void onPriceUpdateFailed(double lastKnownPrice) {
        runOnUiThread(() -> {
            tvPriceStatus.setText("آخر سعر محفوظ");
            tvPriceStatus.setTextColor(getColor(R.color.warning));
            if (lastKnownPrice > 0) {
                tvSilverPrice.setText(FormatUtils.formatSilverOunce(lastKnownPrice));
            } else {
                tvSilverPrice.setText("—");
            }
        });
    }

    private void updateCartBadge() {
        FirestoreManager.getInstance().getCartItemCount(new FirestoreManager.Callback<Integer>() {
            @Override
            public void onSuccess(Integer count) {
                runOnUiThread(() -> {
                    if (tvCartBadge != null) {
                        tvCartBadge.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
                        tvCartBadge.setText(String.valueOf(count));
                    }
                });
            }
            @Override
            public void onFailure(String error) {}
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this, R.style.Theme_HusseinSilver_Dialog)
                .setTitle(getString(R.string.btn_logout))
                .setMessage(getString(R.string.logout_confirm))
                .setPositiveButton(getString(R.string.btn_confirm), (d, w) -> {
                    AuthManager.getInstance().logout();
                    Intent intent = new Intent(this, WelcomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }
}
