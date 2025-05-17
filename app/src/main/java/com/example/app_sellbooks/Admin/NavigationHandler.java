package com.example.app_sellbooks.Admin;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.app_sellbooks.Login;
import com.example.app_sellbooks.R;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class NavigationHandler implements NavigationView.OnNavigationItemSelectedListener {

    private final Activity activity;

    public NavigationHandler(Activity activity) {
        this.activity = activity;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.naviListBooks) {
            Toast.makeText(activity, "List Books Clicked", Toast.LENGTH_SHORT).show();
            activity.startActivity(new Intent(activity, HomeAdmin.class));
        }

        if (itemId == R.id.naviProductManagement) {
            Toast.makeText(activity, "Product Management Clicked", Toast.LENGTH_SHORT).show();
            activity.startActivity(new Intent(activity, ManageBooks.class));
        }

        if (itemId == R.id.naviOrderManagement) {
            Toast.makeText(activity, "Order Management Clicked", Toast.LENGTH_SHORT).show();
            activity.startActivity(new Intent(activity, OrderManaActivity.class));
        }

        if (itemId == R.id.naviUserManagement) {
            Toast.makeText(activity, "Users Management Clicked", Toast.LENGTH_SHORT).show();
            activity.startActivity(new Intent(activity, ManageUsers.class));
        }

        if (itemId == R.id.naviStatistics) {
            Toast.makeText(activity, "Statistics Clicked", Toast.LENGTH_SHORT).show();
            activity.startActivity(new Intent(activity, StatisticsActivity.class));
        }

        if (itemId == R.id.log_out) {
            new AlertDialog.Builder(activity)
                    .setTitle("Xác nhận đăng xuất")
                    .setMessage("Bạn có chắc chắn muốn đăng xuất?")
                    .setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            FirebaseAuth.getInstance().signOut();
                            Intent intent = new Intent(activity, Login.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            activity.startActivity(intent);
                            activity.finish();
                        }
                    })
                    .setNegativeButton("Hủy bỏ", (dialog, which) -> dialog.dismiss())
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        }

        return true;
    }
}
