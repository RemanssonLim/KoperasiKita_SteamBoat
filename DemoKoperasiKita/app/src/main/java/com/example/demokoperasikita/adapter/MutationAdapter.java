package com.example.demokoperasikita.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.Mutation;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MutationAdapter extends RecyclerView.Adapter<MutationAdapter.ViewHolder> {

    private final List<Mutation> mutations = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm", new Locale("in", "ID"));

    public void setMutations(List<Mutation> newMutations) {
        mutations.clear();
        if (newMutations != null) mutations.addAll(newMutations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mutation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Mutation m = mutations.get(position);
        holder.tvMutationDesc.setText(m.getDescription());
        holder.tvMutationDate.setText(dateFormat.format(new Date(m.getTimestamp())));

        boolean isCredit = "TOPUP".equals(m.getType()) || "ESCROW_RELEASE".equals(m.getType()) || "LOAN_DISBURSE".equals(m.getType()) || "RESIGN_REFUND".equals(m.getType());

        String prefix = isCredit ? "+ " : "- ";
        holder.tvMutationAmount.setText(prefix + KoperasiDemoRepository.formatRupiah(m.getAmount()));

        if (isCredit) {
            holder.tvMutationAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_green));
        } else {
            holder.tvMutationAmount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_red));
        }
    }

    @Override
    public int getItemCount() {
        return mutations.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMutationDesc, tvMutationDate, tvMutationAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMutationDesc = itemView.findViewById(R.id.tvMutationDesc);
            tvMutationDate = itemView.findViewById(R.id.tvMutationDate);
            tvMutationAmount = itemView.findViewById(R.id.tvMutationAmount);
        }
    }
}
