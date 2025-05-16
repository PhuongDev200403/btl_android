package com.example.app_sellbooks.Client;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class OrderActivity extends BaseActivity {
    private RecyclerView recyclerView;
    private OrderAdapter orderAdapter;
    private List<Order> orderList = new ArrayList<>();
    private String currentUserId;
    @Override
    protected int getBottomNavItemId() {
        return R.id.nav_order;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);
        setupBottomNavigation();

        recyclerView = findViewById(R.id.recycler_orders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("orders");
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                orderList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    // Tạo thủ công Order
                    String dateOrder = snap.child("dateOrder").getValue(String.class);
                    String dateReceive = snap.child("dateReceive").getValue(String.class);
                    String status = snap.child("status").getValue(String.class);
                    String paymentMethod = snap.child("paymentMethod").getValue(String.class);
                    String address = snap.child("address").getValue(String.class);
                    Double totalAmount = snap.child("totalAmount").getValue(Double.class);
                    String userId = snap.child("userId").getValue(String.class);


                    if (userId != null && userId.equals(currentUserId)) {
                        List<Books> booksList = new ArrayList<>();
                        for (DataSnapshot bookSnap : snap.child("booklist").getChildren()) {
                            Books book = bookSnap.getValue(Books.class);
                            if (book != null) {
                                booksList.add(book);
                            }
                        }

                        // Tạo Order và thêm vào danh sách
                        Order order = new Order(dateOrder, dateReceive, status, paymentMethod, address, totalAmount, booksList, userId);
                        orderList.add(order);
                    }
                }

                orderAdapter = new OrderAdapter(orderList, OrderActivity.this);
                recyclerView.setAdapter(orderAdapter);
            }


            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
