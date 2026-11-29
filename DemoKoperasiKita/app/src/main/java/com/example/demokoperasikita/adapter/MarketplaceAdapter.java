package com.example.demokoperasikita.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.MarketplaceItem;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MarketplaceAdapter extends RecyclerView.Adapter<MarketplaceAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(MarketplaceItem item);
    }

    private final List<MarketplaceItem> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public MarketplaceAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<MarketplaceItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_marketplace, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MarketplaceItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategory());
        holder.tvDescription.setText(item.getDescription());
        holder.tvSeller.setText("Penjual: " + item.getSellerName());

        String priceText = KoperasiDemoRepository.formatRupiah(item.getPrice());
        if (item.getRentalUnit() != null && !item.getRentalUnit().isEmpty()) {
            priceText += " / " + item.getRentalUnit().toLowerCase();
            holder.btnBuy.setText("SEWA SEKARANG");
        } else {
            holder.btnBuy.setText("BELI SEKARANG");
        }
        holder.tvPrice.setText(priceText);

        if (item.isFestivalItem()) {
            holder.tvFestivalBadge.setVisibility(View.VISIBLE);
        } else {
            holder.tvFestivalBadge.setVisibility(View.GONE);
        }

        holder.btnBuy.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFestivalBadge, tvCategory, tvTitle, tvDescription, tvPrice, tvSeller;
        MaterialButton btnBuy;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFestivalBadge = itemView.findViewById(R.id.tvFestivalBadge);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvSeller = itemView.findViewById(R.id.tvSeller);
            btnBuy = itemView.findViewById(R.id.btnBuy);
        }
    }
}
