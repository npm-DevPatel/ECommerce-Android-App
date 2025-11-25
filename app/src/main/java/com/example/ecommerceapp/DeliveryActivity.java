package com.example.ecommerceapp;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommerceapp.models.Product;

import java.util.ArrayList;
import java.util.List;

public class DeliveryActivity extends AppCompatActivity {

    private TextView orderSummaryTextView;
    private EditText streetAddressEditText, cityEditText, countyEditText, phoneEditText;
    private Button proceedToPaymentButton;

    private List<Product> selectedProducts;
    private double totalAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery);

        // Initialize views
        orderSummaryTextView = findViewById(R.id.orderSummaryTextView);
        streetAddressEditText = findViewById(R.id.streetAddressEditText);
        cityEditText = findViewById(R.id.cityEditText);
        countyEditText = findViewById(R.id.countyEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        proceedToPaymentButton = findViewById(R.id.proceedToPaymentButton);

        // Get selected products from intent - FIXED to work with all Android versions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            selectedProducts = getIntent().getParcelableArrayListExtra("selectedProducts", Product.class);
        } else {
            selectedProducts = getIntent().getParcelableArrayListExtra("selectedProducts");
        }

        if (selectedProducts == null || selectedProducts.isEmpty()) {
            Toast.makeText(this, "No products selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display order summary
        displayOrderSummary();

        proceedToPaymentButton.setOnClickListener(v -> validateAndProceed());
    }

    private void displayOrderSummary() {
        StringBuilder summary = new StringBuilder("Order Summary:\n\n");
        totalAmount = 0;

        for (Product product : selectedProducts) {
            double itemTotal = product.getPrice() * product.getQuantity();
            totalAmount += itemTotal;

            summary.append(product.getName())
                    .append(" x ").append(product.getQuantity())
                    .append(" = KSH ").append(String.format("%.2f", itemTotal))
                    .append("\n");
        }

        summary.append("\nTotal: KSH ").append(String.format("%.2f", totalAmount));
        orderSummaryTextView.setText(summary.toString());
    }

    private void validateAndProceed() {
        String streetAddress = streetAddressEditText.getText().toString().trim();
        String city = cityEditText.getText().toString().trim();
        String county = countyEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(streetAddress)) {
            streetAddressEditText.setError("Street address is required");
            return;
        }

        if (TextUtils.isEmpty(city)) {
            cityEditText.setError("City is required");
            return;
        }

        if (TextUtils.isEmpty(county)) {
            countyEditText.setError("County is required");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            phoneEditText.setError("Phone number is required");
            return;
        }

        if (phone.length() < 10) {
            phoneEditText.setError("Invalid phone number");
            return;
        }

        // Construct full address
        String fullAddress = streetAddress + ", " + city + ", " + county;

        // Proceed to payment
        Intent intent = new Intent(DeliveryActivity.this, PaymentActivity.class);
        intent.putParcelableArrayListExtra("selectedProducts", new ArrayList<>(selectedProducts));
        intent.putExtra("deliveryAddress", fullAddress);
        intent.putExtra("phoneNumber", phone);
        intent.putExtra("totalAmount", totalAmount);
        startActivity(intent);
    }
}