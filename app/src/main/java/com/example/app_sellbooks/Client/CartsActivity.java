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
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

public class CartsActivity extends BaseActivity {

    ArrayList<Books> ListBook = new ArrayList<>();
    MyArrAdapter myArrAdapter;
    ListView lv;
    Button btndel, btnOrder;
    TextView txtTotal;
    Intent intent;
    BottomNavigationView bottomNav;
    ActivityResultLauncher<Intent> paymentLauncher;
    @Override
    protected int getBottomNavItemId() {
        return R.id.nav_cart;
    }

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
        setupBottomNavigation();
        MyMapping();
//        Sử dụng intent trả về
        paymentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK) {
                            reloadCart(); // gọi lại load giỏ hàng nếu đặt hàng thành công
                        }
                    }
                }
        );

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
                ArrayList<Books> selectedBooks = new ArrayList<>();

                for (Books book : ListBook) {
                    if (book.isCheck()) {
                        selectedBooks.add(book);
                    }
                }

                Intent paymentIntent = new Intent(CartsActivity.this, PaymentActivity.class);

                paymentIntent.putParcelableArrayListExtra("bookList", selectedBooks);  // Truyền danh sách sách đã chọn
                paymentIntent.putExtra("user_id", FirebaseAuth.getInstance().getCurrentUser().getUid());
                paymentLauncher.launch(paymentIntent);

            }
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
            if (book.isCheck()) {
                total += (book.getPrice()*book.getQuantity()); // Giá sách, bạn có thể nhân với số lượng nếu cần
            }
        }
        txtTotal.setText("Tổng: " + total + "đ"); // hoặc dùng String.format nếu muốn format đẹp
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            reloadCart(); // gọi lại hàm này để load dữ liệu mới từ Firebase
        }
    }
    public void reloadCart() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            DatabaseReference myData = FirebaseDatabase.getInstance().getReference("carts").child(uid).child("booklist");
            myData.get().addOnSuccessListener(snapshot -> {
                ListBook.clear();
                for (DataSnapshot bookSnapshot : snapshot.getChildren()) {
                    Books book = bookSnapshot.getValue(Books.class);
                    if (book != null) {
                        ListBook.add(book);
                    }
                }
                myArrAdapter.notifyDataSetChanged();
                updateTotal();
            });
        }
    }




}