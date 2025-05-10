package com.example.app_sellbooks.Admin;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;

import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder>{
    private List<Account> usersList;
    private static final int PICK_IMAGE_REQUEST = 1;

    public UsersAdapter(List<Account> usersList) {
        this.usersList = (usersList != null) ? usersList : new java.util.ArrayList<>();
    }


    public static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView tvNameUser, tvEmail;
        Button btnDelete_User, btnDetails_User;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNameUser = itemView.findViewById(R.id.tv_item_name_user);
            tvEmail = itemView.findViewById(R.id.tv_item_email);

            btnDelete_User = itemView.findViewById(R.id.button_delete_user);
            btnDetails_User = itemView.findViewById(R.id.button_details_user);
        }
    }

    @NonNull
    @Override
    public UsersAdapter.UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.items_users, parent, false);
        return new UsersAdapter.UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UsersAdapter.UserViewHolder holder, int position) {
        Account users = usersList.get(position);
        holder.tvNameUser.setText(users.getName_User());
        holder.tvEmail.setText(users.getEmail());


        holder.btnDetails_User.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(holder.itemView.getContext()).inflate(R.layout.dialog_user_detail, null);

            EditText edtNameUser = dialogView.findViewById(R.id.tvNameUser);
            EditText edtEmail = dialogView.findViewById(R.id.tvEmail);
            EditText edtPhone = dialogView.findViewById(R.id.tvPhone);


            // Gán dữ liệu ban đầu
            edtNameUser.setText(users.getName_User());
            edtEmail.setText(users.getEmail());
            edtPhone.setText(String.valueOf(users.getPhone()));



            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Chỉnh sửa tài khoản")
                    .setView(dialogView)
                    .setPositiveButton("Lưu", (dialog, which) -> {
                        String newNameUser = edtNameUser.getText().toString();
                        String newEmail = edtEmail.getText().toString();
                        String newPhone = edtPhone.getText().toString();

                        users.setName_User(newNameUser);
                        users.setEmail(newEmail);
                        users.setPhone(newPhone);

                        notifyItemChanged(position);
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        holder.btnDelete_User.setOnClickListener(v -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc muốn xóa tài khoản: " + users.getName_User() + "?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        usersList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, usersList.size());
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }



    @Override
    public int getItemCount() {
        return usersList.size();
    }


}


