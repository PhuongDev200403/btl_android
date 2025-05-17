package com.example.app_sellbooks.Client;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.app_sellbooks.Login;
import com.example.app_sellbooks.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;

public class DetailActivity extends AppCompatActivity {

    ImageView detail_image;
    TextView d_name,d_price,d_quantity,d_description;
    Button btn_add,btn_order,btn_plus,btn_minus;
    BottomNavigationView bottomNav;
    ArrayList<Books> arr_books = new ArrayList<>();
    int current_quantity = 1;
    int stock = 0;
    String url_image ="";
    String bookId="";
    Intent intent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
//        getSupportActionBar().hide();

        MyMap();
        DatabaseReference myData = FirebaseDatabase.getInstance().getReference("books");
//        Đọc data từ firebase
        myData.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                arr_books.clear();
                intent = getIntent();
                bookId = intent.getStringExtra("book_id");

                for (DataSnapshot data : snapshot.getChildren()) {
                    Books book = data.getValue(Books.class);

                    if (book != null) {
                        arr_books.add(book);
                        // Nếu id là "book1" thì hiển thị lên
                        if ( book.getBook_id() != null && book.getBook_id().equals(bookId)) {
                            d_name.setText(book.getTitle());
                            d_price.setText(book.getPrice() + " đ");

                            /*current_quantity = book.getQuantity(); // Lưu lại*/
                            d_quantity.setText(String.valueOf(current_quantity));
                            d_description.setText(book.getDescription());
                            url_image = book.getImageUrl();

                            Glide.with(DetailActivity.this)
                                    .load(book.getImageUrl())
                                    .into(detail_image);
                            stock = book.getQuantity();
                        }
                       /* myData.child("book1").setValue(book);*/
                    }
                }
            }


            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        btn_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(current_quantity<stock)
                {
                    current_quantity++;
                    d_quantity.setText(String.valueOf(current_quantity)); // Cập nhật hiển thị
                }
               else {

                    Toast.makeText(DetailActivity.this, "Số lươợng hàng không đủ", Toast.LENGTH_SHORT).show();
                }

                // Cập nhật lên Firebase
                /*FirebaseDatabase.getInstance().getReference("books")
                        .child("book1")
                        .child("quantity")
                        .setValue(current_quantity);*/
            }
        });
        btn_minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(current_quantity>1)
                {
                    current_quantity--;
                    d_quantity.setText(String.valueOf(current_quantity));
                }
            }
        });
        btn_add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(current_quantity==0)
                {
                    Toast.makeText(DetailActivity.this,"Thêm số lượng",Toast.LENGTH_LONG).show();
                    return;
                }
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

                String userId = user.getUid(); // Lấy từ FirebaseAuth nếu có đăng nhập thực tế


                // Lấy URL ảnh từ Firebase hoặc từ thông tin sách
                String imageUrl = "URL của ảnh sách"; // Lấy URL từ Firebase hoặc từ đối tượng book

                // Tạo đối tượng BookInCart với URL ảnh
                Books bookInCart = new Books(
                        bookId,
                        d_name.getText().toString(),
                        d_description.getText().toString(),
                        current_quantity,
                        Double.parseDouble(d_price.getText().toString().replace(" đ", "")),
                        url_image
                );

                // Lấy giỏ hàng hiện tại từ Firebase (nếu có)
                DatabaseReference cartRef = FirebaseDatabase.getInstance().getReference("carts").child(userId);
                cartRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        HashMap<String, Books> bookList = new HashMap<>();

                        if (snapshot.exists()) {
                            Carts cart = snapshot.getValue(Carts.class);
                            if (cart != null && cart.getBooklist() != null) {
                                bookList = cart.getBooklist();
                            }
                        }

                        // Nếu sách đã tồn tại thì cập nhật số lượng
                        if (bookList.containsKey(bookId)) {
                            Books existingBook = bookList.get(bookId);
                            int newQuantity = existingBook.getQuantity() + current_quantity;
                            existingBook.setQuantity(newQuantity);
                            bookList.put(bookId, existingBook); // Cập nhật lại vào danh sách
                        } else {
                            // Nếu chưa có thì thêm mới
                            bookList.put(bookId, bookInCart);
                        }

                        // Lưu lại giỏ hàng
                        Carts updatedCart = new Carts(userId, bookList);
                        cartRef.setValue(updatedCart);

                        Toast.makeText(DetailActivity.this, "Đã thêm vào giỏ", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(DetailActivity.this, "Lỗi khi thêm vào giỏ", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                intent = new Intent(DetailActivity.this, HomeActivity.class);
                startActivity(intent);
                return true;

            } else if (id == R.id.nav_cart) {
                // xử lý Cart
                intent = new Intent(DetailActivity.this,CartsActivity.class);
                startActivity(intent);
                return true;
            } else if (id == R.id.nav_order) {
                intent = new Intent(DetailActivity.this,OrderActivity.class);
                startActivity(intent);
                return true;

            } else if (id == R.id.nav_profile) {

                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(DetailActivity.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Xóa backstack
                startActivity(intent);
                finish();


                return true;
            }


            return false;
        });
        btn_order.setOnClickListener(v -> {
            // Lấy thông tin người dùng
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            Books bookToOrder = new Books(
                    bookId,
                    d_name.getText().toString(),
                    d_description.getText().toString(),
                    current_quantity,
                    Double.parseDouble(d_price.getText().toString().replace(" đ", "")),
                    url_image
            );

            ArrayList<Books> bookList = new ArrayList<>();
            bookList.add(bookToOrder);

            // Tạo Intent và truyền danh sách sách, userId vào PaymentActivity
            Intent paymentIntent = new Intent(DetailActivity.this, PaymentActivity.class);
            paymentIntent.putParcelableArrayListExtra("bookList", bookList);
            paymentIntent.putExtra("user_id", user.getUid());
            startActivity(paymentIntent);
        });


    }
    public  void MyMap(){
        detail_image = findViewById(R.id.detail_image);
        d_name = findViewById(R.id.detail_name);
        d_price = findViewById(R.id.detail_price);
        d_quantity = findViewById(R.id.detail_quantity);
        btn_add = findViewById(R.id.btnAddCart);
        btn_order = findViewById(R.id.btnPaid);
        btn_plus = findViewById(R.id.btn_A_quantity);
        btn_minus = findViewById(R.id.btn_D_quantity);
        d_description = findViewById(R.id.editDescription);
        bottomNav =findViewById(R.id.bottomNav);
    }
}