package com.example.demokoperasikita.ui.wallet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.button.MaterialButton;

public class ResignFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private TextView tvAccountAgeText, tvPenaltyStatus, tvRefundBreakdown, tvTotalRefund;
    private MaterialButton btnSubmitResign;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_resign, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        tvAccountAgeText = view.findViewById(R.id.tvAccountAgeText);
        tvPenaltyStatus = view.findViewById(R.id.tvPenaltyStatus);
        tvRefundBreakdown = view.findViewById(R.id.tvRefundBreakdown);
        tvTotalRefund = view.findViewById(R.id.tvTotalRefund);
        btnSubmitResign = view.findViewById(R.id.btnSubmitResign);

        btnSubmitResign.setOnClickListener(v -> handleSubmitResign());

        observeCurrentUser();
    }

    private void observeCurrentUser() {
        repository.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;

            long ageDays = user.getAccountAgeDays();
            tvAccountAgeText.setText("Umur Akun Terverifikasi: " + ageDays + " Hari");

            int penalty = (ageDays < 30) ? 30 : 0;
            if (penalty > 0) {
                tvPenaltyStatus.setText("Pinalti Resign Dini: 30% (Kena Pinalti Rp 7.500)");
                tvPenaltyStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_red));
            } else {
                tvPenaltyStatus.setText("Pinalti Resign: 0% (Bebas Pinalti >= 30 Hari)");
                tvPenaltyStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_green));
            }

            double depositRefund = (penalty > 0) ? (user.getUangJaminan() * 0.70) : user.getUangJaminan();
            double simpananRefund = user.getSimpananWajib();
            double saldoRefund = user.getSaldoAktif();
            double totalRefund = depositRefund + simpananRefund + saldoRefund;

            String breakdown = "• Pencairan Jaminan (25k - pinalti " + penalty + "%): " + KoperasiDemoRepository.formatRupiah(depositRefund) + "\n" +
                    "• Pencairan Simpanan Wajib (100%): " + KoperasiDemoRepository.formatRupiah(simpananRefund) + "\n" +
                    "• Pencairan Saldo Aktif (100%): " + KoperasiDemoRepository.formatRupiah(saldoRefund);
            tvRefundBreakdown.setText(breakdown);

            tvTotalRefund.setText("Estimasi Total Pencairan: " + KoperasiDemoRepository.formatRupiah(totalRefund));
        });
    }

    private void handleSubmitResign() {
        String err = repository.checkResignEligibility();
        if (err != null) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Resign Ditolak Sistem")
                    .setMessage(err)
                    .setPositiveButton("Saya Mengerti", null)
                    .show();
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Pengunduran Diri")
                .setMessage("Apakah Anda yakin ingin keluar dari keanggotaan KoperasiKita? Setelah disetujui, akun Anda akan dikembalikan ke status BELUM_VERIF dan dana jaminan + simpanan akan dicairkan.")
                .setPositiveButton("Ya, Ajukan Resign", (dialog, which) -> {
                    repository.submitResign();
                    Toast.makeText(requireContext(), "Pengajuan Resign berhasil dikirim! Menunggu persetujuan Admin.", Toast.LENGTH_LONG).show();
                    Navigation.findNavController(requireView()).navigateUp();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
