package com.example.travelapp.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.travelapp.R;
import com.example.travelapp.Vlog;
import com.example.travelapp.Comment;
import com.example.travelapp.api.ApiService;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class VlogActivity extends AppCompatActivity {

    private EditText etTitle, etVideoUrl, etDescription;
    private Button btnAdd;
    private RecyclerView rvVlog;
    private List<Vlog> vlogList = new ArrayList<>();
    private VlogAdapter adapter;
    private ApiService apiService;
    private boolean hasShownHint = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vlog);

        etTitle = findViewById(R.id.et_title);
        etVideoUrl = findViewById(R.id.et_video_url);
        etDescription = findViewById(R.id.et_description);
        btnAdd = findViewById(R.id.btn_add);
        rvVlog = findViewById(R.id.rv_vlog);

        rvVlog.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VlogAdapter(vlogList);
        rvVlog.setAdapter(adapter);

        if (!hasShownHint) {
            Toast.makeText(this, "💡 提示：单击列表项可编辑，长按可删除 | 点击播放按钮跳转观看", Toast.LENGTH_LONG).show();
            hasShownHint = true;
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://172.20.10.4:8080/")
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
        String videoUrl = etVideoUrl.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "标题不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        Vlog vlog = new Vlog(title, videoUrl, description, null);
        apiService.createVlog(vlog).enqueue(new Callback<Vlog>() {
            @Override
            public void onResponse(Call<Vlog> call, Response<Vlog> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(VlogActivity.this, "发布成功", Toast.LENGTH_SHORT).show();
                    etTitle.setText("");
                    etVideoUrl.setText("");
                    etDescription.setText("");
                    loadVlogs();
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

    // 打开视频链接（跳转浏览器）
    private void openVideoUrl(String url) {
        if (url == null || url.isEmpty()) {
            Toast.makeText(this, "暂无视频链接", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "无法打开链接：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // 编辑Vlog
    private void editVlog(Vlog vlog, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_vlog, null);
        builder.setView(view);

        EditText etEditTitle = view.findViewById(R.id.et_edit_title);
        EditText etEditVideoUrl = view.findViewById(R.id.et_edit_video_url);
        EditText etEditDescription = view.findViewById(R.id.et_edit_description);
        Button btnSave = view.findViewById(R.id.btn_save);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        etEditTitle.setText(vlog.getTitle());
        etEditVideoUrl.setText(vlog.getVideoUrl());
        etEditDescription.setText(vlog.getDescription());

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String newTitle = etEditTitle.getText().toString().trim();
            if (newTitle.isEmpty()) {
                Toast.makeText(VlogActivity.this, "标题不能为空", Toast.LENGTH_SHORT).show();
                return;
            }

            vlog.setTitle(newTitle);
            vlog.setVideoUrl(etEditVideoUrl.getText().toString().trim());
            vlog.setDescription(etEditDescription.getText().toString().trim());

            apiService.updateVlog(vlog.getId(), vlog).enqueue(new Callback<Vlog>() {
                @Override
                public void onResponse(Call<Vlog> call, Response<Vlog> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(VlogActivity.this, "修改成功", Toast.LENGTH_SHORT).show();
                        loadVlogs();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(VlogActivity.this, "修改失败: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Vlog> call, Throwable t) {
                    Toast.makeText(VlogActivity.this, "修改失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    // 点赞
    private void likeVlog(Long id) {
        apiService.likeVlog(id).enqueue(new Callback<Vlog>() {
            @Override
            public void onResponse(Call<Vlog> call, Response<Vlog> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(VlogActivity.this, "操作成功", Toast.LENGTH_SHORT).show();
                    loadVlogs();
                } else {
                    Toast.makeText(VlogActivity.this, "操作失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Vlog> call, Throwable t) {
                Toast.makeText(VlogActivity.this, "操作失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 收藏
    private void collectVlog(Long id) {
        apiService.collectVlog(id).enqueue(new Callback<Vlog>() {
            @Override
            public void onResponse(Call<Vlog> call, Response<Vlog> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(VlogActivity.this, "操作成功", Toast.LENGTH_SHORT).show();
                    loadVlogs();
                } else {
                    Toast.makeText(VlogActivity.this, "操作失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Vlog> call, Throwable t) {
                Toast.makeText(VlogActivity.this, "操作失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 删除Vlog
    private void deleteVlog(Long id, int position) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除这条Vlog吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    apiService.deleteVlog(id).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                vlogList.remove(position);
                                adapter.notifyItemRemoved(position);
                                Toast.makeText(VlogActivity.this, "删除成功", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(VlogActivity.this, "删除失败: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(VlogActivity.this, "删除失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 加载评论
    private void loadComments(Long vlogId, RecyclerView rvComments) {
        apiService.getComments(vlogId).enqueue(new Callback<List<Comment>>() {
            @Override
            public void onResponse(Call<List<Comment>> call, Response<List<Comment>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Comment> comments = response.body();
                    if (comments.isEmpty()) {
                        Toast.makeText(VlogActivity.this, "暂无评论", Toast.LENGTH_SHORT).show();
                    }
                    CommentAdapter commentAdapter = new CommentAdapter(comments);
                    rvComments.setLayoutManager(new LinearLayoutManager(VlogActivity.this));
                    rvComments.setAdapter(commentAdapter);
                } else {
                    Toast.makeText(VlogActivity.this, "加载评论失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Comment>> call, Throwable t) {
                Toast.makeText(VlogActivity.this, "加载评论失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 添加评论
    private void addComment(Long vlogId, String content, RecyclerView rvComments) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setUserName("匿名用户");
        apiService.addComment(vlogId, comment).enqueue(new Callback<Comment>() {
            @Override
            public void onResponse(Call<Comment> call, Response<Comment> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(VlogActivity.this, "评论成功", Toast.LENGTH_SHORT).show();
                    loadComments(vlogId, rvComments);
                } else {
                    Toast.makeText(VlogActivity.this, "评论失败: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Comment> call, Throwable t) {
                Toast.makeText(VlogActivity.this, "评论失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==================== VlogAdapter ====================
    class VlogAdapter extends RecyclerView.Adapter<VlogAdapter.ViewHolder> {
        private List<Vlog> list;

        VlogAdapter(List<Vlog> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_vlog, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Vlog vlog = list.get(position);
            holder.tvTitle.setText(vlog.getTitle());
            holder.tvDescription.setText(vlog.getDescription() != null ? vlog.getDescription() : "");
            holder.tvLikes.setText(String.valueOf(vlog.getLikes()));
            holder.tvCollects.setText(String.valueOf(vlog.getCollects()));

            holder.btnPlay.setOnClickListener(v -> openVideoUrl(vlog.getVideoUrl()));
            holder.btnLike.setOnClickListener(v -> likeVlog(vlog.getId()));
            holder.btnCollect.setOnClickListener(v -> collectVlog(vlog.getId()));

            holder.btnComment.setOnClickListener(v -> {
                if (holder.commentSection.getVisibility() == View.GONE) {
                    holder.commentSection.setVisibility(View.VISIBLE);
                    loadComments(vlog.getId(), holder.rvComments);
                } else {
                    holder.commentSection.setVisibility(View.GONE);
                }
            });

            holder.btnSendComment.setOnClickListener(v -> {
                String content = holder.etComment.getText().toString().trim();
                if (!content.isEmpty()) {
                    addComment(vlog.getId(), content, holder.rvComments);
                    holder.etComment.setText("");
                } else {
                    Toast.makeText(VlogActivity.this, "请输入评论内容", Toast.LENGTH_SHORT).show();
                }
            });

            holder.itemView.setOnLongClickListener(v -> {
                deleteVlog(vlog.getId(), position);
                return true;
            });

            holder.itemView.setOnClickListener(v -> editVlog(vlog, position));
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDescription, tvLikes, tvCollects;
            Button btnPlay, btnLike, btnCollect, btnComment, btnSendComment;
            LinearLayout commentSection;
            EditText etComment;
            RecyclerView rvComments;

            ViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_title);
                tvDescription = itemView.findViewById(R.id.tv_description);
                tvLikes = itemView.findViewById(R.id.tv_likes);
                tvCollects = itemView.findViewById(R.id.tv_collects);
                btnPlay = itemView.findViewById(R.id.btn_play);
                btnLike = itemView.findViewById(R.id.btn_like);
                btnCollect = itemView.findViewById(R.id.btn_collect);
                btnComment = itemView.findViewById(R.id.btn_comment);
                btnSendComment = itemView.findViewById(R.id.btn_send_comment);
                commentSection = itemView.findViewById(R.id.comment_section);
                etComment = itemView.findViewById(R.id.et_comment);
                rvComments = itemView.findViewById(R.id.rv_comments);
            }
        }
    }

    // ==================== CommentAdapter ====================
    class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {
        private List<Comment> comments;

        CommentAdapter(List<Comment> comments) {
            this.comments = comments;
        }

        @NonNull
        @Override
        public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new CommentViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
            Comment comment = comments.get(position);
            String userName = comment.getUserName() != null ? comment.getUserName() : "匿名用户";
            String content = comment.getContent() != null ? comment.getContent() : "";
            holder.tvComment.setText(userName + ": " + content);
        }

        @Override
        public int getItemCount() {
            return comments.size();
        }

        class CommentViewHolder extends RecyclerView.ViewHolder {
            TextView tvComment;
            CommentViewHolder(View itemView) {
                super(itemView);
                tvComment = itemView.findViewById(android.R.id.text1);
            }
        }
    }
}