package com.example.demokoperasikita.ui.demo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.Loan;
import com.example.demokoperasikita.model.TopUpRequest;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class DemoSimulatorBottomSheet extends BottomSheetDialogFragment {

    private KoperasiDemoRepository repository;
    private LinearLayout containerKycItems, containerTopUpItems, containerLoanItems;
    private TextView tvKycCount, tvTopUpCount, tvLoansCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_demo_simulator, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        containerKycItems = view.findViewById(R.id.containerKycItems);
        containerTopUpItems = view.findViewById(R.id.containerTopUpItems);
        containerLoanItems = view.findViewById(R.id.containerLoanItems);

        tvKycCount = view.findViewById(R.id.tvKycCount);
        tvTopUpCount = view.findViewById(R.id.tvTopUpCount);
        tvLoansCount = view.findViewById(R.id.tvLoansCount);

        view.findViewById(R.id.btnRunCron).setOnClickListener(v -> {
            repository.runAutoDebitCron();
            Toast.makeText(requireContext(), "Cron Auto-Debit Iuran Bulanan Rp 11.000 Berhasil Dieksekusi!", Toast.LENGTH_SHORT).show();
            dismiss();
        });

        view.findViewById(R.id.btnAdvanceTime).setOnClickListener(v -> {
            repository.advanceAccountAge(31);
            Toast.makeText(requireContext(), "Umur akun aktif berhasil dimajukan +31 hari!", Toast.LENGTH_SHORT).show();
            dismiss();
        });

        observeData();
    }

    private void observeData() {
        repository.getPendingKycUsers().observe(getViewLifecycleOwner(), this::renderKycList);
        repository.getPendingTopUps().observe(getViewLifecycleOwner(), this::renderTopUpList);
        repository.getPendingLoans().observe(getViewLifecycleOwner(), this::renderLoanList);
    }

    private void renderKycList(List<User> users) {
        containerKycItems.removeAllViews();
        if (users == null || users.isEmpty()) {
            tvKycCount.setText("Antrean: 0 user (Tidak ada antrean)");
            return;
        }

        tvKycCount.setText("Antrean: " + users.size() + " user menunggu verifikasi");
        for (User u : users) {
            View itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_admin_queue, containerKycItems, false);
            TextView tvTitle = itemView.findViewById(R.id.tvTitle);
            TextView tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            MaterialButton btnApprove = itemView.findViewById(R.id.btnApprove);
            MaterialButton btnReject = itemView.findViewById(R.id.btnReject);

            tvTitle.setText(u.getNama() + " (" + u.getKategori() + ")");
            tvSubtitle.setText("Status: " + u.getStatusVerifikasi() + " | NIK: " + (u.getNik() != null ? u.getNik() : "-"));

            btnApprove.setOnClickListener(v -> {
                if ("MENUNGGU_UPGRADE".equals(u.getStatusVerifikasi())) {
                    repository.approveCategoryUpgrade(u.getId());
                } else {
                    repository.approveKyc(u.getId());
                }
                Toast.makeText(requireContext(), "Verifikasi disetujui untuk " + u.getNama(), Toast.LENGTH_SHORT).show();
            });

            btnReject.setOnClickListener(v -> {
                repository.rejectKyc(u.getId(), "Dokumen kurang jelas/tidak valid");
                Toast.makeText(requireContext(), "Verifikasi ditolak untuk " + u.getNama(), Toast.LENGTH_SHORT).show();
            });

            containerKycItems.addView(itemView);
        }
    }

    private void renderTopUpList(List<TopUpRequest> list) {
        containerTopUpItems.removeAllViews();
        if (list == null || list.isEmpty()) {
            tvTopUpCount.setText("Antrean: 0 transaksi (Tidak ada antrean)");
            return;
        }

        tvTopUpCount.setText("Antrean: " + list.size() + " transaksi Top-Up");
        for (TopUpRequest r : list) {
            View itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_admin_queue, containerTopUpItems, false);
            TextView tvTitle = itemView.findViewById(R.id.tvTitle);
            TextView tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            MaterialButton btnApprove = itemView.findViewById(R.id.btnApprove);
            MaterialButton btnReject = itemView.findViewById(R.id.btnReject);
            btnReject.setVisibility(View.GONE);

            tvTitle.setText("Top-Up " + KoperasiDemoRepository.formatRupiah(r.getAmount()));
            tvSubtitle.setText("User: " + r.getUserName() + " | Bukti: Ada");

            btnApprove.setOnClickListener(v -> {
                repository.approveTopUp(r.getId());
                Toast.makeText(requireContext(), "Top-Up disetujui! Saldo berhasil ditambahkan.", Toast.LENGTH_SHORT).show();
            });

            containerTopUpItems.addView(itemView);
        }
    }

    private void renderLoanList(List<Loan> list) {
        containerLoanItems.removeAllViews();
        if (list == null || list.isEmpty()) {
            tvLoansCount.setText("Antrean: 0 pengajuan (Tidak ada antrean)");
            return;
        }

        tvLoansCount.setText("Antrean: " + list.size() + " pengajuan pinjaman");
        for (Loan l : list) {
            View itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_admin_queue, containerLoanItems, false);
            TextView tvTitle = itemView.findViewById(R.id.tvTitle);
            TextView tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            MaterialButton btnApprove = itemView.findViewById(R.id.btnApprove);
            MaterialButton btnReject = itemView.findViewById(R.id.btnReject);
            btnReject.setVisibility(View.GONE);

            tvTitle.setText("Pinjaman Tier " + l.getTier() + " (" + KoperasiDemoRepository.formatRupiah(l.getAmount()) + ")");
            tvSubtitle.setText("Mahasiswa: " + l.getUserName() + " | Tenor: " + l.getTenorMonths() + " Bln");

            btnApprove.setOnClickListener(v -> {
                repository.approveLoan(l.getId());
                Toast.makeText(requireContext(), "Pinjaman disetujui Kepala Koperasi! Dana cair ke saldo.", Toast.LENGTH_SHORT).show();
            });

            containerLoanItems.addView(itemView);
        }
    }
}
