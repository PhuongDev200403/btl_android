package com.example.app_sellbooks.Client;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.app_sellbooks.R;

import java.util.ArrayList;

public class MyArrAdapter extends ArrayAdapter<Books> {
    Activity context;
    int Idlayout;
    ArrayList<Books> myListBook;

    public MyArrAdapter( Activity context, int idlayout, ArrayList<Books> myListBook) {
        super(context, idlayout,myListBook);
        this.context = context;
        Idlayout = idlayout;
        this.myListBook = myListBook;
    }
//    hiển thị data

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        /*Tạo để chứa layout*/
        LayoutInflater myflacter = context.getLayoutInflater();
        /*đưa idlayout lên tạo view*/
        convertView = myflacter.inflate(Idlayout,null);
        /*Lấy 1 phần tử trong mảng*/
        Books myBook=myListBook.get(position);
        /*Lấy và hiển thị ảnh*/
        ImageView image_book = convertView.findViewById(R.id.image_book);
        image_book.setImageResource(myBook.getBook_image());
        /*Lấy hiển thị các dữ liệu khác*/
        TextView txtBook_name = convertView.findViewById(R.id.txtBookName);
        txtBook_name.setText(myBook.getBook_Name());
        TextView txtBook_price = convertView.findViewById(R.id.txtBook_price);
        txtBook_price.setText(String.format("%,.0f đ", myBook.getBook_Price()));
        TextView txtBook_quanlity = convertView.findViewById(R.id.txtBook_quanlity);
        txtBook_quanlity.setText(String.valueOf(myBook.getBook_quantity()));
        return  convertView;
    }
}