package com.hussein.silverstore.activities;

import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.hussein.silverstore.R;
import com.hussein.silverstore.firebase.FirestoreManager;
import com.hussein.silverstore.models.CartItem;
import com.hussein.silverstore.network.SilverPriceManager;
import com.hussein.silverstore.utils.FormatUtils;
import com.hussein.silverstore.utils.ValidationUtils;

public class CalculatorActivity extends AppCompatActivity {

    private TextInputLayout tilGrams;
    private TextInputEditText etGrams;
    private MaterialButton btnCalculate, btnAddToCart;
    private View cardResult;
    private TextView tvPricePerGram, tvPriceBeforeMargin, tvMarginAmount, tvTotalPrice, tvCurrentOuncePrice;

    private double lastCalculatedGrams = 0;
    private double lastPricePerGram = 0;
    private SilverPriceManager priceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        priceManager = SilverPriceManager.getInstance(this);
        initViews();
        setupToolbar();
        setupClickListeners();
        updateOunceDisplay();
    }

    private void initViews() {
        tilGrams = findViewById(R.id.til_grams);
        etGrams = findViewById(R.id.et_grams);
        btnCalculate = findViewById(R.id.btn_calculate);
        btnAddToCart = findViewById(R.id.btn_add_to_cart);
        cardResult = findViewById(R.id.card_result);
        tvPricePerGram = findViewById(R.id.tv_price_per_gram);
        tvPriceBeforeMargin = findViewById(R.id.tv_price_before_margin);
        tvMarginAmount = findViewById(R.id.tv_margin_amount);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        tvCurrentOuncePrice = findViewById(R.id.tv_current_ounce_price);
    }

    private void setupToolbar() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.calc_title));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void updateOunceDisplay() {
        double ouncePrice = priceManager.getCurrentPrice();
        if (tvCurrentOuncePrice != null) {
            if (ouncePrice > 0) {
                tvCurrentOuncePrice.setText(FormatUtils.formatPrice(ouncePrice));
            } else {
                tvCurrentOuncePrice.setText("جاري التحميل...");
            }
        }
    }

    private void setupClickListeners() {
        btnCalculate.setOnClickListener(v -> calculate());

        btnAddToCart.setOnClickListener(v -> {
            if (lastCalculatedGrams <= 0) {
                Toast.makeText(this, "قم بإجراء الحساب أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            addWeightOrderToCart();
        });
    }

    private void calculate() {
        String gramsStr = etGrams.getText() != null ? etGrams.getText().toString().trim() : "";
        tilGrams.setError(null);

        if (gramsStr.isEmpty()) {
            tilGrams.setError(getString(R.string.err_grams_empty));
            return;
        }

        if (!ValidationUtils.isValidGrams(gramsStr)) {
            tilGrams.setError(getString(R.string.err_grams_invalid));
            return;
        }

        double ouncePrice = priceManager.getCurrentPrice();
        if (ouncePrice <= 0) {
            Toast.makeText(this, getString(R.string.err_no_price), Toast.LENGTH_SHORT).show();
            return;
        }

        double grams = ValidationUtils.parseGrams(gramsStr);
        lastCalculatedGrams = grams;

        // Calculations
        double pricePerGram = ouncePrice / SilverPriceManager.TROY_OUNCE_GRAMS;
        lastPricePerGram = pricePerGram;

        double rawPrice = grams * pricePerGram;
        double marginAmt = rawPrice * SilverPriceManager.PROFIT_MARGIN;
        double total = rawPrice + marginAmt;

        // Display
        tvPricePerGram.setText(FormatUtils.formatPrice(pricePerGram));
        tvPriceBeforeMargin.setText(FormatUtils.formatPrice(rawPrice));
        tvMarginAmount.setText(FormatUtils.formatPrice(marginAmt));
        tvTotalPrice.setText(FormatUtils.formatPrice(total));

        // Show result card with animation
        if (cardResult.getVisibility() != View.VISIBLE) {
            cardResult.setVisibility(View.VISIBLE);
            cardResult.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in));
        }

        btnAddToCart.setVisibility(View.VISIBLE);
    }

    private void addWeightOrderToCart() {
        String name = lastCalculatedGrams + " جرام فضة (طلب وزن)";
        CartItem item = new CartItem(
                "weight_" + System.currentTimeMillis(),
                name,
                lastCalculatedGrams,
                lastPricePerGram
        );

        FirestoreManager.getInstance().addOrUpdateCartItem(item, new FirestoreManager.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    Toast.makeText(CalculatorActivity.this,
                            getString(R.string.product_added), Toast.LENGTH_SHORT).show();
                    btnAddToCart.setEnabled(false);
                    btnAddToCart.setText("✓ تمت الإضافة للسلة");
                });
            }
            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> Toast.makeText(CalculatorActivity.this,
                        error, Toast.LENGTH_SHORT).show());
            }
        });
    }
}
