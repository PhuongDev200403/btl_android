package com.example.app_sellbooks.Admin;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.app_sellbooks.Client.Books;
import com.example.app_sellbooks.Client.Order;
import com.example.app_sellbooks.R;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderManaActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private ImageButton btn_menu;
    private NavigationView navigationView;
    private NavigationHandler navigationHandler;

    private ListView listViewOrders;
    private OrderManaAdapter adapter;
    private List<Order> orderList;
    private List<String> orderKeyList = new ArrayList<>();


    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_order_mana);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Ánh xạ view
        drawerLayout = findViewById(R.id.main);
        btn_menu = findViewById(R.id.btn_menu);
        navigationView = findViewById(R.id.nv_admin);

        // Mở menu khi click nút
        btn_menu.setOnClickListener(v -> drawerLayout.open());

        // Khởi tạo NavigationHandler
        navigationHandler = new NavigationHandler(this);
        navigationView.setNavigationItemSelectedListener(item -> {
            boolean handled = navigationHandler.onNavigationItemSelected(item);
            drawerLayout.close();
            return handled;
        });

        listViewOrders = findViewById(R.id.listViewOrders);
        orderList = new ArrayList<>();
        adapter = new OrderManaAdapter(this, orderList, orderKeyList);

        listViewOrders.setAdapter(adapter);

        // Khởi tạo tham chiếu đến node orders trong Firebase
        ordersRef = FirebaseDatabase.getInstance().getReference("orders");

        // Lắng nghe dữ liệu đơn hàng thay đổi
        ordersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                orderList.clear();
                for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                    // Lấy từng trường dữ liệu từ snapshot
                    String dateOrder = orderSnapshot.child("dateOrder").getValue(String.class);
                    String dateReceive = orderSnapshot.child("dateReceive").getValue(String.class);
                    String status = orderSnapshot.child("status").getValue(String.class);
                    String paymentMethod = orderSnapshot.child("paymentMethod").getValue(String.class);
                    String address = orderSnapshot.child("address").getValue(String.class);
                    Double totalAmount = orderSnapshot.child("totalAmount").getValue(Double.class);
                    String userId = orderSnapshot.child("userId").getValue(String.class);

                    // Xử lý danh sách sách (booklist)
                    List<Books> bookList = new ArrayList<>();
                    DataSnapshot booklistSnapshot = orderSnapshot.child("booklist");
                    if (booklistSnapshot.exists()) {
                        for (DataSnapshot bookSnap : booklistSnapshot.getChildren()) {
                            Books book = bookSnap.getValue(Books.class);
                            if (book != null) {
                                bookList.add(book);
                            }
                        }
                    }

                    // Tạo đối tượng Order thủ công
                    Order order = new Order(dateOrder, dateReceive, status, paymentMethod, address,
                            totalAmount != null ? totalAmount : 0.0, bookList, userId);

                    orderList.add(order);

                    orderKeyList.add(orderSnapshot.getKey()); // Thêm dòng này//
                }


                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(OrderManaActivity.this, "Lỗi tải dữ liệu: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }
}
