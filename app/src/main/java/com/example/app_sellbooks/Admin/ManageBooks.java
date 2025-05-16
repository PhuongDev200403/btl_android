package com.example.app_sellbooks.Admin;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.Client.Books;
import com.example.app_sellbooks.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class ManageBooks extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private ImageButton btn_menu;
    private NavigationView navigationView;
    private NavigationHandler navigationHandler;

    private RecyclerView recyclerView;
    private BooksAdapter booksAdapter;
    private ArrayList<Books> booksList;
    private DatabaseReference databaseRef;
    private FloatingActionButton fab;
    private ActivityResultLauncher<Intent> imagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_books);


        recyclerView = findViewById(R.id.rcvListBooks);
        fab = findViewById(R.id.fab);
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


        recyclerView.setLayoutManager(new LinearLayoutManager(this));
//        Truyền ảnh
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        booksAdapter.setSelectedImageUri(selectedImageUri);
                    }
                }
        );


        booksList = new ArrayList<>();
        booksAdapter = new BooksAdapter(this, booksList, imagePicker);
        // Cập nhật adapter với list sách
        recyclerView.setAdapter(booksAdapter);

        databaseRef = FirebaseDatabase.getInstance().getReference("books"); // Đảm bảo sử dụng đúng "Books" path trong Firebase

        // Tải sách từ Firebase
        loadBooksFromFirebase();

        // Mở màn hình thêm sách
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(ManageBooks.this, AddBooks.class);
            startActivity(intent);
        });

    }

    private void loadBooksFromFirebase() {
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                booksList.clear(); // Xoá danh sách cũ trước khi thêm dữ liệu mới

                for (DataSnapshot data : snapshot.getChildren()) {
                    // Dữ liệu từ Firebase được chuyển thành đối tượng Books
                    Books book = data.getValue(Books.class);
                    if (book != null) {
                        book.setBook_id(data.getKey()); // Lưu lại ID duy nhất từ Firebase
                        booksList.add(book); // Thêm sách vào danh sách
                    }
                }
                // Cập nhật adapter để hiển thị dữ liệu mới
                booksAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ManageBooks.this, "Lỗi tải sách: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
