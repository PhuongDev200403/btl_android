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

public class BooksAdapter extends RecyclerView.Adapter<BooksAdapter.BookViewHolder> {
    private List<Book> booksList;
    private static final int PICK_IMAGE_REQUEST = 1;

    public BooksAdapter(List<Book> booksList) {
        this.booksList = booksList;
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView imvBook;
        TextView tvNameBook, tvPrice, tvQuality;
        Button btnDelete, btnDetails;
        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imvBook = itemView.findViewById(R.id.imv_item);
            tvNameBook = itemView.findViewById(R.id.tv_item_name);
            tvPrice = itemView.findViewById(R.id.tv_item_price);
            tvQuality = itemView.findViewById(R.id.tv_item_quality);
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
        Book books = booksList.get(position);
        holder.imvBook.setImageResource(books.getBook_image());
        holder.tvNameBook.setText(books.getBook_Name());
        holder.tvPrice.setText("Giá bán: " + String.valueOf(books.getBook_Price()) + " VNĐ");
        holder.tvQuality.setText("Số lượng: " + String.valueOf(books.getBook_quantity()));

        holder.btnDetails.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(holder.itemView.getContext()).inflate(R.layout.dialog_book_detail, null);

            EditText edtName = dialogView.findViewById(R.id.tvNameBook);
            EditText edtPrice = dialogView.findViewById(R.id.tvPrice);
            EditText edtQuantity = dialogView.findViewById(R.id.tvQuality);
            ImageView imvBook = dialogView.findViewById(R.id.imvBookEdt);

            // Gán dữ liệu ban đầu
            edtName.setText(books.getBook_Name());
            edtPrice.setText(String.valueOf(books.getBook_Price()));
            edtQuantity.setText(String.valueOf(books.getBook_quantity()));
            imvBook.setImageResource(books.getBook_image());



            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Chỉnh sửa sách")
                    .setView(dialogView)
                    .setPositiveButton("Lưu", (dialog, which) -> {
                        String newName = edtName.getText().toString();
                        double newPrice = Double.parseDouble(edtPrice.getText().toString());
                        int newQuantity = Integer.parseInt(edtQuantity.getText().toString());

                        books.setBook_Name(newName);
                        books.setBook_Price(newPrice);
                        books.setBook_quantity(newQuantity);

                        notifyItemChanged(position);
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc muốn xóa sách: " + books.getBook_Name() + "?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        booksList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, booksList.size());
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return booksList.size();
    }


}
