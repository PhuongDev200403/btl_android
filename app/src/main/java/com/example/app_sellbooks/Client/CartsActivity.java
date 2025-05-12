package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app_sellbooks.Login;
import com.example.app_sellbooks.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class CartsActivity extends AppCompatActivity {

    ArrayList<Books> ListBook = new ArrayList<>();
    MyArrAdapter myArrAdapter;
    ListView lv;
    Button btndel, btnOrder;
    TextView txtTotal;
    Intent intent;
    BottomNavigationView bottomNav;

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
        MyMapping();
        // 1. Khởi tạo ListView
        lv = findViewById(R.id.listview); // Đảm bảo bạn có ListView với id này trong layout activity_carts.xml

        // 2. Khởi tạo Adapter
        myArrAdapter = new MyArrAdapter(this, R.layout.layout_items, ListBook);

        // 3. Gán adapter cho ListView
        lv.setAdapter(myArrAdapter);

        // 4. Lấy dữ liệu từ Firebase
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            DatabaseReference myData = FirebaseDatabase.getInstance().getReference("carts").child(uid).child("booklist");
            myData.get().addOnSuccessListener(snapshot -> {
                ListBook.clear(); // Xóa danh sách cũ

                for (DataSnapshot bookSnapshot : snapshot.getChildren()) {
                    Books book = bookSnapshot.getValue(Books.class);
                    if (book != null) {
                        ListBook.add(book);
                    }
                }

                myArrAdapter.notifyDataSetChanged(); // Cập nhật lại ListView
                updateTotal();
            });
        }
        btndel.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) return;

            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("carts")
                    .child(user.getUid()).child("booklist");

            ArrayList<Books> toRemove = new ArrayList<>();
            for (Books book : ListBook) {
                if (book.isCheck()) {
                    toRemove.add(book);
                    dbRef.child(book.getBook_id()).removeValue(); // id là key trong Firebase
                }
            }
            ListBook.removeAll(toRemove);
            myArrAdapter.notifyDataSetChanged();
            updateTotal();
        });
        btnOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
/**//*
            Mở thanh toán

*/
                Toast.makeText(CartsActivity.this, "Thanh toán", Toast.LENGTH_SHORT).show();
            }
        });
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                // xử lý Home
                intent = new Intent(CartsActivity.this, HomeActivity.class);
                startActivity(intent);
                Toast.makeText(this,"Cart",Toast.LENGTH_LONG).show();
                return true;

            } else if (id == R.id.nav_cart) {
                // xử lý Cart
                intent = new Intent(CartsActivity.this,CartsActivity.class);
                startActivity(intent);
                Toast.makeText(this,"Cart",Toast.LENGTH_LONG).show();
                return true;
            } else if (id == R.id.nav_profile) {

                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(CartsActivity.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Xóa backstack
                startActivity(intent);
                finish(); // Kết thúc Activity hiện tại


                return true;
            }


            return false;
        });


    }
    public void MyMapping(){
        btndel = findViewById(R.id.cart_delete);
        btnOrder = findViewById(R.id.cart_order);
        txtTotal = findViewById(R.id.cart_price);
        bottomNav = findViewById(R.id.bottomNav);
    }
    public void updateTotal() {
        int total = 0;
        for (Books book : ListBook) {
            if (book.isCheck()) { // Nếu chỉ tính những sách được chọn
                total += (book.getPrice()*book.getQuantity()); // Giá sách, bạn có thể nhân với số lượng nếu cần
            }
        }
        txtTotal.setText("Tổng: " + total + "đ"); // hoặc dùng String.format nếu muốn format đẹp
    }


}