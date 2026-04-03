package com.hussein.silverstore.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.hussein.silverstore.R;
import com.hussein.silverstore.models.Product;
import com.hussein.silverstore.utils.FormatUtils;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    private final List<Product> products;
    private final OnAddToCartListener listener;

    public ProductAdapter(List<Product> products, OnAddToCartListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product);

        // Staggered entry animation
        holder.itemView.startAnimation(
                AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.item_slide_in));
    }

    @Override
    public int getItemCount() { return products.size(); }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName, tvWeight, tvOrigin, tvCategory;
        private final MaterialButton btnAddCart;
        private final View viewCategoryIndicator;

        ProductViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvWeight = itemView.findViewById(R.id.tv_product_weight);
            tvOrigin = itemView.findViewById(R.id.tv_product_origin);
            tvCategory = itemView.findViewById(R.id.tv_product_category);
            btnAddCart = itemView.findViewById(R.id.btn_add_cart);
            viewCategoryIndicator = itemView.findViewById(R.id.view_category_indicator);
        }

        void bind(Product product) {
            tvName.setText(product.getName());

            if (product.getWeightGrams() > 0) {
                tvWeight.setText(FormatUtils.formatWeight(product.getWeightGrams()));
                tvWeight.setVisibility(View.VISIBLE);
            } else {
                tvWeight.setVisibility(View.GONE);
            }

            if (product.getOrigin() != null && !product.getOrigin().isEmpty()) {
                tvOrigin.setText(product.getOrigin());
                tvOrigin.setVisibility(View.VISIBLE);
            } else {
                tvOrigin.setVisibility(View.GONE);
            }

            if (product.isBullion()) {
                tvCategory.setText("سبيكة / أونصة");
                viewCategoryIndicator.setBackgroundColor(
                        itemView.getContext().getColor(R.color.silver_primary));
            } else {
                tvCategory.setText("اكسسوار");
                viewCategoryIndicator.setBackgroundColor(
                        itemView.getContext().getColor(R.color.gold_accent));
            }

            btnAddCart.setOnClickListener(v -> {
                if (listener != null) listener.onAddToCart(product);
                // Visual feedback
                btnAddCart.setEnabled(false);
                btnAddCart.setText("✓ أُضيف");
                itemView.postDelayed(() -> {
                    btnAddCart.setEnabled(true);
                    btnAddCart.setText(itemView.getContext().getString(R.string.btn_add_cart));
                }, 1500);
            });
        }
    }
}
