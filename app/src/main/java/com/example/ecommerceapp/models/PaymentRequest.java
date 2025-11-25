package com.example.ecommerceapp.models;

public class PaymentRequest {
    private String phoneNumber;
    private double amount;
    private String orderId;

    public PaymentRequest(String phoneNumber, double amount, String orderId) {
        this.phoneNumber = phoneNumber;
        this.amount = amount;
        this.orderId = orderId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}