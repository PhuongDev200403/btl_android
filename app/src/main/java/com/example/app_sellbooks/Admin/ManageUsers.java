package com.example.app_sellbooks.Admin;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class ManageUsers extends AppCompatActivity {
    private List<Account> users;
    private UsersAdapter usersAdapter;
    private ActivityResultLauncher<Intent> addUserLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_manage_users);
        RecyclerView recyclerView = findViewById(R.id.rcvListUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fab = findViewById(R.id.fab);

        users = new ArrayList<>();
        users.add(new Account("Mai Huong", "maihuong66@gmail.com", "8888", "0988066088"));
        users.add(new Account("Bao Chau", "baochau66@gmail.com", "8888", "0988066033"));

        usersAdapter = new UsersAdapter(users);
        recyclerView.setAdapter(usersAdapter);
        loadUsersFromFirebase();
        // Đăng ký launcher để nhận kết quả từ AddBookActivity
        addUserLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String nameUser = result.getData().getStringExtra("UserName");
                        String email = result.getData().getStringExtra("Email");
                        String userId = result.getData().getStringExtra("UserId");
                        String phone = ""; // Tạm để trống nếu chưa nhập phone

                        Account newUser = new Account();
                        newUser.setUser_id(userId);
                        newUser.setName_User(nameUser);
                        newUser.setEmail(email);
                        newUser.setPhone(phone);

                        users.add(newUser);
                        usersAdapter.notifyItemInserted(users.size() - 1);
                    }
                }
        );


        fab.setOnClickListener(v -> {
            Intent intent = new Intent(ManageUsers.this, AddUsers.class);
            addUserLauncher.launch(intent);
        });
    }
    private void loadUsersFromFirebase() {
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("users");
        dbRef.get().addOnSuccessListener(snapshot -> {
            users.clear();
            for (DataSnapshot userSnap : snapshot.getChildren()) {
                String name = String.valueOf(userSnap.child("name_User").getValue());
                String email = String.valueOf(userSnap.child("email").getValue());
                String password = String.valueOf(userSnap.child("password").getValue());
                String phone = String.valueOf(userSnap.child("phone").getValue());
                String userId = userSnap.getKey();

                Account user = new Account();
                user.setUser_id(userId);
                user.setName_User(name);
                user.setEmail(email);
                user.setPassword(password);
                user.setPhone(phone);

                users.add(user);
            }
            usersAdapter.notifyDataSetChanged();
        });
    }



}