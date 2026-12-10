package com.galihangga.latihanrestapi01;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Token dari sesi sebelumnya: pasang agar request berikutnya terautentikasi.
        ApiClient.setAuthToken(readAuthToken());

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            performLogin(email, password);
        });

    }
    private void performLogin(String email, String password) {
        btnLogin.setEnabled(false);

        LoginRequest request = new LoginRequest(email, password);
        Call<LoginResponse> call = ApiClient.getAuthService().login(request);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse body = response.body();
                    String token = body.getToken();

                    if (token != null && !token.isEmpty()) {
                        saveAuthToken(token);
                        String userName = (body.getUser() != null) ? body.getUser().getName() : "";
                        Toast.makeText(
                                MainActivity.this,
                                "Login berhasil: " + userName + "\nToken: " + token,
                                Toast.LENGTH_LONG
                        ).show();
                        // Pindah ke MainActivity
                    } else {
                        Toast.makeText(MainActivity.this, "Token tidak ditemukan", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(
                            MainActivity.this,
                            parseErrorMessage(response),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                Toast.makeText(
                        MainActivity.this,
                        "Kesalahan jaringan: " + t.getLocalizedMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private String parseErrorMessage(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                JSONObject json = new JSONObject(response.errorBody().string());
                if (json.has("message")) {
                    return json.getString("message");
                }
            }
        } catch (Exception ignored) {
            // Body bukan JSON, pakai pesan default di bawah.
        }
        return "Login gagal (Kode: " + response.code() + ")";
    }

    private void saveAuthToken(String token) {
        ApiClient.setAuthToken(token);
        SharedPreferences prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE);
        prefs.edit().putString("auth_token", token).apply();
    }

    private String readAuthToken() {
        SharedPreferences prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE);
        return prefs.getString("auth_token", null);
    }
}