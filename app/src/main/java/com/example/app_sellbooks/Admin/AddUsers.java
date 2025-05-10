package com.example.app_sellbooks.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app_sellbooks.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddUsers extends AppCompatActivity {
    private EditText edtName_User, edtEmail, edtPassword;
    private Button btnSave_User;
    private DatabaseReference databaseRef;
    private FirebaseAuth auth;
    Intent resultIntent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_users);

        edtName_User = findViewById(R.id.tvNameUser);
        edtEmail = findViewById(R.id.tvEmail);
        edtPassword = findViewById(R.id.tvPassword);
        btnSave_User = findViewById(R.id.btnAddUser);

        auth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference("users");

        btnSave_User.setOnClickListener(v -> {
            String nameUser = edtName_User.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (nameUser.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tạo tài khoản trên Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser firebaseUser = auth.getCurrentUser();
                            if (firebaseUser != null) {
                                String userId = firebaseUser.getUid();

                                Account newUser = new Account();
                                newUser.setUser_id(userId);
                                newUser.setName_User(nameUser);
                                newUser.setEmail(email);
                                // KHÔNG nên lưu mật khẩu vào database

                                // Lưu vào Firebase Realtime Database
                                databaseRef.child(userId).setValue(newUser)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(this, "Thêm tài khoản thành công!", Toast.LENGTH_SHORT).show();
                                            resultIntent = new Intent();
                                            resultIntent.putExtra("UserName", nameUser);
                                            resultIntent.putExtra("Email", email);
                                            resultIntent.putExtra("UserId", userId);
                                            setResult(RESULT_OK, resultIntent);
                                            finish();

                                        })
                                        .addOnFailureListener(e ->
                                                Toast.makeText(this, "Lỗi khi lưu DB: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                        );
                            }
                        } else {
                            Toast.makeText(this, "Lỗi tạo tài khoản: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}
