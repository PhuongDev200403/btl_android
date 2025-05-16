package com.example.app_sellbooks.Admin;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageButton btn_menu;
    private NavigationView navigationView;
    private Button btnSubmit;

    private Spinner spinnerTimeFilter;
    private TextView tvTotalRevenue;
    private RecyclerView rvBestSellingProducts;
    private Spinner spinnerDetail;
    private int selectedDetailValue; // Giá trị ngày/tháng/năm được chọn
    private EditText etDetailInput;
    private ProductStatAdapter productStatAdapter;
    private List<ProductStat> productList = new ArrayList<>();

    private DatabaseReference ordersRef;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        drawerLayout = findViewById(R.id.main);
        btn_menu = findViewById(R.id.btn_menu);
        navigationView = findViewById(R.id.nv_admin);

        spinnerTimeFilter = findViewById(R.id.spinner_time_filter);
        tvTotalRevenue = findViewById(R.id.tv_total_revenue);
        rvBestSellingProducts = findViewById(R.id.rv_best_selling_products);
        btnSubmit = findViewById(R.id.btn_submit);

        rvBestSellingProducts.setLayoutManager(new LinearLayoutManager(this));
        productStatAdapter = new ProductStatAdapter(productList);
        rvBestSellingProducts.setAdapter(productStatAdapter);

        etDetailInput = findViewById(R.id.et_custom_time); // ánh xạ EditText nhập ngày/tháng/năm
        etDetailInput.setVisibility(View.GONE); // ẩn mặc định

        btn_menu.setOnClickListener(v -> drawerLayout.open());

//        navigationView.setNavigationItemSelectedListener(item -> {
//            drawerLayout.close();
//            return true;
//        });
        navigationView.setNavigationItemSelectedListener(new NavigationHandler(this));


        btnSubmit.setOnClickListener(v -> {
            int selectedFilter = spinnerTimeFilter.getSelectedItemPosition();
            loadStatistics(selectedFilter);
        });

        ordersRef = FirebaseDatabase.getInstance().getReference("orders");

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.time_filter_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTimeFilter.setAdapter(adapter);

        spinnerTimeFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0:
                        etDetailInput.setHint("Nhập ngày (dd-MM-yyyy)");
                        break;
                    case 1:
                        etDetailInput.setHint("Nhập tháng (MM-yyyy)");
                        break;
                    case 2:
                        etDetailInput.setHint("Nhập năm (yyyy)");
                        break;
                }
                etDetailInput.setVisibility(View.VISIBLE);
                // Không gọi loadStatistics ở đây
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerTimeFilter.setSelection(0);
    }

    private void loadStatistics(int filterType) {
        String input = etDetailInput.getText().toString().trim();
        int year = -1, month = -1, day = -1;
        final int finalYear, finalMonth, finalDay;

        try {
            if (filterType == 0) { // Ngày
                String[] parts = input.split("-");
                if (parts.length == 3) {
                    day = Integer.parseInt(parts[0]);
                    month = Integer.parseInt(parts[1]);
                    year = Integer.parseInt(parts[2]);
                } else {
                    tvTotalRevenue.setText("Nhập ngày đúng định dạng dd-MM-yyyy");
                    return;
                }
            } else if (filterType == 1) { // Tháng
                String[] parts = input.split("-");
                if (parts.length == 2) {
                    month = Integer.parseInt(parts[0]);
                    year = Integer.parseInt(parts[1]);
                } else {
                    tvTotalRevenue.setText("Nhập tháng đúng định dạng MM-yyyy");
                    return;
                }
            } else if (filterType == 2) { // Năm
                if (input.length() == 4) {
                    year = Integer.parseInt(input);
                } else {
                    tvTotalRevenue.setText("Nhập năm đúng định dạng yyyy");
                    return;
                }
            }

            finalYear = year;
            finalMonth = month;
            finalDay = day;
        } catch (Exception e) {
            e.printStackTrace();
            tvTotalRevenue.setText("Định dạng thời gian không hợp lệ");
            return;
        }

        ordersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        double totalRevenue = 0;
                        Map<String, ProductStat> productMap = new HashMap<>();

                        for (DataSnapshot orderSnap : snapshot.getChildren()) {
//                            // Kiểm tra status
                            String status = orderSnap.child("status").getValue(String.class);
                            if (status == null || !status.toLowerCase().contains("đã nhận")) {
                                continue;
                            }

                            String dateOrder = orderSnap.child("dateOrder").getValue(String.class);
                            if (dateOrder == null) continue;

                            if (!isDateMatch(dateOrder, filterType, finalYear, finalMonth, finalDay))
                                continue;

                            // Tổng doanh thu đơn hàng
                            Double orderTotal = orderSnap.child("totalAmount").getValue(Double.class);
                            if (orderTotal != null) totalRevenue += orderTotal;

                            // Lấy booklist
                            // Xử lý cả 2 trường hợp: có booklist và không có booklist
//                            DataSnapshot booklistSnap = orderSnap.child("booklist");
//                            if (booklistSnap.exists()) {
//                                for (DataSnapshot bookSnap : booklistSnap.getChildren()) {
//                                    String productId = bookSnap.child("book_id").getValue(String.class);
//                                    if (productId == null) {
//                                        productId = bookSnap.getKey(); // Sử dụng key tự động của Firebase
//                                    }
//                                    String productName = bookSnap.child("title").getValue(String.class);
//                                    Long quantityLong = bookSnap.child("quantity").getValue(Long.class);
//                                    Double price = bookSnap.child("price").getValue(Double.class); // giả sử có trường price
//
//                                    int quantity = quantityLong != null ? quantityLong.intValue() : 0;
//                                    double productRevenue = (price != null) ? price * quantity : 0;
//                                  int quantity = quantityLong.intValue();
//                                  double productRevenue = price * quantity;
//                                    if (productName == null || quantityLong == null || price == null) continue;
//                                    int quantity = quantityLong.intValue();
//                                    double productRevenue = price * quantity;
//
//                                    if (productMap.containsKey(productId)) {
//                                        ProductStat ps = productMap.get(productId);
//                                        ps.setSoldQuantity(ps.getSoldQuantity() + quantity);
//                                        ps.setRevenue(ps.getRevenue() + productRevenue);
//                                    } else {
//                                        ProductStat ps = new ProductStat(productId, productName, quantity, productRevenue);
//                                        productMap.put(productId, ps);
//                                    }
//                                }
//                            }

                            if (orderSnap.hasChild("booklist")) {
                                // Đơn hàng nhiều sản phẩm
//                                DataSnapshot booklistSnap = orderSnap.child("booklist");
                                for (DataSnapshot bookSnap : orderSnap.child("booklist").getChildren()) {
                                    processProduct(bookSnap, productMap);
                                }
                            } else if (orderSnap.hasChild("title")) {
                                // Đơn hàng đơn sản phẩm (như "Sách Tiếng Trung")
                                processProduct(orderSnap, productMap);
                            }
                        }

                        // Chuyển sang list, sắp xếp theo số lượng bán giảm dần
                        productList.clear();
                        productList.addAll(productMap.values());
                        Collections.sort(productList, (p1, p2) -> p2.getSoldQuantity() - p1.getSoldQuantity());

                        // Cập nhật UI
                        tvTotalRevenue.setText("Tổng doanh thu: " + String.format("%,.0f", totalRevenue) + " VND");
                        productStatAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        tvTotalRevenue.setText("Lỗi kết nối Firebase");
                    }
                });
    }


    private void processProduct(DataSnapshot productSnap, Map<String, ProductStat> productMap) {
        String productName = productSnap.child("title").getValue(String.class);
        Long quantityLong = productSnap.child("quantity").getValue(Long.class);
        Double price = productSnap.child("price").getValue(Double.class);

        // Kiểm tra dữ liệu hợp lệ
        if (productName == null || quantityLong == null || price == null) {
            Log.w("StatDebug", "Thiếu dữ liệu sản phẩm: " + productSnap.getKey());
            return;
        }

        int quantity = quantityLong.intValue();
        double productRevenue = price * quantity;

        // Dùng productName làm key để gộp thống kê các sản phẩm cùng tên
        String productKey = productName;

        if (productMap.containsKey(productKey)) {
            ProductStat ps = productMap.get(productKey);
            ps.setSoldQuantity(ps.getSoldQuantity() + quantity);
            ps.setRevenue(ps.getRevenue() + productRevenue);
        } else {
            ProductStat ps = new ProductStat(productKey, productName, quantity, productRevenue);
            productMap.put(productKey, ps);
        }
    }


    private boolean isDateMatch(String dateOrder, int filterType, int year, int month, int day) {
        if (dateOrder == null) return false;
        String[] parts = dateOrder.split("-");
        if (parts.length < 3) return false;

        int y = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        int d = Integer.parseInt(parts[2]);

        switch (filterType) {
            case 0: // Ngày
                return y == year && m == month && d == day;
            case 1: // Tháng
                return y == year && m == month;
            case 2: // Năm
                return y == year;
            default:
                return false;
        }
    }
}
