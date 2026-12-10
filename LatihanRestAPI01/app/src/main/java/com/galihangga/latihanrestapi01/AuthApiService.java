package com.galihangga.latihanrestapi01;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface AuthApiService {
    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    // Rute di bawah butuh header Authorization: Bearer <token>.
    // ApiClient menambahkannya otomatis setelah setAuthToken() dipanggil.
    @GET("api/me")
    Call<MeResponse> me();

    @POST("api/logout")
    Call<LoginResponse> logout();
}
