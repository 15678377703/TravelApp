package com.example.travelapp.activity;

import android.os.Bundle;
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

        // ⚠️ 改成你的电脑IP
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.200.159.72:8080/")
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
                    loadMusic();  // 重新加载数据，实现同步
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

    private void deleteMusic(Long id, int position) {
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
            View view = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Music music = list.get(position);
            holder.tvTitle.setText(music.getTitle() + " - " + music.getArtist());
            holder.tvContent.setText(music.getAlbum() != null ? music.getAlbum() : "无专辑");

            // 长按删除
            holder.itemView.setOnLongClickListener(v -> {
                deleteMusic(music.getId(), position);
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvContent;
            ViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(android.R.id.text1);
                tvContent = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}