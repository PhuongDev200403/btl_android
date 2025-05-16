package com.example.app_sellbooks.Admin;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.Client.Product;
import com.example.app_sellbooks.Client.ProductAdapter;
import com.example.app_sellbooks.Login;
import com.example.app_sellbooks.R;
import com.example.app_sellbooks.menu_admin;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class HomeAdmin extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

        private DrawerLayout drawerLayout;
        ImageButton btn_menu, btnSearch;
        private NavigationView navigationView;

        EditText etSearch;
        RecyclerView rvProducts;
        ProductAdapter adapter;
        List<Product> productList = new ArrayList<>();

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_home_admin);

                // Ánh xạ view
                drawerLayout = findViewById(R.id.main);
                btn_menu = findViewById(R.id.btn_menu);
                navigationView = findViewById(R.id.nv_admin);

                btn_menu.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        drawerLayout.open();
                    }
                });

                // Thiết lập Navigation Drawer
                setupNavigationDrawer();

                etSearch = findViewById(R.id.etSearch);
                btnSearch = findViewById(R.id.btnSearch);
                rvProducts = findViewById(R.id.rvProducts);

                rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
                adapter = new ProductAdapter(productList, this);
                rvProducts.setAdapter(adapter);

                btnSearch.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        searchProducts();
                    }
            });

                loadProducts();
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

            private void setupNavigationDrawer() {
                // Set listener cho navigation view
                navigationView.setNavigationItemSelectedListener(this);

                // Mở drawer khi click vào icon menu (nếu có)
                // Bạn cần thêm toolbar và setSupportActionBar nếu muốn sử dụng icon menu
            }

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if(itemId==R.id.naviListBooks){

                    Toast.makeText(HomeAdmin.this, "List Books Clicked", Toast.LENGTH_LONG).show();

                }

                if(itemId==R.id.naviProductManagement){

                    Toast.makeText(HomeAdmin.this, "Product Management Clicked", Toast.LENGTH_LONG).show();
                }

                if(itemId==R.id.naviOrderManagement){

                    Toast.makeText(HomeAdmin.this, "Order Management Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviUserManagement){
                    Toast.makeText(HomeAdmin.this, "Users Management Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviStatistics){
                    Toast.makeText(HomeAdmin.this, "Statistics Clicked", Toast.LENGTH_LONG).show();
                }

                if(itemId==R.id.log_out){
                    new AlertDialog.Builder(HomeAdmin.this)
                            .setTitle("Xác nhận đăng xuất")
                            .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                            .setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    FirebaseAuth.getInstance().signOut();
                                    Intent intent = new Intent(HomeAdmin.this, Login.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                }
                            })
                            .setNegativeButton("Hủy bỏ", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // Không làm gì cả, đóng hộp thoại
                                    dialog.dismiss();
                                }
                            })
                            .setIcon(android.R.drawable.ic_dialog_alert)
                            .show();
                }

                drawerLayout.close();

                return false;
            }
        }