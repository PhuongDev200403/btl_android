package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app_sellbooks.R;

import java.util.ArrayList;

public class CartsActivity extends AppCompatActivity {

    int image[] = {R.drawable.book2,R.drawable.book3};
    String book_name[] ={"Sách tiếng Anh","Sách tiếng Hàn"};
    Double price[]={150000.0,200000.0};
    int quantity[] = {10, 20};
    ArrayList<Books> ListBook = new ArrayList<>();
    MyArrAdapter myArrAdapter;
    ListView lv;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_carts);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
       /* lv =findViewById(R.id.listview);
        for (int i= 0;i<book_name.length;i++)
        {
            ListBook.add(new Books(image[i],book_name[i],price[i],quantity[i] ));

        }
        myArrAdapter = new MyArrAdapter(CartsActivity.this,R.layout.layout_items,ListBook);
        lv.setAdapter(myArrAdapter);
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent myIntent = new Intent(CartsActivity.this, DetailActivity.class);
                myIntent.putExtra("image",image[position]);
                myIntent.putExtra("name",book_name[position]);
                myIntent.putExtra("price",price[position]);
                myIntent.putExtra("quantity",quantity[position]);
                startActivity(myIntent);
            }
        });*/
    }
}