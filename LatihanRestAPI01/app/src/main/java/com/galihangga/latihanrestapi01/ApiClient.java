package com.galihangga.latihanrestapi01;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
//    private static final String BASE_URL = BuildConfig.API_BASE_URL; dipakai di branch `dev`
    private static final String BASE_URL = "http://172.16.56.121/web-laravel/restapi/public/";
    public static Retrofit retrofit = null;

    // Token Sanctum hasil login. Dipakai untuk rute yang butuh auth:sanctum.
    private static String authToken = null;

    public static void setAuthToken(String token) {
        authToken = token;
    }

    public static String getAuthToken() {
        return authToken;
    }

    public static ApiService getAuthService() {
        if (retrofit == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .addInterceptor(chain -> {
                        okhttp3.Request.Builder builder = chain.request().newBuilder()
                                // Wajib: middleware api.key di Laravel memeriksa header X-API-KEY.
                                .header("X-API-KEY", BuildConfig.API_KEY)
                                .header("Accept", "application/json")
                                .header("X-Client-App", "AndroidApp");   // tambahan: asal request. Yang di ApiService dihapus
                        if (authToken != null && !authToken.isEmpty()) {
                            builder.header("Authorization", "Bearer " + authToken);
                        }
                        return chain.proceed(builder.build());
                    })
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
