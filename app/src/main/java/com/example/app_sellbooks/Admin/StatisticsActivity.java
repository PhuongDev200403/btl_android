package com.example.app_sellbooks.Admin;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.app_sellbooks.R;
import com.google.android.material.navigation.NavigationView;

public class StatisticsActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton btn_menu;
    private NavigationView navigationView;
    private NavigationHandler navigationHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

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

    }
}
