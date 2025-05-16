package com.example.app_sellbooks;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.app_sellbooks.Admin.ManageBooks;
import com.google.android.material.navigation.NavigationView;

public class menu_admin extends AppCompatActivity {
    DrawerLayout drawerLayout;
    ImageButton btn_menu;
    NavigationView nv_admin;
    Intent intent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        drawerLayout = findViewById(R.id.main);
        btn_menu = findViewById(R.id.btn_menu);
        nv_admin = findViewById(R.id.nv_admin);

        btn_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.open();
            }
        });

        nv_admin.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                int itemId = item.getItemId();

                if(itemId==R.id.naviListBooks){

                    Toast.makeText(menu_admin.this, "List Books Clicked", Toast.LENGTH_LONG).show();

                }

                if(itemId==R.id.naviProductManagement){
                    intent = new Intent(menu_admin.this, ManageBooks.class);
                    startActivity(intent);
                    Toast.makeText(menu_admin.this, "Product Management Clicked", Toast.LENGTH_LONG).show();
                }

                if(itemId==R.id.naviOrderManagement){
                    Toast.makeText(menu_admin.this, "Order Management Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviUserManagement){
                    Toast.makeText(menu_admin.this, "Users Management Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviStatistics){
                    Toast.makeText(menu_admin.this, "Statistics Clicked", Toast.LENGTH_LONG).show();
                }

                if(itemId==R.id.log_out){
                    new AlertDialog.Builder(menu_admin.this)
                            .setTitle("Xác nhận đăng xuất")
                            .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                            .setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    // Xử lý đăng xuất
                                    Toast.makeText(menu_admin.this, "Đang đăng xuất...", Toast.LENGTH_SHORT).show();

                                    // Xóa thông tin đăng nhập (nếu có)
                                    SharedPreferences preferences = getSharedPreferences("login_prefs", MODE_PRIVATE);
                                    SharedPreferences.Editor editor = preferences.edit();
                                    editor.clear();
                                    editor.apply();

                                    // Chuyển về màn hình đăng nhập
                                    Intent intent = new Intent(menu_admin.this, Login.class);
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
        });

    }

}
