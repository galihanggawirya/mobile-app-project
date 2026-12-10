package com.example.latihanrestapi01;

import android.content.Context;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "http://172.16.41.251:8000/api/";

    private static Retrofit retrofit = null;

    public static ApiService getAuthService(Context context) {
        if (retrofit == null) {
            Context appContext = context.getApplicationContext();

            Interceptor authInterceptor = chain -> {
                String token = appContext
                        .getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
                        .getString("auth_token", "");
                Request request = chain.request().newBuilder()
                        .header("Accept", "application/json")
                        .build();
                if (!token.isEmpty()) {
                    request = request.newBuilder()
                            .header("Authorization", "Bearer " + token)
                            .build();
                }
                return chain.proceed(request);
            };

            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(authInterceptor)
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}
