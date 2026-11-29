package com.example.demokoperasikita.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.Loan;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LoansAdapter extends RecyclerView.Adapter<LoansAdapter.ViewHolder> {

    public interface OnLoanActionListener {
        void onPayInstallment(Loan loan);
        void onSimulateOverdue(Loan loan);
    }

    private final List<Loan> loans = new ArrayList<>();
    private final OnLoanActionListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    public LoansAdapter(OnLoanActionListener listener) {
        this.listener = listener;
    }

    public void setLoans(List<Loan> newLoans) {
        loans.clear();
        if (newLoans != null) loans.addAll(newLoans);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_loan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Loan loan = loans.get(position);
        holder.tvLoanTierTitle.setText("Pinjaman Tier " + loan.getTier() + " — " + KoperasiDemoRepository.formatRupiah(loan.getAmount()));

        double ratePct = loan.getInterestRate() * 100.0;
        holder.tvLoanSummary.setText("Tenor: " + loan.getTenorMonths() + " Bln • Bunga: " + ratePct + "%/bln • Cicilan: "
                + KoperasiDemoRepository.formatRupiah(loan.getMonthlyInstallment()) + "/bln");

        holder.tvLoanRemaining.setText("Sisa Tagihan: " + KoperasiDemoRepository.formatRupiah(loan.getRemainingAmount()));
        holder.tvLoanDueInfo.setText("Jatuh Tempo: " + dateFormat.format(new Date(loan.getDueDate()))
                + " (Grace Period s/d " + dateFormat.format(new Date(loan.getGracePeriodEndDate())) + ")");

        if (loan.getDaysOverdue() > 0 && loan.getAccumulatedFine() > 0) {
            holder.tvLoanFineInfo.setVisibility(View.VISIBLE);
            holder.tvLoanFineInfo.setText("⚠️ Telat " + loan.getDaysOverdue() + " Hari • Denda: "
                    + KoperasiDemoRepository.formatRupiah(loan.getAccumulatedFine())
                    + " (Max Cap: " + KoperasiDemoRepository.formatRupiah(loan.getMaxFineCapAmount()) + ")");
        } else {
            holder.tvLoanFineInfo.setVisibility(View.GONE);
        }

        String status = loan.getStatus();
        holder.tvLoanStatusBadge.setText(status);

        if ("AKTIF".equals(status)) {
            holder.tvLoanStatusBadge.setBackgroundResource(R.drawable.bg_badge_green);
            holder.tvLoanStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_green));
            holder.layoutLoanActions.setVisibility(View.VISIBLE);

            holder.btnPayInstallment.setOnClickListener(v -> {
                if (listener != null) listener.onPayInstallment(loan);
            });
            holder.btnSimulateOverdue.setOnClickListener(v -> {
                if (listener != null) listener.onSimulateOverdue(loan);
            });
        } else if ("MENUNGGU_PERSETUJUAN".equals(status)) {
            holder.tvLoanStatusBadge.setBackgroundResource(R.drawable.bg_badge_yellow);
            holder.tvLoanStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_yellow));
            holder.layoutLoanActions.setVisibility(View.GONE);
        } else {
            holder.tvLoanStatusBadge.setBackgroundResource(R.drawable.bg_badge_green);
            holder.tvLoanStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary));
            holder.layoutLoanActions.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return loans.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvLoanTierTitle, tvLoanStatusBadge, tvLoanSummary, tvLoanRemaining, tvLoanDueInfo, tvLoanFineInfo;
        LinearLayout layoutLoanActions;
        MaterialButton btnPayInstallment, btnSimulateOverdue;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLoanTierTitle = itemView.findViewById(R.id.tvLoanTierTitle);
            tvLoanStatusBadge = itemView.findViewById(R.id.tvLoanStatusBadge);
            tvLoanSummary = itemView.findViewById(R.id.tvLoanSummary);
            tvLoanRemaining = itemView.findViewById(R.id.tvLoanRemaining);
            tvLoanDueInfo = itemView.findViewById(R.id.tvLoanDueInfo);
            tvLoanFineInfo = itemView.findViewById(R.id.tvLoanFineInfo);
            layoutLoanActions = itemView.findViewById(R.id.layoutLoanActions);
            btnPayInstallment = itemView.findViewById(R.id.btnPayInstallment);
            btnSimulateOverdue = itemView.findViewById(R.id.btnSimulateOverdue);
        }
    }
}
