package com.example.app_sellbooks.Client;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.app_sellbooks.Client.Books;
import com.example.app_sellbooks.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class MyArrAdapter extends ArrayAdapter<Books> {
    Activity context;
    int Idlayout;
    ArrayList<Books> myListBook;


    public MyArrAdapter(Activity context, int idlayout, ArrayList<Books> myListBook) {
        super(context, idlayout, myListBook);
        this.context = context;
        this.Idlayout = idlayout;
        this.myListBook = myListBook;
    }

    static class ViewHolder {
        ImageView image_book;
        TextView txtBook_name, txtBook_price, txtBook_quanlity;
        Button btn_plus, btn_del_quanlity;
        CheckBox ck_box;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            LayoutInflater inflater = context.getLayoutInflater();
            convertView = inflater.inflate(Idlayout, null);
            holder = new ViewHolder();
            holder.image_book = convertView.findViewById(R.id.image_book);
            holder.txtBook_name = convertView.findViewById(R.id.txtBookName);
            holder.txtBook_price = convertView.findViewById(R.id.txtBook_price);
            holder.txtBook_quanlity = convertView.findViewById(R.id.detail_quanlity);
            holder.btn_plus = convertView.findViewById(R.id.btn_A_quantity);
            holder.btn_del_quanlity = convertView.findViewById(R.id.btn_D_quantity);
            holder.ck_box = convertView.findViewById(R.id.checkBox);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Books myBook = myListBook.get(position);

        Glide.with(context)
                .load(myBook.getImageUrl())
                .placeholder(R.drawable.book0)
                .error(R.drawable.book0)
                .into(holder.image_book);

        holder.txtBook_name.setText(myBook.getTitle());
        holder.txtBook_price.setText(String.format("%,.0f đ", myBook.getPrice()));
        holder.txtBook_quanlity.setText(String.valueOf(myBook.getQuantity()));

        holder.btn_plus.setOnClickListener(v -> {
            int quantity = myBook.getQuantity() + 1;
            myBook.setQuantity(quantity);
            holder.txtBook_quanlity.setText(String.valueOf(quantity));


            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseDatabase.getInstance().getReference("carts")
                    .child(userId)
                    .child("booklist")
                    .child(myBook.getBook_id())  // chính xác là ID của sách, ví dụ "book1"
                    .child("quantity")
                    .setValue(quantity);
            ((CartsActivity) context).updateTotal();

        });

        holder.btn_del_quanlity.setOnClickListener(v -> {
            int quantity = myBook.getQuantity();
            if (quantity > 1 ) {
                quantity--;
                myBook.setQuantity(quantity);
                holder.txtBook_quanlity.setText(String.valueOf(quantity));


                String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                FirebaseDatabase.getInstance().getReference("carts")
                        .child(userId)
                        .child("booklist")
                        .child(myBook.getBook_id())  // chính xác là ID của sách, ví dụ "book1"
                        .child("quantity")
                        .setValue(quantity);

            }
            ((CartsActivity) context).updateTotal();
        });

        holder.ck_box.setChecked(myBook.isCheck());

        holder.ck_box.setOnCheckedChangeListener((buttonView, isChecked) -> {
            myBook.setCheck(isChecked);
            ((CartsActivity) context).updateTotal(); // Gọi từ adapter về activity
        });



        return convertView;
    }
}
