package com.example.app_sellbooks.Admin;


import android.app.Activity;
import com.example.app_sellbooks.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.app_sellbooks.Client.Books;
import com.example.app_sellbooks.R;
import com.example.app_sellbooks.ValidatorUtils;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.function.Consumer;

import okhttp3.Call;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Callback;

public class BooksAdapter extends RecyclerView.Adapter<BooksAdapter.BookViewHolder> {
    private ArrayList<Books> ArrProduct;
    private Context context;
    private Uri selectedImageUri;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    public BooksAdapter(Context context, ArrayList<Books> ArrProduct, ActivityResultLauncher<Intent> imagePickerLauncher) {
        this.context = context;
        this.ArrProduct = ArrProduct;
        this.imagePickerLauncher = imagePickerLauncher;
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView imvBook;
        TextView tvNameBook, tvPrice, tvQuality, tvDescription;
        Button btnDelete, btnDetails;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imvBook = itemView.findViewById(R.id.imv_item);
            tvNameBook = itemView.findViewById(R.id.tv_item_name);
            tvPrice = itemView.findViewById(R.id.tv_item_price);
            tvQuality = itemView.findViewById(R.id.tv_item_quality);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnDelete = itemView.findViewById(R.id.button_delete);
            btnDetails = itemView.findViewById(R.id.button_details);
        }
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.items_books, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Books books = ArrProduct.get(position);

        Glide.with(context)
                .load(books.getImageUrl())
                .placeholder(R.drawable.img)
                .error(R.drawable.img)
                .into(holder.imvBook);

        holder.tvNameBook.setText(books.getTitle());
        holder.tvPrice.setText("Giá bán: " + books.getPrice() + " VNĐ");
        holder.tvQuality.setText("Số lượng: " + books.getQuantity());

        holder.btnDetails.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_book_detail, null);
            EditText edtName = dialogView.findViewById(R.id.tvNameBook);
            EditText edtPrice = dialogView.findViewById(R.id.tvPrice);
            EditText edtQuantity = dialogView.findViewById(R.id.tvQuality);
            EditText editDes = dialogView.findViewById(R.id.tvDescription);
            ImageView imvBookDetail = dialogView.findViewById(R.id.imvBookEdt);

            edtName.setText(books.getTitle());
            edtPrice.setText(String.valueOf(books.getPrice()));
            edtQuantity.setText(String.valueOf(books.getQuantity()));
            editDes.setText(books.getDescription());
            Glide.with(context).load(books.getImageUrl()).into(imvBookDetail);

            imvBookDetail.setOnClickListener(view -> {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                imagePickerLauncher.launch(intent); // selectedImageUri phải là biến toàn cục trong Adapter
            });

            new AlertDialog.Builder(context)
                    .setTitle("Chỉnh sửa sách")
                    .setView(dialogView)
                    .setPositiveButton("Lưu", (dialog, which) -> {
                        if (ValidatorUtils.isEmpty(edtName)) {
                            edtName.setError("Tên không được để trống");
                            return;
                        }
                        if (ValidatorUtils.isEmpty(edtPrice) || !ValidatorUtils.isNumeric(edtPrice)) {
                            edtPrice.setError("Giá không hợp lệ");
                            return;
                        }
                        if (ValidatorUtils.isEmpty(edtQuantity) || !ValidatorUtils.isInteger(edtQuantity)) {
                            edtQuantity.setError("Số lượng không hợp lệ");
                            return;
                        }
                        if (ValidatorUtils.isEmpty(editDes)) {
                            editDes.setError("Mô tả không được để trống");
                            return;
                        }

                        String newName = edtName.getText().toString().trim();
                        double newPrice = Double.parseDouble(edtPrice.getText().toString().trim());
                        int newQuantity = Integer.parseInt(edtQuantity.getText().toString().trim());
                        String newDes = editDes.getText().toString().trim();

                        DatabaseReference booksRef = FirebaseDatabase.getInstance()
                                .getReference("books")
                                .child(books.getBook_id());

                        if (selectedImageUri != null) {
                            uploadToImgbb(selectedImageUri, newImageUrl -> {
                                books.setImageUrl(newImageUrl);
                                books.setTitle(newName);
                                books.setPrice(newPrice);
                                books.setQuantity(newQuantity);
                                books.setDescription(newDes);

                                booksRef.setValue(books).addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        notifyItemChanged(holder.getAdapterPosition());
                                        Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(context, "Lỗi khi cập nhật dữ liệu", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });
                        } else {
                            books.setTitle(newName);
                            books.setPrice(newPrice);
                            books.setQuantity(newQuantity);
                            books.setDescription(newDes);

                            booksRef.setValue(books).addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    notifyItemChanged(holder.getAdapterPosition());
                                    Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(context, "Lỗi khi cập nhật dữ liệu", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    })

                    .setNegativeButton("Hủy", null)
                    .show();
        });

        holder.btnDelete.setOnClickListener(v -> {
            String keyToDelete = books.getBook_id();
            new AlertDialog.Builder(context)
                    .setTitle("Xác nhận xoá")
                    .setMessage("Bạn có chắc chắn muốn xoá sách này?")
                    .setPositiveButton("Xoá", (dialog, which) -> {
                        DatabaseReference myRef = FirebaseDatabase.getInstance().getReference("books");
                        myRef.child(keyToDelete).removeValue()
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(context, "Đã xoá", Toast.LENGTH_SHORT).show();
                                    ArrProduct.remove(holder.getAdapterPosition()); // Dùng đúng vị trí hiện tại
                                    notifyItemRemoved(holder.getAdapterPosition());
                                    notifyItemRangeChanged(holder.getAdapterPosition(), ArrProduct.size());
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(context, "Lỗi khi xoá", Toast.LENGTH_SHORT).show();
                                });
                    })
                    .setNegativeButton("Huỷ", null)
                    .show();
        });


    }

    @Override
    public int getItemCount() {
        return ArrProduct.size();
    }

    private void uploadToImgbb(Uri uri, Consumer<String> onUrlReceived) {
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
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

            Handler mainHandler = new Handler(Looper.getMainLooper());

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    mainHandler.post(() ->
                            Toast.makeText(context, "Lỗi tải ảnh", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        mainHandler.post(() ->
                                Toast.makeText(context, "Lỗi phản hồi từ Imgbb", Toast.LENGTH_SHORT).show());
                        return;
                    }

                    String responseBody = response.body().string();

                    try {
                        JSONObject json = new JSONObject(responseBody);
                        if (json.getBoolean("success")) {
                            String link = json.getJSONObject("data").getString("url");
                            mainHandler.post(() -> onUrlReceived.accept(link));
                        } else {
                            mainHandler.post(() ->
                                    Toast.makeText(context, "Upload ảnh không thành công", Toast.LENGTH_SHORT).show());
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        mainHandler.post(() ->
                                Toast.makeText(context, "Phản hồi không hợp lệ", Toast.LENGTH_SHORT).show());
                    }
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
        }


}

    public void setSelectedImageUri(Uri uri) {
        this.selectedImageUri = uri;
    }
}
