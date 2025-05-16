package com.example.app_sellbooks.Admin;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.Client.Product;
import com.example.app_sellbooks.Client.ProductAdapter;
import com.example.app_sellbooks.R;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class HomeAdmin extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton btn_menu, btnSearch;
    private NavigationView navigationView;
    private NavigationHandler navigationHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_admin);

        // Ánh xạ view
        drawerLayout = findViewById(R.id.main);
        btn_menu = findViewById(R.id.btn_menu);
        navigationView = findViewById(R.id.nv_admin);

        // Xử lý mở menu
        btn_menu.setOnClickListener(v -> drawerLayout.open());

        // Khởi tạo navigation handler
        navigationHandler = new NavigationHandler(this);
        navigationView.setNavigationItemSelectedListener(item -> {
            boolean handled = navigationHandler.onNavigationItemSelected(item);
            drawerLayout.close(); // Đóng drawer sau khi chọn
            return handled;
        });


    }
}
