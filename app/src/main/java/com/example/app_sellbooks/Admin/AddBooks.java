package com.example.app_sellbooks.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app_sellbooks.R;

public class AddBooks extends AppCompatActivity {
    private EditText edtName, edtPrice, edtQuantity;
    private Button btnSave, btnUpload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_books);


        edtName = findViewById(R.id.tvNameBook);
        edtPrice = findViewById(R.id.tvPrice);
        edtQuantity = findViewById(R.id.tvQuality);
        btnSave = findViewById(R.id.btnAdd);
        btnUpload = findViewById(R.id.btnUpload);


        btnSave.setOnClickListener(v -> {
            String name = edtName.getText().toString();
            double price = Double.parseDouble(edtPrice.getText().toString());
            int quantity = Integer.parseInt(edtQuantity.getText().toString());

            Intent resultIntent = new Intent();
            resultIntent.putExtra("bookName", name);
            resultIntent.putExtra("bookPrice", price);
            resultIntent.putExtra("bookQuantity", quantity);
            resultIntent.putExtra("bookImage", R.drawable.book3);

            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}