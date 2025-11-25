package com.example.ecommerceapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecommerceapp.adapters.ProductAdapter;
import com.example.ecommerceapp.models.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ProductSelectionActivity extends AppCompatActivity implements ProductAdapter.OnProductSelectedListener {

    private Button proceedButton;
    private ProgressBar progressBar;

    private ProductAdapter productAdapter;
    private List<Product> productList;
    private List<Product> selectedProducts;
    private FirebaseFirestore db;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_selection);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Initialize views
        RecyclerView productsRecyclerView = findViewById(R.id.productsRecyclerView);
        proceedButton = findViewById(R.id.proceedButton);
        Button logoutButton = findViewById(R.id.logoutButton);
        progressBar = findViewById(R.id.progressBar);

        // Initialize lists
        productList = new ArrayList<>();
        selectedProducts = new ArrayList<>();

        // Setup RecyclerView
        productsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new ProductAdapter(productList, this);
        productsRecyclerView.setAdapter(productAdapter);

        // Load products
        loadProducts();

        proceedButton.setOnClickListener(v -> {
            if (selectedProducts.isEmpty()) {
                Toast.makeText(this, "Please select at least one product", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedProducts.size() > 3) {
                Toast.makeText(this, "You can only select up to 3 products", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save selected products and proceed to delivery
            Intent intent = new Intent(ProductSelectionActivity.this, DeliveryActivity.class);
            intent.putParcelableArrayListExtra("selectedProducts", new ArrayList<>(selectedProducts));
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> logout());
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("products")
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);

                    if (task.isSuccessful()) {
                        productList.clear();

                        // If no products exist, create sample products
                        if (task.getResult().isEmpty()) {
                            createSampleProducts();
                        } else {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Product product = document.toObject(Product.class);
                                productList.add(product);
                            }
                            productAdapter.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(this, "Error loading products: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void createSampleProducts() {
        // Create sample products for demonstration
        List<Product> sampleProducts = new ArrayList<>();
        sampleProducts.add(new Product("1", "Laptop", "High-performance laptop", 45000.0, ""));
        sampleProducts.add(new Product("2", "Smartphone", "Latest Android smartphone", 25000.0, ""));
        sampleProducts.add(new Product("3", "Headphones", "Wireless noise-canceling headphones", 5000.0, ""));
        sampleProducts.add(new Product("4", "Smart Watch", "Fitness tracking smartwatch", 8000.0, ""));
        sampleProducts.add(new Product("5", "Tablet", "10-inch Android tablet", 18000.0, ""));

        // Save to Firestore
        for (Product product : sampleProducts) {
            db.collection("products").document(product.getId()).set(product);
        }

        productList.addAll(sampleProducts);
        productAdapter.notifyDataSetChanged();
    }

    @Override
    public void onProductSelected(Product product, boolean isSelected) {
        if (isSelected) {
            if (selectedProducts.size() >= 3) {
                Toast.makeText(this, "Maximum 3 products allowed", Toast.LENGTH_SHORT).show();
                return;
            }
            selectedProducts.add(product);
        } else {
            selectedProducts.remove(product);
        }

        // Update button text
        if (selectedProducts.isEmpty()) {
            proceedButton.setText("Select Products");
        } else {
            proceedButton.setText("Proceed (" + selectedProducts.size() + " selected)");
        }
    }

    private void logout() {
        // Sign out from Firebase Auth - THIS IS THE KEY FIX!
        FirebaseAuth.getInstance().signOut();

        // Clear SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Navigate to login with flags to clear the back stack
        Intent intent = new Intent(ProductSelectionActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}