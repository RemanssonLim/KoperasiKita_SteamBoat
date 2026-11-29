package com.example.demokoperasikita.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.Order;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.ViewHolder> {

    public interface OnCompleteClickListener {
        void onCompleteClick(Order order);
    }

    private final List<Order> orders = new ArrayList<>();
    private final String currentUserId;
    private final OnCompleteClickListener listener;

    public OrdersAdapter(String currentUserId, OnCompleteClickListener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setOrders(List<Order> newOrders) {
        orders.clear();
        if (newOrders != null) orders.addAll(newOrders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvOrderTitle.setText(order.getItemTitle());
        holder.tvOrderParties.setText("Pembeli: " + order.getBuyerName() + " • Penjual: " + order.getSellerName());
        holder.tvOrderTotal.setText("Total: " + KoperasiDemoRepository.formatRupiah(order.getTotalPrice()));

        String status = order.getStatus();
        holder.tvOrderStatus.setText(status);

        if ("SELESAI".equals(status)) {
            holder.tvOrderStatus.setBackgroundResource(R.drawable.bg_badge_green);
            holder.tvOrderStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_green));
            holder.btnCompleteOrder.setVisibility(View.GONE);
        } else {
            holder.tvOrderStatus.setBackgroundResource(R.drawable.bg_badge_yellow);
            holder.tvOrderStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_yellow));

            // Only buyer can complete order
            if (currentUserId != null && currentUserId.equals(order.getBuyerId())) {
                holder.btnCompleteOrder.setVisibility(View.VISIBLE);
                holder.btnCompleteOrder.setOnClickListener(v -> {
                    if (listener != null) listener.onCompleteClick(order);
                });
            } else {
                holder.btnCompleteOrder.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderTitle, tvOrderStatus, tvOrderParties, tvOrderTotal;
        MaterialButton btnCompleteOrder;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderTitle = itemView.findViewById(R.id.tvOrderTitle);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderParties = itemView.findViewById(R.id.tvOrderParties);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            btnCompleteOrder = itemView.findViewById(R.id.btnCompleteOrder);
        }
    }
}
