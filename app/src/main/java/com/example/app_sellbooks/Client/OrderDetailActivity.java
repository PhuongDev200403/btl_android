package com.example.app_sellbooks.Client;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.app_sellbooks.R;
import java.util.List;

public class OrderDetailActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private List<Books> bookList;
    private TextView txtTotalDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        recyclerView = findViewById(R.id.recycler_order_detail);
        txtTotalDetail = findViewById(R.id.txtTotalDetail);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Order order = getIntent().getParcelableExtra("order");

        if (order != null) {
            bookList = order.getBooklist();
            txtTotalDetail.setText("Tổng tiền: " + order.getTotalAmount() + "đ");

            recyclerView.setAdapter(new BookOrderAdapter(bookList, this));
        }

    }
}

