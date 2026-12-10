package com.example.latihanrestapi01;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("products")
    Call<ProductResponse> produkread();

    @GET("products/{id}")
    Call<ProductDetailResponse> produkreadget(@Path("id") int id);

    @POST("products")
    @FormUrlEncoded
    Call<ProductResponse> produkinsert(
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") String price,
            @Field("stock") int stock
    );

    @PUT("products/{id}")
    @FormUrlEncoded
    Call<ProductResponse> produkupdate(
            @Path("id") int id,
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") String price,
            @Field("stock") int stock
    );

    @DELETE("products/{id}")
    Call<ProductResponse> produkdelete(@Path("id") int id);
}
