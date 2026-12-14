package com.galihangga.latihanrestapi01;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/logout")
    Call<LoginResponse> logout();

    @GET("api/products")
    Call<ProductResponse> produkread(@Query("category") String category);

    @GET("api/products/{id}")
    Call<ProductDetailResponse> produkreadget(@Path("id") int id);

    @POST("api/products")
    @FormUrlEncoded
    Call<ProductDetailResponse> produkinsert(
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") String price,
            @Field("stock") int stock
    );

    @PUT("api/products/{id}")
    @FormUrlEncoded
    Call<ProductDetailResponse> produkupdate(
            @Path("id") int id,
            @Field("name") String name,
            @Field("category") String category,
            @Field("price") String price,
            @Field("stock") int stock
    );

    @DELETE("api/products/{id}")
    Call<Void> produkdelete(@Path("id") int id);
}
