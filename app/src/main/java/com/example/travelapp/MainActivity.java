package com.example.travelapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.travelapp.activity.TravelActivity;
import com.example.travelapp.activity.MusicActivity;
import com.example.travelapp.activity.VlogActivity;
import com.example.travelapp.activity.LoginActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvWelcome;
    private Button btnTravel, btnMusic, btnVlog, btnLogout;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 检查登录状态
        prefs = getSharedPreferences("user", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("isLogin", false)) {
            // 未登录，跳转到登录页
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        initViews();

        // 显示欢迎信息
        String nickname = prefs.getString("nickname", "");
        String username = prefs.getString("username", "");
        if (!nickname.isEmpty()) {
            tvWelcome.setText("欢迎回来，" + nickname);
        } else if (!username.isEmpty()) {
            tvWelcome.setText("欢迎回来，" + username);
        } else {
            tvWelcome.setText("欢迎回来");
        }

        // 设置点击事件
        btnTravel.setOnClickListener(v -> startActivity(new Intent(this, TravelActivity.class)));
        btnMusic.setOnClickListener(v -> startActivity(new Intent(this, MusicActivity.class)));
        btnVlog.setOnClickListener(v -> startActivity(new Intent(this, VlogActivity.class)));

        // 退出登录
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tv_welcome);
        btnTravel = findViewById(R.id.btn_travel);
        btnMusic = findViewById(R.id.btn_music);
        btnVlog = findViewById(R.id.btn_vlog);
        btnLogout = findViewById(R.id.btn_logout);
    }

    // 显示退出登录确认对话框
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("退出登录")
                .setMessage("确定要退出登录吗？")
                .setPositiveButton("确定", (dialog, which) -> logout())
                .setNegativeButton("取消", null)
                .show();
    }

    // 退出登录
    private void logout() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "已退出登录", Toast.LENGTH_SHORT).show();

        // 跳转到登录页
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}