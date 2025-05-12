package com.example.app_sellbooks.Client;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.app_sellbooks.R;

import java.util.List;

public class BookOrderAdapter extends RecyclerView.Adapter<BookOrderAdapter.ViewHolder> {
    private List<Books> list;
    private Context context;

    public BookOrderAdapter(List<Books> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Books book = list.get(position);
        holder.txtTitle.setText(book.getTitle());
        holder.txtQuantity.setText("SL: " + book.getQuantity());
        holder.txtPrice.setText("Giá: " + book.getPrice() + "đ");

        Glide.with(context).load(book.getImageUrl()).into(holder.imgBook);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBook;
        TextView txtTitle, txtQuantity, txtPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBook = itemView.findViewById(R.id.imgBookOrder);
            txtTitle = itemView.findViewById(R.id.txtTitleBook);
            txtQuantity = itemView.findViewById(R.id.txtQuantityBook);
            txtPrice = itemView.findViewById(R.id.txtPriceBook);
        }
    }
}
