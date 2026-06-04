package com.example.travelapp.activity;

import android.app.AlertDialog;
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
import com.example.travelapp.Travel;
import com.example.travelapp.api.ApiService;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TravelActivity extends AppCompatActivity {

    private EditText etTitle, etLocation, etContent;
    private Button btnAdd;
    private RecyclerView rvTravel;
    private List<Travel> travelList = new ArrayList<>();
    private TravelAdapter adapter;
    private ApiService apiService;
    private boolean hasShownHint = false;  // 提示标记，只显示一次

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_travel);

        etTitle = findViewById(R.id.et_title);
        etLocation = findViewById(R.id.et_location);
        etContent = findViewById(R.id.et_content);
        btnAdd = findViewById(R.id.btn_add);
        rvTravel = findViewById(R.id.rv_travel);

        rvTravel.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TravelAdapter(travelList);
        rvTravel.setAdapter(adapter);

        // 显示操作提示（只显示一次）
        if (!hasShownHint) {
            Toast.makeText(this, "💡 提示：单击列表项可编辑，长按可删除", Toast.LENGTH_LONG).show();
            hasShownHint = true;
        }

        // ⚠️ 改成你的电脑IP
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://172.20.10.4:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        loadTravels();

        btnAdd.setOnClickListener(v -> addTravel());
    }

    private void loadTravels() {
        apiService.getTravels().enqueue(new Callback<List<Travel>>() {
            @Override
            public void onResponse(Call<List<Travel>> call, Response<List<Travel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    travelList.clear();
                    travelList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    Toast.makeText(TravelActivity.this, "加载成功，共" + travelList.size() + "条", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(TravelActivity.this, "加载失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Travel>> call, Throwable t) {
                Toast.makeText(TravelActivity.this, "连接失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addTravel() {
        String title = etTitle.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        if (title.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "标题和地点不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        Travel travel = new Travel(title, location, content, null);
        apiService.createTravel(travel).enqueue(new Callback<Travel>() {
            @Override
            public void onResponse(Call<Travel> call, Response<Travel> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TravelActivity.this, "添加成功", Toast.LENGTH_SHORT).show();
                    etTitle.setText("");
                    etLocation.setText("");
                    etContent.setText("");
                    loadTravels();
                } else {
                    Toast.makeText(TravelActivity.this, "添加失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Travel> call, Throwable t) {
                Toast.makeText(TravelActivity.this, "添加失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 编辑旅行记录（点击编辑）
    private void editTravel(Travel travel, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_travel, null);
        builder.setView(view);

        EditText etEditTitle = view.findViewById(R.id.et_edit_title);
        EditText etEditLocation = view.findViewById(R.id.et_edit_location);
        EditText etEditContent = view.findViewById(R.id.et_edit_content);
        Button btnSave = view.findViewById(R.id.btn_save);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        etEditTitle.setText(travel.getTitle());
        etEditLocation.setText(travel.getLocation());
        etEditContent.setText(travel.getContent());

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String newTitle = etEditTitle.getText().toString().trim();
            String newLocation = etEditLocation.getText().toString().trim();
            String newContent = etEditContent.getText().toString().trim();

            if (newTitle.isEmpty()) {
                Toast.makeText(TravelActivity.this, "标题不能为空", Toast.LENGTH_SHORT).show();
                return;
            }

            travel.setTitle(newTitle);
            travel.setLocation(newLocation);
            travel.setContent(newContent);

            apiService.updateTravel(travel.getId(), travel).enqueue(new Callback<Travel>() {
                @Override
                public void onResponse(Call<Travel> call, Response<Travel> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(TravelActivity.this, "修改成功", Toast.LENGTH_SHORT).show();
                        loadTravels();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(TravelActivity.this, "修改失败: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Travel> call, Throwable t) {
                    Toast.makeText(TravelActivity.this, "修改失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void deleteTravel(Long id, int position) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除这条记录吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    apiService.deleteTravel(id).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(TravelActivity.this, "删除成功", Toast.LENGTH_SHORT).show();
                                travelList.remove(position);
                                adapter.notifyItemRemoved(position);
                            } else {
                                Toast.makeText(TravelActivity.this, "删除失败", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(TravelActivity.this, "删除失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // RecyclerView Adapter
    class TravelAdapter extends RecyclerView.Adapter<TravelAdapter.ViewHolder> {
        private List<Travel> list;

        TravelAdapter(List<Travel> list) {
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
            Travel travel = list.get(position);
            holder.tvTitle.setText(travel.getTitle() + " - " + travel.getLocation());
            holder.tvContent.setText(travel.getContent() != null ? travel.getContent() : "无心得");

            // 单击编辑
            holder.itemView.setOnClickListener(v -> editTravel(travel, position));

            // 长按删除（带提示）
            holder.itemView.setOnLongClickListener(v -> {
                Toast.makeText(TravelActivity.this, "🗑️ 长按删除：" + travel.getTitle(), Toast.LENGTH_SHORT).show();
                deleteTravel(travel.getId(), position);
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