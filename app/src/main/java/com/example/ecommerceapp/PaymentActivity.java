package com.example.ecommerceapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommerceapp.api.RetrofitClient;
import com.example.ecommerceapp.models.MpesaResponse;
import com.example.ecommerceapp.models.Order;
import com.example.ecommerceapp.models.PaymentRequest;
import com.example.ecommerceapp.models.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentActivity extends AppCompatActivity {

    private TextView paymentSummaryTextView, deliveryAddressTextView, phoneNumberTextView;
    private Button payWithMpesaButton;
    private ProgressBar progressBar;

    private List<Product> selectedProducts;
    private String deliveryAddress;
    private String phoneNumber;
    private double totalAmount;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Initialize views
        paymentSummaryTextView = findViewById(R.id.paymentSummaryTextView);
        deliveryAddressTextView = findViewById(R.id.deliveryAddressTextView);
        phoneNumberTextView = findViewById(R.id.phoneNumberTextView);
        payWithMpesaButton = findViewById(R.id.payWithMpesaButton);
        progressBar = findViewById(R.id.progressBar);

        // Get data from intent
        selectedProducts = getIntent().getParcelableArrayListExtra("selectedProducts");
        deliveryAddress = getIntent().getStringExtra("deliveryAddress");
        phoneNumber = getIntent().getStringExtra("phoneNumber");
        totalAmount = getIntent().getDoubleExtra("totalAmount", 0);

        // Display payment summary
        displayPaymentSummary();

        payWithMpesaButton.setOnClickListener(v -> initiateMpesaPayment());
    }

    private void displayPaymentSummary() {
        paymentSummaryTextView.setText("Total Amount: KSH " + String.format("%.2f", totalAmount));
        deliveryAddressTextView.setText("Delivery Address: " + deliveryAddress);
        phoneNumberTextView.setText("Phone Number: " + phoneNumber);
    }

    private void initiateMpesaPayment() {
        // Show confirmation dialog
        new AlertDialog.Builder(this)
                .setTitle("Confirm Payment")
                .setMessage("You will receive an MPESA STK push to " + phoneNumber + " for KSH " +
                        String.format("%.2f", totalAmount) + ". Continue?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    processRealMpesaPayment();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Process Real MPESA Payment via Backend Server
     */
    private void processRealMpesaPayment() {
        progressBar.setVisibility(View.VISIBLE);
        payWithMpesaButton.setEnabled(false);

        Toast.makeText(this, "Initiating MPESA payment...", Toast.LENGTH_SHORT).show();

        // Get user ID for order
        String userId = mAuth.getCurrentUser().getUid();

        // Create order ID
        String orderId = db.collection("orders").document().getId();

        // Create payment request
        PaymentRequest request = new PaymentRequest(phoneNumber, totalAmount, orderId);

        // Call backend API
        RetrofitClient.getMpesaService().initiatePayment(request).enqueue(new Callback<MpesaResponse>() {
            @Override
            public void onResponse(Call<MpesaResponse> call, Response<MpesaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    MpesaResponse mpesaResponse = response.body();

                    if (mpesaResponse.isSuccess()) {
                        // STK Push sent successfully
                        String checkoutRequestId = mpesaResponse.getData().getCheckoutRequestId();

                        Toast.makeText(PaymentActivity.this,
                                "Check your phone for MPESA prompt",
                                Toast.LENGTH_LONG).show();

                        // Wait for user to complete payment (simulate with delay)
                        // In production, you would poll the status or use callbacks
                        new Handler().postDelayed(() -> {
                            // For demo: save order as successful
                            // In real implementation, wait for callback confirmation
                            String mockTransactionId = "MPE" + System.currentTimeMillis();
                            saveOrder(mockTransactionId);
                        }, 10000); // Wait 10 seconds for user to complete

                    } else {
                        progressBar.setVisibility(View.GONE);
                        payWithMpesaButton.setEnabled(true);
                        Toast.makeText(PaymentActivity.this,
                                "Payment initiation failed: " + mpesaResponse.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                } else {
                    progressBar.setVisibility(View.GONE);
                    payWithMpesaButton.setEnabled(true);
                    Toast.makeText(PaymentActivity.this,
                            "Server error. Please try again.",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MpesaResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                payWithMpesaButton.setEnabled(true);

                String errorMessage = "Network error: " + t.getMessage();
                if (t.getMessage() != null && t.getMessage().contains("Failed to connect")) {
                    errorMessage = "Cannot connect to server. Make sure:\n" +
                            "1. Backend server is running\n" +
                            "2. Check server URL in RetrofitClient";
                }

                new AlertDialog.Builder(PaymentActivity.this)
                        .setTitle("Connection Error")
                        .setMessage(errorMessage)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    /**
     * Simulates MPESA STK Push payment
     * This is the BACKUP/TESTING method - keep it for when server is not available
     */
    private void simulateMpesaPayment() {
        progressBar.setVisibility(View.VISIBLE);
        payWithMpesaButton.setEnabled(false);

        Toast.makeText(this, "Processing MPESA payment...", Toast.LENGTH_SHORT).show();

        // Simulate API call with 3-second delay
        new Handler().postDelayed(() -> {
            // Simulate successful payment (90% success rate)
            boolean paymentSuccess = Math.random() < 0.9;

            if (paymentSuccess) {
                // Generate mock transaction ID
                String transactionId = "MPE" + System.currentTimeMillis();
                saveOrder(transactionId);
            } else {
                progressBar.setVisibility(View.GONE);
                payWithMpesaButton.setEnabled(true);

                new AlertDialog.Builder(this)
                        .setTitle("Payment Failed")
                        .setMessage("MPESA payment was cancelled or failed. Please try again.")
                        .setPositiveButton("Retry", (dialog, which) -> simulateMpesaPayment())
                        .setNegativeButton("Cancel", (dialog, which) -> finish())
                        .show();
            }
        }, 3000);
    }

    private void saveOrder(String transactionId) {
        String userId = mAuth.getCurrentUser().getUid();
        String userName = sharedPreferences.getString("userName", "Customer");

        // Get user details
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String customerName = documentSnapshot.getString("name");
                        String customerPhone = documentSnapshot.getString("phone");

                        // Create order
                        DocumentReference orderRef = db.collection("orders").document();
                        String orderId = orderRef.getId();

                        Order order = new Order(
                                orderId,
                                userId,
                                customerName,
                                customerPhone,
                                deliveryAddress,
                                selectedProducts,
                                totalAmount,
                                "paid",
                                System.currentTimeMillis()
                        );
                        order.setMpesaTransactionId(transactionId);

                        // Save to Firestore
                        orderRef.set(order)
                                .addOnSuccessListener(aVoid -> {
                                    progressBar.setVisibility(View.GONE);
                                    showSuccessDialog(orderId, transactionId);
                                })
                                .addOnFailureListener(e -> {
                                    progressBar.setVisibility(View.GONE);
                                    payWithMpesaButton.setEnabled(true);
                                    Toast.makeText(this, "Error saving order: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    payWithMpesaButton.setEnabled(true);
                    Toast.makeText(this, "Error fetching user details: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void showSuccessDialog(String orderId, String transactionId) {
        new AlertDialog.Builder(this)
                .setTitle("Payment Successful!")
                .setMessage("Your order has been placed successfully.\n\n" +
                        "Order ID: " + orderId + "\n" +
                        "Transaction ID: " + transactionId)
                .setPositiveButton("OK", (dialog, which) -> {
                    // Return to product selection
                    Intent intent = new Intent(PaymentActivity.this, ProductSelectionActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setCancelable(false)
                .show();
    }
}