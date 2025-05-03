package com.example.app_sellbooks;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageButton btn_menu;
    NavigationView nv_user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        drawerLayout = findViewById(R.id.main);
        btn_menu = findViewById(R.id.btn_menu);
        nv_user = findViewById(R.id.nv_user);

        btn_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.open();
            }
        });

        nv_user.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                int itemId = item.getItemId();

                if(itemId==R.id.naviMenu){
                    Toast.makeText(MainActivity.this, "Menu Clicked", Toast.LENGTH_LONG).show();
                }

                if(itemId==R.id.naviCart){
                    Toast.makeText(MainActivity.this, "Cart Clicked", Toast.LENGTH_LONG).show();
                }

                if(itemId==R.id.naviFavourite){
                    Toast.makeText(MainActivity.this, "Favourite Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviOrders){
                    Toast.makeText(MainActivity.this, "Orders Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviHistory){
                    Toast.makeText(MainActivity.this, "History Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviFeedback){
                    Toast.makeText(MainActivity.this, "Feedback Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviContact){
                    Toast.makeText(MainActivity.this, "Contact Clicked", Toast.LENGTH_LONG).show();
                }
                if(itemId==R.id.naviShare){
                    Toast.makeText(MainActivity.this, "Share Clicked", Toast.LENGTH_LONG).show();
                }

                drawerLayout.close();

                return false;
            }
        });

    }


}