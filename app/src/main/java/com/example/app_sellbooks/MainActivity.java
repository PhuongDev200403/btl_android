package com.example.app_sellbooks;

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

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    EditText edtName, edtEmail, edtPhone, edtAddress, edtAvatarUrl, edtRole;
    Button btnAddAccount;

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

        // Ánh xạ
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtAddress = findViewById(R.id.edtAddress);
        edtAvatarUrl = findViewById(R.id.edtAvatarUrl);
        edtRole = findViewById(R.id.edtRole);
        btnAddAccount = findViewById(R.id.btnAddAccount);

        btnAddAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addAccountToFirebase();
            }
        });
    }

    private void addAccountToFirebase() {
        // Lấy dữ liệu từ input
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String address = edtAddress.getText().toString().trim();
        String avatarUrl = edtAvatarUrl.getText().toString().trim();
        String role = edtRole.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ tên và email!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo user ID ngẫu nhiên
        String uid = UUID.randomUUID().toString();

        // Tạo đối tượng dữ liệu
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("phone", phone);
        userMap.put("address", address);
        userMap.put("avatarUrl", avatarUrl);
        userMap.put("role", role);

        // Ghi vào FirebaseYour local changes will be overwritten by merge. Commit, stash, or revert them to proceed.
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("users");
        ref.child(uid).setValue(userMap)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Tạo tài khoản thành công!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
