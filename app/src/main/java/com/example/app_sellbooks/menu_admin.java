package com.example.app_sellbooks;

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

import com.google.android.material.navigation.NavigationView;

public class menu_admin extends AppCompatActivity {
    DrawerLayout drawerLayout;
    ImageButton btn_menu;
    NavigationView nv_admin;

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

                drawerLayout.close();

                return false;
            }
        });

    }

}
