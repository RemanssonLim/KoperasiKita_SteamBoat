package com.example.demokoperasikita.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.CartItem;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.example.demokoperasikita.utils.ImageLoader;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnCartActionListener {
        void onQtyChange(CartItem item, int jumlah);
        void onRemove(CartItem item);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final OnCartActionListener listener;

    public CartAdapter(OnCartActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItem> data) {
        items.clear();

        if (data != null) {
            for (CartItem item : data) {
                if (item != null) items.add(item);
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);

        String gambar = item.getGambarUrl();

        if (gambar != null && !gambar.trim().isEmpty()) {
            holder.ivPhoto.setVisibility(View.VISIBLE);
            holder.ivFallback.setVisibility(View.GONE);
            ImageLoader.load(holder.ivPhoto, gambar);
        } else {
            holder.ivPhoto.setVisibility(View.GONE);
            holder.ivFallback.setVisibility(View.VISIBLE);
        }

        holder.tvName.setText(safe(item.getNama(), "Produk"));
        holder.tvSeller.setText(
                safe(item.getLapak(), "Lapak") + " · " + safe(item.getPenjual(), "Penjual"));
        holder.tvPrice.setText(KoperasiDemoRepository.formatRupiah(item.getHarga()));
        holder.tvQty.setText(String.valueOf(item.getJumlah()));
        holder.tvSubtotal.setText(KoperasiDemoRepository.formatRupiah(item.getSubtotal()));

        holder.btnMinus.setOnClickListener(v -> {
            if (listener == null) return;
            listener.onQtyChange(item, item.getJumlah() - 1);
        });

        holder.btnPlus.setOnClickListener(v -> {
            if (listener == null) return;
            listener.onQtyChange(item, item.getJumlah() + 1);
        });

        holder.btnRemove.setOnClickListener(v -> {
            if (listener != null) listener.onRemove(item);
        });
    }

    private String safe(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        ImageView ivFallback;
        TextView tvName;
        TextView tvSeller;
        TextView tvPrice;
        TextView tvQty;
        TextView tvSubtotal;

        MaterialButton btnMinus;
        MaterialButton btnPlus;
        MaterialButton btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            ivPhoto = itemView.findViewById(R.id.ivCartPhoto);
            ivFallback = itemView.findViewById(R.id.ivCartFallback);
            tvName = itemView.findViewById(R.id.tvCartName);
            tvSeller = itemView.findViewById(R.id.tvCartSeller);
            tvPrice = itemView.findViewById(R.id.tvCartPrice);
            tvQty = itemView.findViewById(R.id.tvCartQty);
            tvSubtotal = itemView.findViewById(R.id.tvCartSubtotal);
            btnMinus = itemView.findViewById(R.id.btnCartMinus);
            btnPlus = itemView.findViewById(R.id.btnCartPlus);
            btnRemove = itemView.findViewById(R.id.btnCartRemove);
        }
    }
}
