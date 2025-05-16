package com.example.app_sellbooks.Admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.app_sellbooks.R;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Arrays;

public class UserDetailActivity extends AppCompatActivity {
    private EditText edtName, edtEmail, edtAddress, edtPhone;
    private Spinner spinnerRole;
    private ImageView avatar;
    private Button btnSave;
    private User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtAddress = findViewById(R.id.edtAddress);
        edtPhone = findViewById(R.id.edtPhone);
        spinnerRole = findViewById(R.id.spinnerRole);
        avatar = findViewById(R.id.imgAvatar);
        btnSave = findViewById(R.id.btnSave);

        user = (User) getIntent().getSerializableExtra("user");

        if (user != null) {
            edtName.setText(user.getName());
            edtEmail.setText(user.getEmail());
            edtAddress.setText(user.getAddress());
            edtPhone.setText(user.getPhone());
            // Load avatar hoặc set ảnh mặc định
            if (user.getAvatarUrl() != null && !user.getAvatarUrl().isEmpty()) {
                Glide.with(this).load(user.getAvatarUrl()).into(avatar);
            } else {
                avatar.setImageResource(R.drawable.avatar_default);
            }

            // Set spinner value
            String[] roles = {"user", "admin"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
            spinnerRole.setAdapter(adapter);
            spinnerRole.setSelection(Arrays.asList(roles).indexOf(user.getRole()));
        }

        btnSave.setOnClickListener(v -> {
            user.setName(edtName.getText().toString());
            user.setAddress(edtAddress.getText().toString());
            user.setPhone(edtPhone.getText().toString());
            user.setRole(spinnerRole.getSelectedItem().toString());

            FirebaseDatabase.getInstance().getReference("users")
                    .child(user.getId()).setValue(user)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }
}
