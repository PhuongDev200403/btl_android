package com.example.app_sellbooks.Admin;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.app_sellbooks.Client.Books;
import com.example.app_sellbooks.Client.DetailActivity;
import com.example.app_sellbooks.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class BooksAdapter extends RecyclerView.Adapter<BooksAdapter.BookViewHolder> {
    private ArrayList<Books> ArrProduct;

    public BooksAdapter(ArrayList<Books> ArrProduct) {
        this.ArrProduct = ArrProduct;
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView imvBook;
        TextView tvNameBook, tvPrice, tvQuality, tvDescription;
        Button btnDelete, btnDetails;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imvBook = itemView.findViewById(R.id.imv_item);
            tvNameBook = itemView.findViewById(R.id.tv_item_name);
            tvPrice = itemView.findViewById(R.id.tv_item_price);
            tvQuality = itemView.findViewById(R.id.tv_item_quality);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnDelete = itemView.findViewById(R.id.button_delete);
            btnDetails = itemView.findViewById(R.id.button_details);
        }
    }

    @NonNull
    @Override
    public BooksAdapter.BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.items_books, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BooksAdapter.BookViewHolder holder, int position) {
        Books books = ArrProduct.get(position);
        Glide.with(holder.itemView.getContext())
                .load(books.getImageUrl()) // URL ảnh từ Firebase
                .placeholder(R.drawable.img) // ảnh tạm khi đang load
                .error(R.drawable.img) // ảnh lỗi nếu load thất bại
                .into(holder.imvBook);
        holder.tvNameBook.setText(books.getTitle());
        holder.tvPrice.setText("Giá bán: " + books.getPrice() + " VNĐ");
        holder.tvQuality.setText("Số lượng: " + books.getQuantity());
/*
        Chi tiết sp
*/
        holder.btnDetails.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(holder.itemView.getContext())
                    .inflate(R.layout.dialog_book_detail, null);

            EditText edtName = dialogView.findViewById(R.id.tvNameBook);
            EditText edtPrice = dialogView.findViewById(R.id.tvPrice);
            EditText edtQuantity = dialogView.findViewById(R.id.tvQuality);
            EditText editDes = dialogView.findViewById(R.id.tvDescription);
            ImageView imvBookDetail = dialogView.findViewById(R.id.imvBookEdt); // lấy đúng id

            // Gán dữ liệu ban đầu
            edtName.setText(books.getTitle());
            edtPrice.setText(String.valueOf(books.getPrice()));
            edtQuantity.setText(String.valueOf(books.getQuantity()));
            editDes.setText(books.getDescription());

            // Load ảnh từ URL Firebase bằng Glide
            Glide.with(holder.itemView.getContext())
                    .load(books.getImageUrl()) // URL ảnh từ Firebase
                    .placeholder(R.drawable.img) // ảnh mặc định khi đang tải
                    .error(R.drawable.img)       // ảnh hiển thị khi lỗi
                    .into(imvBookDetail);

            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Chỉnh sửa sách")
                    .setView(dialogView)
                    .setPositiveButton("Lưu", (dialog, which) -> {
                        String newName = edtName.getText().toString();
                        double newPrice = Double.parseDouble(edtPrice.getText().toString());
                        int newQuantity = Integer.parseInt(edtQuantity.getText().toString());
                        String newDes = editDes.getText().toString();

                        books.setTitle(newName);
                        books.setPrice(newPrice);
                        books.setQuantity(newQuantity);
                        books.setDescription(newDes);

                        notifyItemChanged(position);
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        holder.btnDelete.setOnClickListener(v -> {
            String keyToDelete = books.getBook_id(); // Use Book_id here for Firebase deletion

            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Xác nhận xoá")
                    .setMessage("Bạn có chắc chắn muốn xoá sách này?")
                    .setPositiveButton("Xoá", (dialog, which) -> {
                        DatabaseReference myRef = FirebaseDatabase.getInstance().getReference("products");
                        myRef.child(keyToDelete).removeValue()
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(holder.itemView.getContext(), "Đã xoá", Toast.LENGTH_SHORT).show();
                                    ArrProduct.remove(position);
                                    notifyItemRemoved(position);
                                    notifyItemRangeChanged(position, ArrProduct.size());
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(holder.itemView.getContext(), "Lỗi khi xoá", Toast.LENGTH_SHORT).show();
                                });
                    })
                    .setNegativeButton("Huỷ", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return ArrProduct.size();
    }

}
