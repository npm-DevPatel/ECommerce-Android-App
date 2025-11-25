package com.example.ecommerceapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerceapp.adapters.OrderAdapter;
import com.example.ecommerceapp.models.Order;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView totalOrdersTextView, totalRevenueTextView;
    private RecyclerView ordersRecyclerView;
    private ProgressBar progressBar;
    private Button logoutButton, refreshButton;

    private OrderAdapter orderAdapter;
    private List<Order> orderList;
    private FirebaseFirestore db;
    private ListenerRegistration ordersListener;
    private SharedPreferences sharedPreferences;

    private double totalRevenue = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Initialize views
        totalOrdersTextView = findViewById(R.id.totalOrdersTextView);
        totalRevenueTextView = findViewById(R.id.totalRevenueTextView);
        ordersRecyclerView = findViewById(R.id.ordersRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        logoutButton = findViewById(R.id.logoutButton);
        refreshButton = findViewById(R.id.refreshButton);

        // Initialize order list
        orderList = new ArrayList<>();

        // Setup RecyclerView
        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new OrderAdapter(orderList);
        ordersRecyclerView.setAdapter(orderAdapter);

        // Load orders with real-time updates
        setupRealtimeOrderListener();

        refreshButton.setOnClickListener(v -> refreshOrders());
        logoutButton.setOnClickListener(v -> logout());
    }

    private void setupRealtimeOrderListener() {
        progressBar.setVisibility(View.VISIBLE);

        // Listen to orders collection for real-time updates
        ordersListener = db.collection("orders")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    progressBar.setVisibility(View.GONE);

                    if (error != null) {
                        Toast.makeText(this, "Error loading orders: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (snapshots != null) {
                        for (DocumentChange dc : snapshots.getDocumentChanges()) {
                            Order order = dc.getDocument().toObject(Order.class);

                            switch (dc.getType()) {
                                case ADDED:
                                    // New order added
                                    orderList.add(order);
                                    orderAdapter.notifyItemInserted(orderList.size() - 1);
                                    Toast.makeText(this, "New order received!", Toast.LENGTH_SHORT).show();
                                    break;

                                case MODIFIED:
                                    // Order modified
                                    int modifiedIndex = findOrderIndex(order.getOrderId());
                                    if (modifiedIndex != -1) {
                                        orderList.set(modifiedIndex, order);
                                        orderAdapter.notifyItemChanged(modifiedIndex);
                                    }
                                    break;

                                case REMOVED:
                                    // Order removed
                                    int removedIndex = findOrderIndex(order.getOrderId());
                                    if (removedIndex != -1) {
                                        orderList.remove(removedIndex);
                                        orderAdapter.notifyItemRemoved(removedIndex);
                                    }
                                    break;
                            }
                        }

                        updateStatistics();
                    }
                });
    }

    private int findOrderIndex(String orderId) {
        for (int i = 0; i < orderList.size(); i++) {
            if (orderList.get(i).getOrderId().equals(orderId)) {
                return i;
            }
        }
        return -1;
    }

    private void refreshOrders() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("orders")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);

                    if (task.isSuccessful()) {
                        orderList.clear();

                        if (task.getResult() != null) {
                            orderList.addAll(task.getResult().toObjects(Order.class));
                            orderAdapter.notifyDataSetChanged();
                            updateStatistics();
                        }

                        Toast.makeText(this, "Orders refreshed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Error refreshing orders: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateStatistics() {
        int totalOrders = orderList.size();
        totalRevenue = 0;

        for (Order order : orderList) {
            if ("paid".equals(order.getPaymentStatus())) {
                totalRevenue += order.getTotalAmount();
            }
        }

        totalOrdersTextView.setText("Total Orders: " + totalOrders);
        totalRevenueTextView.setText("Total Revenue: KSH " + String.format("%.2f", totalRevenue));
    }

    private void logout() {
        // Remove listener
        if (ordersListener != null) {
            ordersListener.remove();
        }

        // Sign out from Firebase Auth - THIS IS THE KEY FIX!
        FirebaseAuth.getInstance().signOut();

        // Clear session
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Navigate to login with flags to clear the back stack
        Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove listener when activity is destroyed
        if (ordersListener != null) {
            ordersListener.remove();
        }
    }
}