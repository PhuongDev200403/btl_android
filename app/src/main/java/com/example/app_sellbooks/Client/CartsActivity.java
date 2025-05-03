package com.example.app_sellbooks.Client;

import android.os.Bundle;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app_sellbooks.R;

import java.util.ArrayList;

public class CartsActivity extends AppCompatActivity {

    int image[] = {R.drawable.book2,R.drawable.book2};
    String book_name[] ={"Sách tiếng Anh","Sách tiếng Hàn"};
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
        lv =findViewById(R.id.listview);
        for (int i= 0;i<book_name.length;i++)
        {
            ListBook.add(new Books(image[i],book_name[i],15000.0,10 ));

        }
        myArrAdapter = new MyArrAdapter(CartsActivity.this,R.layout.layout_items,ListBook);
        lv.setAdapter(myArrAdapter);
    }
}