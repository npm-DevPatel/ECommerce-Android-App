package com.example.ecommerceapp.adapters;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private OnProductSelectedListener listener;

    public interface OnProductSelectedListener {
        void onProductSelected(Product product, boolean isSelected);
    }

    public ProductAdapter(List<Product> productList, OnProductSelectedListener listener) {
        this.productList = productList;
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
        Product product = productList.get(position);

        holder.productNameTextView.setText(product.getName());
        holder.productDescriptionTextView.setText(product.getDescription());
        holder.productPriceTextView.setText("KSH " + String.format("%.2f", product.getPrice()));

        // Load product image using Glide
        if (!TextUtils.isEmpty(product.getImageUrl())) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getImageUrl())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(holder.productImageView);
        } else {
            // Show placeholder if no image URL
            holder.productImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Remove previous TextWatcher to avoid multiple listeners
        if (holder.quantityTextWatcher != null) {
            holder.quantityEditText.removeTextChangedListener(holder.quantityTextWatcher);
        }

        // Reset checkbox state
        holder.productCheckBox.setOnCheckedChangeListener(null);
        holder.productCheckBox.setChecked(product.getQuantity() > 0);

        holder.productCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                holder.quantityEditText.setVisibility(View.VISIBLE);
                int quantity = 1;
                try {
                    String text = holder.quantityEditText.getText().toString().trim();
                    if (!text.isEmpty()) {
                        quantity = Integer.parseInt(text);
                        if (quantity < 1) quantity = 1;
                    }
                } catch (NumberFormatException e) {
                    quantity = 1;
                }
                holder.quantityEditText.setText(String.valueOf(quantity));
                product.setQuantity(quantity);
                listener.onProductSelected(product, true);
            } else {
                holder.quantityEditText.setVisibility(View.GONE);
                product.setQuantity(0);
                listener.onProductSelected(product, false);
            }
        });

        // Set up quantity EditText
        holder.quantityEditText.setVisibility(product.getQuantity() > 0 ? View.VISIBLE : View.GONE);
        if (product.getQuantity() > 0) {
            holder.quantityEditText.setText(String.valueOf(product.getQuantity()));
        } else {
            holder.quantityEditText.setText("");
        }

        // Add TextWatcher to update quantity when user types
        holder.quantityTextWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Not needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (holder.productCheckBox.isChecked()) {
                    try {
                        String text = s.toString().trim();
                        if (!text.isEmpty()) {
                            int quantity = Integer.parseInt(text);
                            if (quantity > 0) {
                                product.setQuantity(quantity);
                            } else {
                                // If user enters 0 or negative, set to 1
                                product.setQuantity(1);
                                holder.quantityEditText.setText("1");
                                holder.quantityEditText.setSelection(1);
                            }
                        }
                    } catch (NumberFormatException e) {
                        // Invalid number, keep previous quantity
                    }
                }
            }
        };
        holder.quantityEditText.addTextChangedListener(holder.quantityTextWatcher);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImageView;
        TextView productNameTextView;
        TextView productDescriptionTextView;
        TextView productPriceTextView;
        CheckBox productCheckBox;
        EditText quantityEditText;
        TextWatcher quantityTextWatcher;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImageView = itemView.findViewById(R.id.productImageView);
            productNameTextView = itemView.findViewById(R.id.productNameTextView);
            productDescriptionTextView = itemView.findViewById(R.id.productDescriptionTextView);
            productPriceTextView = itemView.findViewById(R.id.productPriceTextView);
            productCheckBox = itemView.findViewById(R.id.productCheckBox);
            quantityEditText = itemView.findViewById(R.id.quantityEditText);
        }
    }
}