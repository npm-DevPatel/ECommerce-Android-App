package com.example.ecommerceapp.api;

import com.example.ecommerceapp.models.MpesaResponse;
import com.example.ecommerceapp.models.PaymentRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface MpesaApiService {

    @POST("api/mpesa/stkpush")
    Call<MpesaResponse> initiatePayment(@Body PaymentRequest request);
}