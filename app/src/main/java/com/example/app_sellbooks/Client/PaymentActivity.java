package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.*;

public class PaymentActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView paymentTotal;
    Button btnCancel, btnConfirm;

    ArrayList<Books> bookList;
    String userId;
    double totalAll = 0;
    PaymentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Ánh xạ các view
        recyclerView = findViewById(R.id.payment_recycler);
        paymentTotal = findViewById(R.id.payment_total);
        btnCancel = findViewById(R.id.btnCancel);
        btnConfirm = findViewById(R.id.btnConfirm);

        // Nhận thông tin từ Intent
        Intent intent = getIntent();
        bookList = intent.getParcelableArrayListExtra("bookList");  // Nhận danh sách sách
        if (bookList == null || bookList.isEmpty()) {
            Toast.makeText(this, "Danh sách sách rỗng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = intent.getStringExtra("user_id");  // Nhận userId

        adapter = new PaymentAdapter(this, bookList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Tính tổng tiền
        for (Books book : bookList) {
            totalAll += book.getQuantity() * book.getPrice();
        }
        paymentTotal.setText("Tổng tiền: " + totalAll + " đ");

        // Xử lý nút hủy
        btnCancel.setOnClickListener(v -> finish());

        // Xử lý nút xác nhận đơn hàng
        btnConfirm.setOnClickListener(v -> {
            String dateOrder = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            // Ngày nhận giả định sau 2 ngày
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_YEAR, 2);
            String dateReceive = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());

            DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("orders").push();
            String orderId = orderRef.getKey();

            Map<String, Object> orderData = new HashMap<>();

            // Tạo booklist
            Map<String, Object> booklist = new HashMap<>();
            for (Books book : bookList) {
                Map<String, Object> bookData = new HashMap<>();
                bookData.put("title", book.getTitle());
                bookData.put("imageUrl", book.getImageUrl());
                bookData.put("price", book.getPrice());
                bookData.put("quantity", book.getQuantity());

                booklist.put(book.getBook_id(), bookData);
            }

            // Gán dữ liệu đơn hàng
            orderData.put("booklist", booklist);
            orderData.put("dateOrder", dateOrder);
            orderData.put("dateReceive", dateReceive);
            orderData.put("status", "Đang xử lý");
            orderData.put("totalAmount", totalAll);
            orderData.put("userId", userId);

            // Lưu vào Firebase
            orderRef.setValue(orderData).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    // Xóa sách khỏi giỏ hàng
                    DatabaseReference cartRef = FirebaseDatabase.getInstance()
                            .getReference("carts")
                            .child(userId)
                            .child("booklist");

                    for (Books book : bookList) {
                        cartRef.child(book.getBook_id()).removeValue();
                    }

                    Toast.makeText(PaymentActivity.this, "Đặt hàng thành công", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(PaymentActivity.this, "Lỗi khi lưu đơn hàng", Toast.LENGTH_SHORT).show();
                }
            });
        });

    }
}

