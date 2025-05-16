package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app_sellbooks.Login;
import com.example.app_sellbooks.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public abstract class BaseActivity extends AppCompatActivity {

    protected BottomNavigationView bottomNav;

    protected abstract @IdRes int getBottomNavItemId(); // Mỗi activity chỉ định tab đang active

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    protected void setupBottomNavigation() {
        bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(getBottomNavItemId());

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();

                if (id == R.id.nav_home && getBottomNavItemId() != R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_cart && getBottomNavItemId() != R.id.nav_cart) {
                    startActivity(new Intent(this, CartsActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_order && getBottomNavItemId() != R.id.nav_order) {
                    startActivity(new Intent(this, OrderActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_profile && getBottomNavItemId() != R.id.nav_profile) {
                    startActivity(new Intent(this, AccountActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
//                    FirebaseAuth.getInstance().signOut();
//                    Intent intent = new Intent(this, Login.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                    startActivity(intent);
//                    finish();
//                    return true;
                }

                return false;
            });
        }
    }
}
