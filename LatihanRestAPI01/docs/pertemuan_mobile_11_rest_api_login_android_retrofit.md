# Implementasi Login REST API di Android Menggunakan Retrofit (Java)

Untuk mengakses REST API saat proses login di Android menggunakan **Retrofit** dengan bahasa **Java**, alurnya adalah:
1. Mengirim kredensial (`email` dan `password`) lewat request `POST`.
2. Menerima respons JSON (biasanya berisi `token` atau data `user`).
3. Menyimpannya untuk kebutuhan sesi berikutnya.

---

## 1. Permission & Dependency

Tambahkan izin internet di `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

Tambahkan dependensi Retrofit, converter JSON (Gson), dan logging interceptor di `app/build.gradle.kts` (atau `app/build.gradle`):

```kotlin
dependencies {
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.squareup.okhttp3:logging-interceptor:5.5.1")
}
```

---

## 2. Model / POJO Request & Response

Sesuaikan nama field dengan struktur JSON yang diminta dan dikembalikan oleh API kamu.

### `LoginRequest.java`

```java
public class LoginRequest {
    private String email;
    private String password;

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
```

### `UserData.java`

```java
public class UserData {
    private int id;
    private String name;
    private String email;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
```

### `LoginResponse.java`

```java
public class LoginResponse {
    private boolean success;
    private String message;
    private String token;
    private UserData user;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public UserData getUser() {
        return user;
    }
}
```

---

## 3. API Interface & Retrofit Client

Buat interface endpoint login dan singleton `ApiClient`. Pastikan `BASE_URL` diakhiri tanda `/`.

### `AuthApiService.java`

```java
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApiService {
    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);
}
```

### `ApiClient.java`

```java
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "https://api.contoh-domain.com/";
    private static Retrofit retrofit = null;

    public static AuthApiService getAuthService() {
        if (retrofit == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(AuthApiService.class);
    }
}
```

---

## 4. Memanggil Endpoint Login dari Activity (Java)

Di Java, gunakan `Call.enqueue(...)` agar request berjalan secara *asynchronous* di *background thread* dan callback-nya kembali ke *UI thread*.

### `LoginActivity.java`

```java
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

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
                                LoginActivity.this,
                                "Login berhasil: " + userName,
                                Toast.LENGTH_SHORT
                        ).show();
                        // Pindah ke MainActivity
                    } else {
                        String msg = (body.getMessage() != null) ? body.getMessage() : "Token tidak ditemukan";
                        Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(
                            LoginActivity.this,
                            "Login gagal (Kode: " + response.code() + ")",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                Toast.makeText(
                        LoginActivity.this,
                        "Kesalahan jaringan: " + t.getLocalizedMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void saveAuthToken(String token) {
        SharedPreferences prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE);
        prefs.edit().putString("auth_token", token).apply();
    }
}
```

---

## Catatan Praktis

* **Jika API memakai `form-urlencoded` (`application/x-www-form-urlencoded`):**
  Ganti `@Body LoginRequest` menjadi `@FormUrlEncoded` dan `@Field("email") String email, @Field("password") String password`.
* **Jika API memakai URL atau field berbeda:**
  Cukup ubah path di `@POST(...)` dan sesuaikan nama variabel di `LoginRequest` serta `LoginResponse` (atau gunakan `@SerializedName("nama_field_json")` dari Gson).
* **Request setelah login:**
  Gunakan `Interceptor` pada `OkHttpClient` untuk menyisipkan header `Authorization: Bearer <token>` secara otomatis pada endpoint yang membutuhkan autentikasi.