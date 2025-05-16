package com.example.app_sellbooks.Admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.app_sellbooks.Client.Books;
import com.example.app_sellbooks.Client.Order;
import com.example.app_sellbooks.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class OrderManaAdapter extends BaseAdapter {

    private Context context;
    private List<Order> orderList;
    private List<String> orderKeyList; // Để cập nhật đúng đơn hàng
    private LayoutInflater inflater;

    public OrderManaAdapter(Context context, List<Order> orderList, List<String> orderKeyList) {
        this.context = context;
        this.orderList = orderList;
        this.orderKeyList = orderKeyList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return orderList.size();
    }

    @Override
    public Object getItem(int position) {
        return orderList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class ViewHolder {
        ImageView itemImage;
        TextView itemOrderId, txtName, itemPrice, txtOrderDate;
        Spinner spinnerStatus;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.order_mana_item, parent, false);
            holder = new ViewHolder();
            holder.itemImage = convertView.findViewById(R.id.item_image);
            holder.itemOrderId = convertView.findViewById(R.id.item_orderId);
            holder.txtName = convertView.findViewById(R.id.txt_name);
            holder.itemPrice = convertView.findViewById(R.id.item_price);
            holder.txtOrderDate = convertView.findViewById(R.id.txt_orderDate);
            holder.spinnerStatus = convertView.findViewById(R.id.spinner_status);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Order order = orderList.get(position);

        // Hiển thị sách đầu tiên
        Books firstBook = (order.getBooklist() != null && !order.getBooklist().isEmpty()) ? order.getBooklist().get(0) : null;

        holder.itemOrderId.setText("Mã đơn: " + position);
        holder.txtName.setText(firstBook != null ? firstBook.getTitle() : "Không có sách");
        holder.itemPrice.setText("Tổng: " + order.getTotalAmount() + " đ");
        holder.txtOrderDate.setText("Ngày đặt: " + order.getDateOrder());

        if (firstBook != null && firstBook.getImageUrl() != null) {
            Glide.with(context)
                    .load(firstBook.getImageUrl())
                    .placeholder(R.drawable.book2)
                    .into(holder.itemImage);
        }

        // Setup Spinner trạng thái
        String[] statusOptions = {"Đang xử lý", "Đang giao", "Đã nhận", "Đã hủy"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_spinner_item,
                statusOptions
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.spinnerStatus.setAdapter(statusAdapter);

        // Set giá trị spinner đúng trạng thái hiện tại
        int selectedIndex = 0;
        for (int i = 0; i < statusOptions.length; i++) {
            if (statusOptions[i].equalsIgnoreCase(order.getStatus())) {
                selectedIndex = i;
                break;
            }
        }
        holder.spinnerStatus.setSelection(selectedIndex);

        // Gắn sự kiện Spinner để cập nhật trạng thái lên Firebase
        holder.spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean firstSelection = true;

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (firstSelection) {
                    firstSelection = false;
                    return;
                }

                String newStatus = statusOptions[pos];
                String oldStatus = order.getStatus();

                // Chỉ xử lý nếu status thực sự thay đổi
                if (!newStatus.equalsIgnoreCase(oldStatus)) {
                    order.setStatus(newStatus);

                    String orderId = orderKeyList.get(position);
                    DatabaseReference orderRef = FirebaseDatabase.getInstance()
                            .getReference("orders")
                            .child(orderId)
                            .child("status");

                    orderRef.setValue(newStatus)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(context, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show();

                                // 🔁 Xử lý cập nhật kho hàng
                                if (newStatus.equalsIgnoreCase("Đang giao") && oldStatus.equalsIgnoreCase("Đang xử lý")) {
                                    updateInventory(order.getBooklist(), false); // Giảm kho
                                } else if (newStatus.equalsIgnoreCase("Đã hủy") &&
                                        (oldStatus.equalsIgnoreCase("Đang xử lý") || oldStatus.equalsIgnoreCase("Đang giao"))) {
                                    updateInventory(order.getBooklist(), true); // Hoàn kho
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(context, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                }
            }


            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Không làm gì
            }
        });

        return convertView;
    }
    private void updateInventory(List<Books> bookList, boolean increase) {
        DatabaseReference booksRef = FirebaseDatabase.getInstance().getReference("books");

        for (Books book : bookList) {
            String bookId = book.getBook_id(); // Đảm bảo mỗi sách có thuộc tính id

            int quantityChange = book.getQuantity(); // Số lượng mua

            DatabaseReference bookQtyRef = booksRef.child(bookId).child("quantity");

            bookQtyRef.get().addOnSuccessListener(snapshot -> {
                Integer currentQty = snapshot.getValue(Integer.class);
                if (currentQty != null) {
                    int updatedQty = increase ? (currentQty + quantityChange) : (currentQty - quantityChange);
                    if (updatedQty < 0) updatedQty = 0;

                    bookQtyRef.setValue(updatedQty);
                }
            });
        }
    }

}
