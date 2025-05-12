package com.example.app_sellbooks.Client;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.app_sellbooks.R;

import java.util.ArrayList;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {
    private Context context;
    private ArrayList<Books> bookList;

    public PaymentAdapter(Context context, ArrayList<Books> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name, quantity, price;

        public ViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.item_image);
            name = itemView.findViewById(R.id.item_name);
            quantity = itemView.findViewById(R.id.item_quantity);
            price = itemView.findViewById(R.id.item_price);
        }
    }

    @NonNull
    @Override
    public PaymentAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentAdapter.ViewHolder holder, int position) {
        Books book = bookList.get(position);
        holder.name.setText(book.getTitle());
        holder.quantity.setText("Số lượng: " + book.getQuantity());
        holder.price.setText("Giá: " + book.getPrice() + " đ");
        Glide.with(context).load(book.getImageUrl()).into(holder.img);
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }
}
