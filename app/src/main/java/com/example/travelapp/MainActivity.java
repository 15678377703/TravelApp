package com.example.travelapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.travelapp.activity.TravelActivity;
import com.example.travelapp.activity.MusicActivity;
import com.example.travelapp.activity.VlogActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 添加这三行代码
        Button btnTravel = findViewById(R.id.btn_travel);
        Button btnMusic = findViewById(R.id.btn_music);
        Button btnVlog = findViewById(R.id.btn_vlog);

        // 添加点击事件
        btnTravel.setOnClickListener(v -> startActivity(new Intent(this, TravelActivity.class)));
        btnMusic.setOnClickListener(v -> startActivity(new Intent(this, MusicActivity.class)));
        btnVlog.setOnClickListener(v -> startActivity(new Intent(this, VlogActivity.class)));
    }
}