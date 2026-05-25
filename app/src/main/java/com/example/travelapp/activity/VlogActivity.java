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
import com.example.travelapp.Vlog;
import com.example.travelapp.api.ApiService;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class VlogActivity extends AppCompatActivity {

    private EditText etTitle, etDescription;
    private Button btnAdd;
    private RecyclerView rvVlog;
    private List<Vlog> vlogList = new ArrayList<>();
    private VlogAdapter adapter;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vlog);

        etTitle = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        btnAdd = findViewById(R.id.btn_add);
        rvVlog = findViewById(R.id.rv_vlog);

        rvVlog.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VlogAdapter(vlogList);
        rvVlog.setAdapter(adapter);

        // ⚠️ 改成你的电脑IP
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.200.159.72:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        loadVlogs();

        btnAdd.setOnClickListener(v -> addVlog());
    }

    private void loadVlogs() {
        apiService.getVlogs().enqueue(new Callback<List<Vlog>>() {
            @Override
            public void onResponse(Call<List<Vlog>> call, Response<List<Vlog>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    vlogList.clear();
                    vlogList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    Toast.makeText(VlogActivity.this, "加载成功，共" + vlogList.size() + "条", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(VlogActivity.this, "加载失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Vlog>> call, Throwable t) {
                Toast.makeText(VlogActivity.this, "连接失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addVlog() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "标题不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        Vlog vlog = new Vlog(title, null, description, null);
        apiService.createVlog(vlog).enqueue(new Callback<Vlog>() {
            @Override
            public void onResponse(Call<Vlog> call, Response<Vlog> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(VlogActivity.this, "发布成功", Toast.LENGTH_SHORT).show();
                    etTitle.setText("");
                    etDescription.setText("");
                    loadVlogs();  // 重新加载数据，实现同步
                } else {
                    Toast.makeText(VlogActivity.this, "发布失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Vlog> call, Throwable t) {
                Toast.makeText(VlogActivity.this, "发布失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void likeVlog(Long id, int position) {
        apiService.likeVlog(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(VlogActivity.this, "点赞成功", Toast.LENGTH_SHORT).show();
                    loadVlogs();  // 重新加载数据
                } else {
                    Toast.makeText(VlogActivity.this, "点赞失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(VlogActivity.this, "点赞失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteVlog(Long id, int position) {
        apiService.deleteVlog(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(VlogActivity.this, "删除成功", Toast.LENGTH_SHORT).show();
                    vlogList.remove(position);
                    adapter.notifyItemRemoved(position);
                } else {
                    Toast.makeText(VlogActivity.this, "删除失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(VlogActivity.this, "删除失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // RecyclerView Adapter
    class VlogAdapter extends RecyclerView.Adapter<VlogAdapter.ViewHolder> {
        private List<Vlog> list;

        VlogAdapter(List<Vlog> list) {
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
            Vlog vlog = list.get(position);
            holder.tvTitle.setText(vlog.getTitle());
            holder.tvContent.setText("❤️ " + vlog.getLikes() + " 赞 | " + (vlog.getDescription() != null ? vlog.getDescription() : ""));

            // 点击点赞
            holder.itemView.setOnClickListener(v -> likeVlog(vlog.getId(), position));

            // 长按删除
            holder.itemView.setOnLongClickListener(v -> {
                deleteVlog(vlog.getId(), position);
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