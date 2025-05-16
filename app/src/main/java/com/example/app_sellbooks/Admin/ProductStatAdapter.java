package com.example.app_sellbooks.Admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_sellbooks.R;

import java.util.List;

public class ProductStatAdapter extends RecyclerView.Adapter<ProductStatAdapter.ViewHolder> {
    private List<ProductStat> productStats;

    public ProductStatAdapter(List<ProductStat> productStats) {
        this.productStats = productStats;
    }

    @NonNull
    @Override
    public ProductStatAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product_stat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductStatAdapter.ViewHolder holder, int position) {
        ProductStat product = productStats.get(position);
        holder.tvName.setText(product.getName());
        holder.tvQuantity.setText("Số lượng bán: " + product.getSoldQuantity());
        holder.tvRevenue.setText("Doanh thu: " + String.format("%,.0f", product.getRevenue()) + " VND");
    }

    @Override
    public int getItemCount() {
        return productStats.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvQuantity, tvRevenue;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvQuantity = itemView.findViewById(R.id.tv_product_quantity);
            tvRevenue = itemView.findViewById(R.id.tv_product_revenue);
        }
    }
}
