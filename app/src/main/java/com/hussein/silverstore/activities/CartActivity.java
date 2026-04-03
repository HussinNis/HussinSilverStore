package com.hussein.silverstore.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.hussein.silverstore.R;
import com.hussein.silverstore.adapters.CartAdapter;
import com.hussein.silverstore.firebase.FirestoreManager;
import com.hussein.silverstore.models.CartItem;
import com.hussein.silverstore.network.SilverPriceManager;
import com.hussein.silverstore.utils.FormatUtils;
import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.CartListener {

    private RecyclerView recyclerView;
    private CircularProgressIndicator progressBar;
    private View viewEmpty, layoutSummary;
    private TextView tvSubtotal, tvMargin, tvTotal;
    private MaterialButton btnClearCart, btnCheckout;
    private CartAdapter adapter;
    private List<CartItem> cartItems;
    private SilverPriceManager priceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        priceManager = SilverPriceManager.getInstance(this);
        initViews();
        setupToolbar();
        loadCart();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_cart);
        progressBar = findViewById(R.id.progress_bar);
        viewEmpty = findViewById(R.id.view_empty);
        layoutSummary = findViewById(R.id.layout_summary);
        tvSubtotal = findViewById(R.id.tv_subtotal);
        tvMargin = findViewById(R.id.tv_margin);
        tvTotal = findViewById(R.id.tv_total);
        btnClearCart = findViewById(R.id.btn_clear_cart);
        btnCheckout = findViewById(R.id.btn_checkout);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupToolbar() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.cart_title));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadCart() {
        showLoading(true);

        FirestoreManager.getInstance().getCartItems(new FirestoreManager.Callback<List<CartItem>>() {
            @Override
            public void onSuccess(List<CartItem> items) {
                runOnUiThread(() -> {
                    showLoading(false);
                    cartItems = items;

                    if (items.isEmpty()) {
                        showEmpty(true);
                    } else {
                        showEmpty(false);
                        setupAdapter(items);
                        updateSummary(items);
                    }
                });
            }

            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(CartActivity.this, error, Toast.LENGTH_SHORT).show();
                });
            }
        });

        btnClearCart.setOnClickListener(v -> confirmClearCart());
        btnCheckout.setOnClickListener(v ->
                Toast.makeText(this, "سيتم تفعيل الدفع قريباً ✦", Toast.LENGTH_SHORT).show()
        );
    }

    private void setupAdapter(List<CartItem> items) {
        adapter = new CartAdapter(items, this);
        recyclerView.setAdapter(adapter);
    }

    private void updateSummary(List<CartItem> items) {
        double pricePerGram = priceManager.getPricePerGram();
        double subtotal = 0;

        for (CartItem item : items) {
            if (item.isWeightOrder()) {
                subtotal += item.getWeightGrams() * item.getPricePerGram();
            } else {
                subtotal += item.getTotalWeight() * pricePerGram;
            }
        }

        double margin = subtotal * SilverPriceManager.PROFIT_MARGIN;
        double total = subtotal + margin;

        tvSubtotal.setText(FormatUtils.formatPrice(subtotal));
        tvMargin.setText(FormatUtils.formatPrice(margin));
        tvTotal.setText(FormatUtils.formatPrice(total));
    }

    @Override
    public void onQtyIncreased(CartItem item, int position) {
        int newQty = item.getQty() + 1;
        FirestoreManager.getInstance().updateCartItemQty(item.getProductId(), newQty,
                new FirestoreManager.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        runOnUiThread(() -> {
                            item.setQty(newQty);
                            adapter.notifyItemChanged(position);
                            updateSummary(cartItems);
                        });
                    }
                    @Override
                    public void onFailure(String error) {}
                });
    }

    @Override
    public void onQtyDecreased(CartItem item, int position) {
        int newQty = item.getQty() - 1;
        if (newQty <= 0) {
            onItemDeleted(item, position);
            return;
        }
        FirestoreManager.getInstance().updateCartItemQty(item.getProductId(), newQty,
                new FirestoreManager.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        runOnUiThread(() -> {
                            item.setQty(newQty);
                            adapter.notifyItemChanged(position);
                            updateSummary(cartItems);
                        });
                    }
                    @Override
                    public void onFailure(String error) {}
                });
    }

    @Override
    public void onItemDeleted(CartItem item, int position) {
        FirestoreManager.getInstance().removeCartItem(item.getProductId(),
                new FirestoreManager.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        runOnUiThread(() -> {
                            cartItems.remove(position);
                            adapter.notifyItemRemoved(position);
                            updateSummary(cartItems);
                            if (cartItems.isEmpty()) showEmpty(true);
                        });
                    }
                    @Override
                    public void onFailure(String error) {
                        runOnUiThread(() ->
                                Toast.makeText(CartActivity.this, error, Toast.LENGTH_SHORT).show());
                    }
                });
    }

    private void confirmClearCart() {
        new AlertDialog.Builder(this, R.style.Theme_HusseinSilver_Dialog)
                .setTitle("إفراغ السلة")
                .setMessage("هل تريد إزالة جميع العناصر من السلة؟")
                .setPositiveButton("إفراغ", (d, w) -> clearCart())
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }

    private void clearCart() {
        FirestoreManager.getInstance().clearCart(new FirestoreManager.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    cartItems.clear();
                    adapter.notifyDataSetChanged();
                    showEmpty(true);
                });
            }
            @Override
            public void onFailure(String error) {
                runOnUiThread(() ->
                        Toast.makeText(CartActivity.this, error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(loading ? View.GONE : View.VISIBLE);
    }

    private void showEmpty(boolean empty) {
        viewEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        layoutSummary.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
