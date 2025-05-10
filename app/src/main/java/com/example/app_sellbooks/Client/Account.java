package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.app_sellbooks.Login;
import com.example.app_sellbooks.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Account extends AppCompatActivity {
    private TextView txtUsername, txtNgaysinh, txtGioitinh, txtSdt, txtEmail;
    private ImageView imageViewAvatar;
    private Button btnLogout;

    // Giả định ID user đã đăng nhập
    private final String userId = "6e456941-3ca8-4176-9bb6-7a93fe1f8497";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_account);
        txtUsername = findViewById(R.id.txt_username);
        txtNgaysinh = findViewById(R.id.txt_ngaysinh); // Giả định cố định
        txtGioitinh = findViewById(R.id.txt_gioitinh); // Giả định cố định
        txtSdt = findViewById(R.id.txt_sđt);
        txtEmail = findViewById(R.id.txt_email);
        imageViewAvatar = findViewById(R.id.imageView5);
        btnLogout = findViewById(R.id.btn_logout);

        getUserInfoFromFirebase();
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(Account.this, Login.class));
            finish();
        });
    }

    private void getUserInfoFromFirebase() {
        DatabaseReference userRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(userId);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String phone = snapshot.child("phone").getValue(String.class);
                    String avatarUrl = snapshot.child("avatarUrl").getValue(String.class);

                    txtUsername.setText(name);
                    txtEmail.setText("Email: " + email);
                    txtSdt.setText("SĐT: " + phone);

                    // Load avatar nếu có
                    if (avatarUrl != null && !avatarUrl.isEmpty()) {
                        Glide.with(Account.this)
                                .load(avatarUrl)
                                .placeholder(R.drawable.ic_launcher_background)
                                .into(imageViewAvatar);
                    }
                } else {
                    Toast.makeText(Account.this, "Không tìm thấy người dùng", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(Account.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}



