package com.example.app_sellbooks;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {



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

                FirebaseAuth mAuth = FirebaseAuth.getInstance();
                FirebaseUser currentUser = mAuth.getCurrentUser();

                if (currentUser != null) {
                    String uid = currentUser.getUid();
                    FirebaseDatabase.getInstance().getReference("users")
                            .child(uid).get().addOnSuccessListener(snapshot -> {
                                if (snapshot.exists()) {
                                    String role = snapshot.child("role").getValue(String.class);
                                    if ("admin".equals(role)) {
                                        startActivity(new Intent(this, com.example.app_sellbooks.Admin.HomeAdmin.class));
                                    } else {
                                        startActivity(new Intent(this, com.example.app_sellbooks.Client.HomeActivity.class));
                                    }
                                    finish();
                                } else {
                                    // Không tìm thấy user, về đăng nhập
                                    startActivity(new Intent(this, Login.class));
                                    finish();
                                }
                            });
                } else {
                    // Chưa đăng nhập
                    startActivity(new Intent(this, Login.class));
                    finish();
                }
            }
        }
