package com.example.app_sellbooks.Admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ManageUsers extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton btn_menu;
    private NavigationView navigationView;
    private NavigationHandler navigationHandler;
    private RecyclerView recyclerView;
    private DatabaseReference usersRef;
    private List<User> userList;
    private UserAdapter userAdapter;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);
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

        recyclerView = findViewById(R.id.rcvListUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        auth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");
        userList = new ArrayList<>();
        userAdapter = new UserAdapter(userList, this);
        recyclerView.setAdapter(userAdapter);

        loadUsers();

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> showAddUserDialog());
    }

    private void loadUsers() {
        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    User user = child.getValue(User.class);
                    if (user != null) {
                        user.setId(child.getKey());
                        userList.add(user);
                    }
                }
                userAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ManageUsers.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddUserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm người dùng");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null);
        EditText edtEmail = view.findViewById(R.id.edtEmail);
        EditText edtPassword = view.findViewById(R.id.edtPassword);
        EditText edtName = view.findViewById(R.id.edtName);
        EditText edtPhone = view.findViewById(R.id.edtPhone);
        EditText edtAddress = view.findViewById(R.id.edtAddress);
        Spinner spinnerRole = view.findViewById(R.id.spinnerRole);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.roles_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        builder.setView(view);
        AlertDialog dialog = builder.create();

        view.findViewById(R.id.btnAddUser).setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            String name = edtName.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String address = edtAddress.getText().toString().trim();
            String role = spinnerRole.getSelectedItem().toString();

            // Validate email
            if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate password
            if (TextUtils.isEmpty(password) || password.length() < 6) {
                Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate name
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate phone
            if (!TextUtils.isEmpty(phone) && (!phone.matches("\\d{10}"))) {
                Toast.makeText(this, "Số điện thoại phải là 10 chữ số", Toast.LENGTH_SHORT).show();
                return;
            }

            addUserToFirebase(email, password, name, phone, address, role, dialog);
        });


        view.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void addUserToFirebase(String email, String password, String name,
                                   String phone, String address, String role, AlertDialog dialog) {
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = task.getResult().getUser().getUid();
                        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users");

                        User newUser = new User(uid, name, email, phone, address, "", role);
                        userRef.child(uid).setValue(newUser)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this, "Thêm người dùng thành công", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Lỗi lưu DB: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                );
                    } else {
                        Toast.makeText(this, "Tạo tài khoản thất bại: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
