package com.hussein.silverstore.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.hussein.silverstore.R;
import com.hussein.silverstore.models.CartItem;
import com.hussein.silverstore.utils.FormatUtils;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface CartListener {
        void onQtyIncreased(CartItem item, int position);
        void onQtyDecreased(CartItem item, int position);
        void onItemDeleted(CartItem item, int position);
    }

    private final List<CartItem> items;
    private final CartListener listener;

    public CartAdapter(List<CartItem> items, CartListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName, tvWeight, tvQty, tvSubprice;
        private final MaterialButton btnIncrease, btnDecrease, btnDelete;

        CartViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_cart_item_name);
            tvWeight = itemView.findViewById(R.id.tv_cart_item_weight);
            tvQty = itemView.findViewById(R.id.tv_cart_qty);
            tvSubprice = itemView.findViewById(R.id.tv_cart_subprice);
            btnIncrease = itemView.findViewById(R.id.btn_qty_increase);
            btnDecrease = itemView.findViewById(R.id.btn_qty_decrease);
            btnDelete = itemView.findViewById(R.id.btn_delete_item);
        }

        void bind(CartItem item) {
            tvName.setText(item.getName());
            tvQty.setText(String.valueOf(item.getQty()));

            if (item.getWeightGrams() > 0) {
                tvWeight.setText(FormatUtils.formatWeight(item.getTotalWeight()));
                tvWeight.setVisibility(View.VISIBLE);
            } else {
                tvWeight.setVisibility(View.GONE);
            }

            // Show approximate price if we have pricePerGram
            if (item.getPricePerGram() > 0) {
                double subtotal = item.getTotalWeight() * item.getPricePerGram();
                tvSubprice.setText("≈ " + FormatUtils.formatPrice(subtotal));
                tvSubprice.setVisibility(View.VISIBLE);
            } else {
                tvSubprice.setVisibility(View.GONE);
            }

            int pos = getAdapterPosition();

            btnIncrease.setOnClickListener(v -> {
                if (listener != null && pos != RecyclerView.NO_ID) listener.onQtyIncreased(item, pos);
            });

            btnDecrease.setOnClickListener(v -> {
                if (listener != null && pos != RecyclerView.NO_ID) listener.onQtyDecreased(item, pos);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null && pos != RecyclerView.NO_ID) listener.onItemDeleted(item, pos);
            });
        }
    }
}
