package com.hussein.silverstore.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.hussein.silverstore.R;
import com.hussein.silverstore.adapters.ProductAdapter;
import com.hussein.silverstore.firebase.FirestoreManager;
import com.hussein.silverstore.models.CartItem;
import com.hussein.silverstore.models.Product;
import com.hussein.silverstore.network.SilverPriceManager;
import java.util.List;

public class BullionActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CircularProgressIndicator progressBar;
    private View viewEmpty;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        initViews();
        setupToolbar("سبائك وأونصات");
        loadProducts();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_products);
        progressBar = findViewById(R.id.progress_bar);
        viewEmpty = findViewById(R.id.view_empty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
    }

    private void setupToolbar(String title) {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadProducts() {
        showLoading(true);

        FirestoreManager.getInstance().getProductsByCategory(
                Product.CATEGORY_BULLION,
                new FirestoreManager.Callback<List<Product>>() {
                    @Override
                    public void onSuccess(List<Product> products) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            if (products.isEmpty()) {
                                viewEmpty.setVisibility(View.VISIBLE);
                            } else {
                                setupAdapter(products);
                            }
                        });
                    }

                    @Override
                    public void onFailure(String error) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            Toast.makeText(BullionActivity.this,
                                    getString(R.string.err_network), Toast.LENGTH_SHORT).show();
                        });
                    }
                });
    }

    private void setupAdapter(List<Product> products) {
        adapter = new ProductAdapter(products, product -> {
            double pricePerGram = SilverPriceManager.getInstance(this).getPricePerGram();
            CartItem item = new CartItem(
                    product.getProductId(),
                    product.getName(),
                    1,
                    product.getWeightGrams(),
                    product.getCategory()
            );
            item.setPricePerGram(pricePerGram);

            FirestoreManager.getInstance().addOrUpdateCartItem(item, new FirestoreManager.Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    runOnUiThread(() -> Toast.makeText(BullionActivity.this,
                            getString(R.string.product_added), Toast.LENGTH_SHORT).show());
                }
                @Override
                public void onFailure(String error) {
                    runOnUiThread(() -> Toast.makeText(BullionActivity.this,
                            error, Toast.LENGTH_SHORT).show());
                }
            });
        });

        recyclerView.setAdapter(adapter);
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(loading ? View.GONE : View.VISIBLE);
    }
}
