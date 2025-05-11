package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    TextView tvWelcome;
    EditText etSearch;
    ImageView btnSearch;
    RecyclerView rvProducts;
    ProductAdapter adapter;
    Intent intent;
    List<Product> productList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        rvProducts = findViewById(R.id.rvProducts);

        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(productList, this);
        rvProducts.setAdapter(adapter);
        getSupportActionBar().hide();

        btnSearch.setOnClickListener(v -> searchProducts());

        loadUserInfo();
        loadProducts();
        setupBottomNav();


    }

    private void loadUserInfo() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
            userRef.get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    tvWelcome.setText("Welcome, " + name);
                }
            });
        }
    }

    private void loadProducts() {
        FirebaseDatabase.getInstance().getReference("books").get()
                .addOnSuccessListener(snapshot -> {
                    productList.clear();
                    for (DataSnapshot data : snapshot.getChildren()) {
                        Product p = data.getValue(Product.class);
                        productList.add(p);
                    }
                    adapter.updateList(productList);
                });
    }

    private void searchProducts() {
        String keyword = etSearch.getText().toString().trim().toLowerCase();
        if (TextUtils.isEmpty(keyword)) {
            adapter.updateList(productList);
            return;
        }

        List<Product> filteredList = new ArrayList<>();
        for (Product p : productList) {
            if (p.getTitle() != null && p.getTitle().toLowerCase().contains(keyword)) {
                filteredList.add(p);
            }
        }
        adapter.updateList(filteredList);
    }
    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartsActivity.class));
            } else if (id == R.id.nav_order) {
                startActivity(new Intent(this, OrderActivity.class)); // Đảm bảo có OrdersActivity
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, AccountActivity.class));
            } else {
                return false;
            }
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            finish();
            return true;
        });
    }


}
