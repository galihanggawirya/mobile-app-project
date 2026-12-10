package com.example.latihanrestapi01;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity2 extends AppCompatActivity {
    private static final String TAG = "ProdukRead";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String token = getSharedPreferences("auth_prefs", MODE_PRIVATE)
                .getString("auth_token", "");
        Log.d(TAG, "Token terlogin: " + (token.isEmpty() ? "(kosong)" : token));

        fetchProduk();
    }

    private void fetchProduk() {
        TextView tvLog = findViewById(R.id.tvLog);
        Call<ProductResponse> call = ApiClient.getAuthService(this).produkread();
        call.enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ProductResponse body = response.body();
                    Log.d(TAG, "HTTP " + response.code());
                    Log.d(TAG, "success: " + body.getSuccess() + ", message: " + body.getMessage());
                    Gson gson = new GsonBuilder().setPrettyPrinting().create();
                    String formattedJson = gson.toJson(response.body());

                    tvLog.setText(formattedJson);


                    List<Datum> list = body.getData();
                    if (list == null || list.isEmpty()) {
                        Log.d(TAG, "Data kosong");
                        return;
                    }

                    Log.d(TAG, "Jumlah data: " + list.size());
                    for (Datum d : list) {
                        Log.d(TAG, d.getName() + " | " + d.getCategory()
                                + " | " + d.getPrice() + " | stock: " + d.getStock());
                    }
                } else {
                    Log.e(TAG, "Gagal: HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                Log.e(TAG, "Request gagal: " + t.getMessage(), t);
            }
        });
    }
}
