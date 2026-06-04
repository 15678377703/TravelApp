package com.example.travelapp.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.travelapp.R;
import com.example.travelapp.Music;
import com.example.travelapp.api.ApiService;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MusicActivity extends AppCompatActivity {

    private EditText etTitle, etArtist, etAlbum, etUrl;
    private Button btnAdd;
    private RecyclerView rvMusic;
    private List<Music> musicList = new ArrayList<>();
    private MusicAdapter adapter;
    private ApiService apiService;
    private boolean hasShownHint = false;  // 提示标记，只显示一次

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music);

        etTitle = findViewById(R.id.et_title);
        etArtist = findViewById(R.id.et_artist);
        etAlbum = findViewById(R.id.et_album);
        etUrl = findViewById(R.id.et_url);
        btnAdd = findViewById(R.id.btn_add);
        rvMusic = findViewById(R.id.rv_music);

        rvMusic.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MusicAdapter(musicList);
        rvMusic.setAdapter(adapter);

        // 显示操作提示（只显示一次）
        if (!hasShownHint) {
            Toast.makeText(this, "💡 提示：单击列表项可编辑，长按可删除 | 点击播放按钮跳转听歌", Toast.LENGTH_LONG).show();
            hasShownHint = true;
        }

        // ⚠️ 改成你的电脑IP
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://172.20.10.4:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        loadMusic();

        btnAdd.setOnClickListener(v -> addMusic());
    }

    private void loadMusic() {
        apiService.getMusics().enqueue(new Callback<List<Music>>() {
            @Override
            public void onResponse(Call<List<Music>> call, Response<List<Music>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    musicList.clear();
                    musicList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    Toast.makeText(MusicActivity.this, "加载成功，共" + musicList.size() + "条", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MusicActivity.this, "加载失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Music>> call, Throwable t) {
                Toast.makeText(MusicActivity.this, "连接失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addMusic() {
        String title = etTitle.getText().toString().trim();
        String artist = etArtist.getText().toString().trim();
        String album = etAlbum.getText().toString().trim();
        String url = etUrl.getText().toString().trim();

        if (title.isEmpty() || artist.isEmpty()) {
            Toast.makeText(this, "歌名和歌手不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        Music music = new Music(title, artist, album, url, null);
        apiService.createMusic(music).enqueue(new Callback<Music>() {
            @Override
            public void onResponse(Call<Music> call, Response<Music> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MusicActivity.this, "添加成功", Toast.LENGTH_SHORT).show();
                    etTitle.setText("");
                    etArtist.setText("");
                    etAlbum.setText("");
                    etUrl.setText("");
                    loadMusic();
                } else {
                    Toast.makeText(MusicActivity.this, "添加失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Music> call, Throwable t) {
                Toast.makeText(MusicActivity.this, "添加失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 打开音乐链接
    private void openMusicUrl(String url) {
        if (url == null || url.isEmpty()) {
            Toast.makeText(this, "暂无音乐链接", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "无法打开链接", Toast.LENGTH_SHORT).show();
        }
    }

    // 编辑音乐
    private void editMusic(Music music, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_music, null);
        builder.setView(view);

        EditText etEditTitle = view.findViewById(R.id.et_edit_title);
        EditText etEditArtist = view.findViewById(R.id.et_edit_artist);
        EditText etEditAlbum = view.findViewById(R.id.et_edit_album);
        EditText etEditUrl = view.findViewById(R.id.et_edit_url);
        Button btnSave = view.findViewById(R.id.btn_save);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        etEditTitle.setText(music.getTitle());
        etEditArtist.setText(music.getArtist());
        etEditAlbum.setText(music.getAlbum());
        etEditUrl.setText(music.getUrl());

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String newTitle = etEditTitle.getText().toString().trim();
            String newArtist = etEditArtist.getText().toString().trim();
            String newAlbum = etEditAlbum.getText().toString().trim();
            String newUrl = etEditUrl.getText().toString().trim();

            if (newTitle.isEmpty()) {
                Toast.makeText(MusicActivity.this, "歌名不能为空", Toast.LENGTH_SHORT).show();
                return;
            }

            music.setTitle(newTitle);
            music.setArtist(newArtist);
            music.setAlbum(newAlbum);
            music.setUrl(newUrl);

            apiService.updateMusic(music.getId(), music).enqueue(new Callback<Music>() {
                @Override
                public void onResponse(Call<Music> call, Response<Music> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(MusicActivity.this, "修改成功", Toast.LENGTH_SHORT).show();
                        loadMusic();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(MusicActivity.this, "修改失败: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Music> call, Throwable t) {
                    Toast.makeText(MusicActivity.this, "修改失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void deleteMusic(Long id, int position) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除这首音乐吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    apiService.deleteMusic(id).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(MusicActivity.this, "删除成功", Toast.LENGTH_SHORT).show();
                                musicList.remove(position);
                                adapter.notifyItemRemoved(position);
                            } else {
                                Toast.makeText(MusicActivity.this, "删除失败", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(MusicActivity.this, "删除失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // RecyclerView Adapter
    class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.ViewHolder> {
        private List<Music> list;

        MusicAdapter(List<Music> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_music, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Music music = list.get(position);
            holder.tvTitle.setText(music.getTitle());
            holder.tvArtist.setText(music.getArtist());
            holder.tvAlbum.setText(music.getAlbum() != null ? music.getAlbum() : "无专辑");

            // 播放按钮：跳转浏览器打开音乐链接
            holder.btnPlay.setOnClickListener(v -> openMusicUrl(music.getUrl()));

            // 单击编辑
            holder.itemView.setOnClickListener(v -> editMusic(music, position));

            // 长按删除（带提示）
            holder.itemView.setOnLongClickListener(v -> {
                Toast.makeText(MusicActivity.this, "🗑️ 长按删除：" + music.getTitle(), Toast.LENGTH_SHORT).show();
                deleteMusic(music.getId(), position);
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvArtist, tvAlbum;
            Button btnPlay;

            ViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_title);
                tvArtist = itemView.findViewById(R.id.tv_artist);
                tvAlbum = itemView.findViewById(R.id.tv_album);
                btnPlay = itemView.findViewById(R.id.btn_play);
            }
        }
    }
}