package com.example.app_sellbooks.Client;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.app_sellbooks.R;

import java.text.BreakIterator;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
    private List<Order> orderList;
    private Context context;

    public OrderAdapter(List<Order> orderList, Context context) {
        this.orderList = orderList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.txtDate.setText("Đặt: " + order.getDateOrder() + "\nNhận: " + order.getDateReceive());
        holder.txtStatus.setText(order.getStatus());
        holder.txtDelivery.setText("Hình thức: " + order.getPaymentMethod());
        holder.txtAddress.setText("Địa chỉ: " + order.getAddress());
        holder.txtTotal.setText("Tổng: " + order.getTotalAmount() + "đ");

        if (!order.getBooklist().isEmpty()) {
            Glide.with(context)
                    .load(order.getBooklist().get(0).getImageUrl())
                    .into(holder.image);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, OrderDetailActivity.class);
            intent.putExtra("order", order);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView txtDate, txtStatus, txtTotal, txtDelivery, txtAddress;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.imgBook);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtDelivery = itemView.findViewById(R.id.txtDelivery);
            txtAddress = itemView.findViewById(R.id.txtAddress);
            txtTotal = itemView.findViewById(R.id.txtTotal);
        }
    }
}
