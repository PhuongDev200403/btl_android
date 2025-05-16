package com.example.app_sellbooks.Admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app_sellbooks.Client.Books;
import com.example.app_sellbooks.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AddBooks extends AppCompatActivity {

        private EditText edtName, edtPrice, edtQuantity, edtDescription;
        private Button btnSave;
        private ImageView imagePreview;
        private Uri imageUri;
        private String uploadedImageUrl = "default_image_url"; // giá trị mặc định
        private DatabaseReference databaseRef;

        private final ActivityResultLauncher<Intent> imagePickerLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        imagePreview.setImageURI(imageUri);
                    }
                });

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_add_books);

            edtName = findViewById(R.id.tvNameBook);
            edtPrice = findViewById(R.id.tvPrice);
            edtQuantity = findViewById(R.id.tvQuality);
            edtDescription = findViewById(R.id.tvDescription);
            btnSave = findViewById(R.id.btnAdd);
            imagePreview = findViewById(R.id.imvBookEdt); // thêm ImageView trong XML

            databaseRef = FirebaseDatabase.getInstance().getReference("books");

            imagePreview.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                imagePickerLauncher.launch(intent);
            });

            btnSave.setOnClickListener(v -> {
                String name = edtName.getText().toString();
                String description = edtDescription.getText().toString();
                double price = Double.parseDouble(edtPrice.getText().toString());
                int quantity = Integer.parseInt(edtQuantity.getText().toString());

                Books newBook = new Books();
                newBook.setTitle(name);
                newBook.setDescription(description);
                newBook.setPrice(price);
                newBook.setQuantity(quantity);

                if (imageUri != null) {
                    // Tải ảnh lên ngay khi nhấn Save
                    uploadToImgbb(imageUri, link -> {
                        uploadedImageUrl = link;
                        newBook.setImageUrl(uploadedImageUrl);

                        String bookId = databaseRef.push().getKey();
                        if (bookId != null) {
                            newBook.setBook_id(bookId);
                            databaseRef.child(bookId).setValue(newBook)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(this, "Đã thêm sách!", Toast.LENGTH_SHORT).show();
                                        setResult(RESULT_OK);
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        }
                    });
                } else {
                    Toast.makeText(this, "Chưa chọn ảnh", Toast.LENGTH_SHORT).show();
                }
            });
        }

    private void uploadToImgbb(Uri uri, Consumer<String> onUrlReceived) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            byte[] imageBytes = new byte[inputStream.available()];
            inputStream.read(imageBytes);
            inputStream.close();

            String base64Image = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            OkHttpClient client = new OkHttpClient();

            RequestBody requestBody = new FormBody.Builder()
                    .add("image", base64Image)
                    .build();

            String apiKey = "8646469b8ffe8eada8c20ba99b0fde76"; // Thay bằng API key thật của bạn
            Request request = new Request.Builder()
                    .url("https://api.imgbb.com/1/upload?key=" + apiKey)
                    .post(requestBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(AddBooks.this, "Lỗi tải ảnh", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        runOnUiThread(() -> Toast.makeText(AddBooks.this, "Lỗi phản hồi từ Imgbb", Toast.LENGTH_SHORT).show());
                        return;
                    }

                    String responseBody = response.body().string();

                    try {
                        JSONObject json = new JSONObject(responseBody);
                        if (json.getBoolean("success")) {
                            String link = json.getJSONObject("data").getString("url");
                            runOnUiThread(() -> onUrlReceived.accept(link));
                        } else {
                            runOnUiThread(() -> Toast.makeText(AddBooks.this, "Upload ảnh không thành công", Toast.LENGTH_SHORT).show());
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        runOnUiThread(() -> Toast.makeText(AddBooks.this, "Phản hồi không hợp lệ", Toast.LENGTH_SHORT).show());
                    }
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}



