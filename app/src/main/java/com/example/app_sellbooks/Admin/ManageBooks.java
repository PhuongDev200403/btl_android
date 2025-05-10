package com.example.app_sellbooks.Admin;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
public class ManageBooks extends AppCompatActivity {

    private List<Book> books;
    private BooksAdapter booksAdapter;
    private ActivityResultLauncher<Intent> addBookLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_books);

        RecyclerView recyclerView = findViewById(R.id.rcvListBooks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fab = findViewById(R.id.fab);

        books = new ArrayList<>();
        books.add(new Book(R.drawable.book0, "Sách tiếng Anh", 150000.0, 10));
        books.add(new Book(R.drawable.book2, "Sách tiếng Hàn", 200000.0, 20));
        books.add(new Book(R.drawable.book3, "Sách tiếng Hàn", 200000.0, 20));

        booksAdapter = new BooksAdapter(books);
        recyclerView.setAdapter(booksAdapter);

        // Đăng ký launcher để nhận kết quả từ AddBookActivity
        addBookLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String name = result.getData().getStringExtra("bookName");
                        double price = result.getData().getDoubleExtra("bookPrice", 0);
                        int quantity = result.getData().getIntExtra("bookQuantity", 0);
                        int imageRes = result.getData().getIntExtra("bookImage", R.drawable.book0);

                        Book newBook = new Book(imageRes, name, price, quantity);
                        books.add(newBook);
                        booksAdapter.notifyItemInserted(books.size() - 1);
                    }
                }
        );

        fab.setOnClickListener(v -> {
            Intent intent = new Intent(ManageBooks.this, AddBooks.class);
            addBookLauncher.launch(intent);
        });
    }
}
