package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    private List<Todo> list;
    private Context context;

    public TodoAdapter(List<Todo> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Todo todo = list.get(position);
        holder.title.setText(todo.getTitle());

        holder.itemView.setOnClickListener(v -> {
            showEditDialog(todo, position);
        });

        holder.btnDelete.setOnClickListener(v -> {
            showDeleteConfirmationDialog(todo, position);
        });
    }

    private void showEditDialog(Todo todo, int position) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(context);
        dialog.setTitle("Edit Tugas");

        final EditText input = new EditText(context);
        input.setText(todo.getTitle());
        dialog.setView(input);

        dialog.setPositiveButton("Update", (d, w) -> {
            String newTitle = input.getText().toString().trim();

            if (newTitle.isEmpty()) {
                Toast.makeText(context, "Judul tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiClient.getService().updateTodo(todo.getId(), newTitle)
                    .enqueue(new Callback<BasicResponse>() {
                        @Override
                        public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                            if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                                todo.setTitle(newTitle);
                                notifyItemChanged(position);
                                Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, "Gagal memperbarui tugas", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<BasicResponse> call, Throwable t) {
                            Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.setNegativeButton("Batal", null);
        dialog.show();
    }

    private void showDeleteConfirmationDialog(Todo todo, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Konfirmasi Hapus");
        builder.setMessage("Apakah Anda yakin ingin menghapus tugas '" + todo.getTitle() + "'?");

        builder.setPositiveButton("Ya", (dialog, which) -> {
            ApiClient.getService().deleteTodo(todo.getId())
                    .enqueue(new Callback<BasicResponse>() {
                        @Override
                        public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                            if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                                list.remove(position);
                                notifyItemRemoved(position);
                                notifyItemRangeChanged(position, list.size());
                                Toast.makeText(context, "Tugas dihapus", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, "Gagal menghapus tugas", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<BasicResponse> call, Throwable t) {
                            Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        builder.setNegativeButton("Batal", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}