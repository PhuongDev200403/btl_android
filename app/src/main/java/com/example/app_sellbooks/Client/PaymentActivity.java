package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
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

        recyclerView = findViewById(R.id.payment_recycler);
        paymentTotal = findViewById(R.id.payment_total);
        btnCancel = findViewById(R.id.btnCancel);
        btnConfirm = findViewById(R.id.btnConfirm);

        Intent intent = getIntent();
        bookList = intent.getParcelableArrayListExtra("bookList");
        if (bookList == null || bookList.isEmpty()) {
            Toast.makeText(this, "Danh sách sách rỗng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = intent.getStringExtra("user_id");

        adapter = new PaymentAdapter(this, bookList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        for (Books book : bookList) {
            totalAll += book.getQuantity() * book.getPrice();
        }
        paymentTotal.setText("Tổng tiền: " + totalAll + " đ");

        btnCancel.setOnClickListener(v -> finish());

        btnConfirm.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(PaymentActivity.this);
            builder.setTitle("Thông tin đơn hàng");

            LinearLayout dialogView = (LinearLayout) getLayoutInflater().inflate(R.layout.dialog_order_info, null);
            builder.setView(dialogView);

            EditText editPhone = dialogView.findViewById(R.id.editPhone);
            EditText editAddress = dialogView.findViewById(R.id.editAddress);
            RadioGroup paymentMethodGroup = dialogView.findViewById(R.id.paymentMethodGroup);

            builder.setPositiveButton("Xác nhận", (dialog, which) -> {
                String phone = editPhone.getText().toString().trim();
                String address = editAddress.getText().toString().trim();
                String paymentMethod = paymentMethodGroup.getCheckedRadioButtonId() == R.id.radioCOD
                        ? "Trả tiền khi nhận hàng" : "Chuyển khoản ngân hàng";

                if (phone.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!phone.matches("\\d{9,11}")) {
                    Toast.makeText(this, "Số điện thoại không hợp lệ", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (address.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập địa chỉ", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (address.length() < 5) {
                    Toast.makeText(this, "Địa chỉ quá ngắn", Toast.LENGTH_SHORT).show();
                    return;
                }


                new AlertDialog.Builder(PaymentActivity.this)
                        .setTitle("Xác nhận đặt hàng")
                        .setMessage("Bạn có chắc chắn muốn đặt hàng không?")
                        .setPositiveButton("Đồng ý", (d, w) -> {
                            createOrder(phone, address, paymentMethod);
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            });

            builder.setNegativeButton("Hủy", null);
            builder.show();
        });
    }

    private void createOrder(String phone, String address, String paymentMethod) {
        String dateOrder = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 2);
        String dateReceive = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());

        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("orders").push();
        String orderId = orderRef.getKey();

        Map<String, Object> booklist = new HashMap<>();
        for (Books book : bookList) {
            Map<String, Object> bookData = new HashMap<>();
            bookData.put("title", book.getTitle());
            bookData.put("imageUrl", book.getImageUrl());
            bookData.put("price", book.getPrice());
            bookData.put("quantity", book.getQuantity());
            bookData.put("book_id", book.getBook_id());
            booklist.put(book.getBook_id(), bookData);
        }

        Map<String, Object> orderData = new HashMap<>();
        orderData.put("booklist", booklist);
        orderData.put("dateOrder", dateOrder);
        orderData.put("dateReceive", dateReceive);
        orderData.put("status", "Đang xử lý");
        orderData.put("paymentMethod", paymentMethod);
        orderData.put("address", address);
        orderData.put("totalAmount", totalAll);
        orderData.put("userId", userId);
        orderData.put("phone", phone);

        orderRef.setValue(orderData).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DatabaseReference cartRef = FirebaseDatabase.getInstance()
                        .getReference("carts")
                        .child(userId)
                        .child("booklist");

                for (Books book : bookList) {
                    cartRef.child(book.getBook_id()).removeValue();
                }

                Toast.makeText(PaymentActivity.this, "Đặt hàng thành công", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(PaymentActivity.this, "Lỗi khi lưu đơn hàng", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
