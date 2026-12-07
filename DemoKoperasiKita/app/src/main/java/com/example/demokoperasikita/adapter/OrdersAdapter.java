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

public class OrdersAdapter extends
        RecyclerView.Adapter<OrdersAdapter.ViewHolder> {

    public interface OnCompleteClickListener {

        void onCompleteClick(Order order);
    }

    private final List<Order> orders =
            new ArrayList<>();

    private String currentUserId;

    private final OnCompleteClickListener listener;

    // CONSTRUCTOR

    public OrdersAdapter(
            String currentUserId,
            OnCompleteClickListener listener
    ) {

        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    // UPDATE USER

    public void setCurrentUserId(String userId) {

        this.currentUserId = userId;

        notifyDataSetChanged();
    }

    // UPDATE PESANAN

    public void setOrders(List<Order> newOrders) {

        orders.clear();

        if (newOrders != null) {

            for (Order order : newOrders) {

                if (order != null) {

                    orders.add(order);
                }
            }
        }

        notifyDataSetChanged();
    }

    // CREATE VIEW HOLDER

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_order,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    // BIND DATA

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        Order order = orders.get(position);

        boolean isBuyer =
                currentUserId != null
                        && !currentUserId.isEmpty()
                        && currentUserId.equals(
                        order.getBuyerId()
                );

        holder.tvOrderId.setText(
                "ID: " + order.getId()
        );

        holder.tvOrderRole.setText(
                isBuyer
                        ? "Pembelian Saya"
                        : "Informasi Pesanan"
        );

        holder.tvOrderTitle.setText(
                safeText(
                        order.getItemTitle(),
                        "Pesanan Marketplace"
                )
        );

        holder.tvOrderParties.setText(

                "Pembeli: "
                        + safeText(
                        order.getBuyerName(),
                        "—"
                )

                        + "\nPenjual: "
                        + safeText(
                        order.getSellerName(),
                        "—"
                )
        );

        holder.tvOrderTotal.setText(
                KoperasiDemoRepository.formatRupiah(
                        order.getTotalPrice()
                )
        );

        // RESET TOMBOL SEBELUM BIND

        holder.btnCompleteOrder.setVisibility(
                View.GONE
        );

        holder.btnCompleteOrder.setOnClickListener(null);

        String status = order.getStatus();

        // PESANAN SELESAI

        if ("SELESAI".equals(status)) {

            holder.tvOrderStatus.setText("Selesai");

            holder.tvOrderStatus.setBackgroundResource(
                    R.drawable.bg_badge_green
            );

            holder.tvOrderStatus.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_success
                    )
            );

            holder.tvOrderEscrowInfo.setText(
                    "Pesanan selesai. Dana telah "
                            + "diteruskan kepada penjual."
            );

            holder.tvOrderEscrowInfo.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_success
                    )
            );

            // DANA TERTAHAN

        } else if ("DIBAYAR_TERTAHAN".equals(status)) {

            holder.tvOrderStatus.setText(
                    "Dana Tertahan"
            );

            holder.tvOrderStatus.setBackgroundResource(
                    R.drawable.bg_badge_yellow
            );

            holder.tvOrderStatus.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_pending
                    )
            );

            holder.tvOrderEscrowInfo.setText(

                    isBuyer

                            ? "Dana berada dalam Escrow. "
                            + "Konfirmasi setelah pesanan diterima."

                            : "Menunggu konfirmasi "
                            + "penyelesaian dari pembeli."
            );

            holder.tvOrderEscrowInfo.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_teal
                    )
            );

            // HANYA PEMBELI YANG BOLEH
            // MENYELESAIKAN PESANAN

            if (isBuyer) {

                holder.btnCompleteOrder.setVisibility(
                        View.VISIBLE
                );

                holder.btnCompleteOrder
                        .setOnClickListener(v -> {

                            int index =
                                    holder.getBindingAdapterPosition();

                            if (index == RecyclerView.NO_POSITION
                                    || index >= orders.size()) {

                                return;
                            }

                            Order selectedOrder =
                                    orders.get(index);

                            if (listener != null
                                    && currentUserId != null
                                    && currentUserId.equals(
                                    selectedOrder.getBuyerId()
                            )
                                    && "DIBAYAR_TERTAHAN".equals(
                                    selectedOrder.getStatus()
                            )) {

                                listener.onCompleteClick(
                                        selectedOrder
                                );
                            }
                        });
            }

        } else {

            // STATUS LAIN YANG BELUM DIKENALI

            holder.tvOrderStatus.setText(
                    safeText(status, "Tidak Diketahui")
                            .replace("_", " ")
            );

            holder.tvOrderStatus.setBackgroundResource(
                    R.drawable.bg_kk_info
            );

            holder.tvOrderStatus.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_teal
                    )
            );

            holder.tvOrderEscrowInfo.setText(
                    "Periksa status pesanan."
            );

            holder.tvOrderEscrowInfo.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_text_secondary
                    )
            );
        }
    }

    // HELPER

    private String safeText(
            String value,
            String fallback
    ) {

        return value == null
                || value.trim().isEmpty()

                ? fallback
                : value;
    }

    @Override
    public int getItemCount() {

        return orders.size();
    }

    // VIEW HOLDER

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvOrderId;
        TextView tvOrderRole;
        TextView tvOrderTitle;
        TextView tvOrderStatus;
        TextView tvOrderParties;
        TextView tvOrderTotal;
        TextView tvOrderEscrowInfo;

        MaterialButton btnCompleteOrder;

        public ViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            tvOrderId = itemView.findViewById(
                    R.id.tvOrderId
            );

            tvOrderRole = itemView.findViewById(
                    R.id.tvOrderRole
            );

            tvOrderTitle = itemView.findViewById(
                    R.id.tvOrderTitle
            );

            tvOrderStatus = itemView.findViewById(
                    R.id.tvOrderStatus
            );

            tvOrderParties = itemView.findViewById(
                    R.id.tvOrderParties
            );

            tvOrderTotal = itemView.findViewById(
                    R.id.tvOrderTotal
            );

            tvOrderEscrowInfo = itemView.findViewById(
                    R.id.tvOrderEscrowInfo
            );

            btnCompleteOrder = itemView.findViewById(
                    R.id.btnCompleteOrder
            );
        }
    }
}