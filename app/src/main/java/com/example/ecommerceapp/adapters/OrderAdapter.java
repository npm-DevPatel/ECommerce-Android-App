package com.example.ecommerceapp.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.Order;
import com.example.ecommerceapp.models.Product;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;

    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.orderIdTextView.setText("Order #" + order.getOrderId().substring(0, 8));
        holder.customerNameTextView.setText("Customer: " + order.getCustomerName());
        holder.customerPhoneTextView.setText("Phone: " + order.getCustomerPhone());
        holder.deliveryAddressTextView.setText("Address: " + order.getDeliveryAddress());

        // Format products
        StringBuilder productsText = new StringBuilder("Products:\n");
        if (order.getProducts() != null) {
            for (Product product : order.getProducts()) {
                productsText.append("• ")
                        .append(product.getName())
                        .append(" x ")
                        .append(product.getQuantity())
                        .append("\n");
            }
        }
        holder.productsTextView.setText(productsText.toString());

        holder.totalAmountTextView.setText("Total: KSH " + String.format("%.2f", order.getTotalAmount()));

        // Payment status with color
        String status = order.getPaymentStatus();
        holder.paymentStatusTextView.setText("Status: " + status.toUpperCase());
        if ("paid".equals(status)) {
            holder.paymentStatusTextView.setTextColor(Color.parseColor("#4CAF50"));
        } else if ("pending".equals(status)) {
            holder.paymentStatusTextView.setTextColor(Color.parseColor("#FF9800"));
        } else {
            holder.paymentStatusTextView.setTextColor(Color.parseColor("#F44336"));
        }

        // Transaction ID
        if (order.getMpesaTransactionId() != null) {
            holder.transactionIdTextView.setText("Transaction: " + order.getMpesaTransactionId());
            holder.transactionIdTextView.setVisibility(View.VISIBLE);
        } else {
            holder.transactionIdTextView.setVisibility(View.GONE);
        }

        // Format timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String dateTime = sdf.format(new Date(order.getTimestamp()));
        holder.timestampTextView.setText("Date: " + dateTime);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView orderIdTextView;
        TextView customerNameTextView;
        TextView customerPhoneTextView;
        TextView deliveryAddressTextView;
        TextView productsTextView;
        TextView totalAmountTextView;
        TextView paymentStatusTextView;
        TextView transactionIdTextView;
        TextView timestampTextView;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            orderIdTextView = itemView.findViewById(R.id.orderIdTextView);
            customerNameTextView = itemView.findViewById(R.id.customerNameTextView);
            customerPhoneTextView = itemView.findViewById(R.id.customerPhoneTextView);
            deliveryAddressTextView = itemView.findViewById(R.id.deliveryAddressTextView);
            productsTextView = itemView.findViewById(R.id.productsTextView);
            totalAmountTextView = itemView.findViewById(R.id.totalAmountTextView);
            paymentStatusTextView = itemView.findViewById(R.id.paymentStatusTextView);
            transactionIdTextView = itemView.findViewById(R.id.transactionIdTextView);
            timestampTextView = itemView.findViewById(R.id.timestampTextView);
        }
    }
}