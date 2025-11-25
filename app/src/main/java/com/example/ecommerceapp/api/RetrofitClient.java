package com.example.ecommerceapp.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

public class RetrofitClient {

    private static Retrofit retrofit = null;

    // IMPORTANT: Change this to your server URL
    // For local testing on emulator: use "http://10.0.2.2:3000/"
    // For local testing on real device: use "http://YOUR_COMPUTER_IP:3000/"
    // For production: use your deployed server URL
    private static final String BASE_URL = "https://mpesa-backend-oea4.onrender.com";

    public static Retrofit getClient() {
        if (retrofit == null) {
            // Add logging interceptor
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static MpesaApiService getMpesaService() {
        return getClient().create(MpesaApiService.class);
    }
}