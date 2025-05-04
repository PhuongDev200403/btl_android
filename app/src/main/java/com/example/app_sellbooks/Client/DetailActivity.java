package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app_sellbooks.R;

public class DetailActivity extends AppCompatActivity {

    ImageView detail_image;
    TextView name,price,quantity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        MyMap();
        Intent intent = getIntent();
        int image = intent.getIntExtra("image",R.drawable.book0);
        String name_detail = intent.getStringExtra("name");
        Double price_detail = intent.getDoubleExtra("price",0.0);
        int quantity_detail = intent.getIntExtra("quantity",0);
        detail_image.setImageResource(image);
        name.setText(name_detail);
        price.setText(price_detail+"đ");
        quantity.setText(String.valueOf(quantity_detail));

    }
    public  void MyMap(){
        detail_image = findViewById(R.id.detail_image);
        name = findViewById(R.id.detail_name);
        price = findViewById(R.id.detail_price);
        quantity = findViewById(R.id.detail_quanlity);
    }
}