package com.example.travelapp.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.travelapp.MainActivity;
import com.example.travelapp.R;
import com.example.travelapp.User;
import com.example.travelapp.api.ApiService;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        SharedPreferences prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
        if (prefs.getBoolean("isLogin", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }

        initViews();
        initRetrofit();

        btnLogin.setOnClickListener(v -> login());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
    }

    private void initRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://172.20.10.4:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);

        apiService.login(user).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> result = response.body();
                    Log.d("LoginActivity", "返回数据: " + result.toString());

                    // ✅ 适配后端 JWT 格式 {code, message, data}
                    if (result.containsKey("code")) {
                        // 处理 code 可能是 Integer 或 Double
                        int code = 0;
                        Object codeObj = result.get("code");
                        if (codeObj instanceof Integer) {
                            code = (Integer) codeObj;
                        } else if (codeObj instanceof Double) {
                            code = ((Double) codeObj).intValue();
                        }

                        if (code == 200) {
                            String token = (String) result.get("data");

                            SharedPreferences prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putBoolean("isLogin", true);
                            editor.putString("token", token);
                            editor.apply();

                            Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                            return;
                        } else {
                            String message = result.get("message") != null ? result.get("message").toString() : "登录失败";
                            Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    // 兼容旧格式
                    boolean success = false;
                    Object successObj = result.get("success");
                    if (successObj instanceof Boolean) {
                        success = (Boolean) successObj;
                    }

                    if (success) {
                        SharedPreferences prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putBoolean("isLogin", true);
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        String message = result.get("message") != null ? result.get("message").toString() : "登录失败";
                        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "请求失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "连接失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}