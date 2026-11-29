package com.example.demokoperasikita.ui.loans;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.adapter.LoansAdapter;
import com.example.demokoperasikita.model.Loan;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class LoansFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private MaterialCardView cardLockedView;
    private LinearLayout containerLoansContent;
    private TextView tvPersonalPlafond, tvTierQualification;
    private LoansAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_loans, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        cardLockedView = view.findViewById(R.id.cardLockedView);
        containerLoansContent = view.findViewById(R.id.containerLoansContent);
        tvPersonalPlafond = view.findViewById(R.id.tvPersonalPlafond);
        tvTierQualification = view.findViewById(R.id.tvTierQualification);

        RecyclerView rvLoans = view.findViewById(R.id.rvLoans);
        rvLoans.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new LoansAdapter(new LoansAdapter.OnLoanActionListener() {
            @Override
            public void onPayInstallment(Loan loan) {
                double installment = Math.min(loan.getMonthlyInstallment(), loan.getRemainingAmount());
                double totalPay = installment + loan.getAccumulatedFine();

                new AlertDialog.Builder(requireContext())
                        .setTitle("Konfirmasi Pembayaran Angsuran")
                        .setMessage("Bayar angsuran sebesar " + KoperasiDemoRepository.formatRupiah(installment)
                                + " + denda " + KoperasiDemoRepository.formatRupiah(loan.getAccumulatedFine())
                                + " = Total " + KoperasiDemoRepository.formatRupiah(totalPay) + " dari Saldo Aktif?")
                        .setPositiveButton("Bayar Sekarang", (dialog, which) -> {
                            if (repository.payLoanInstallment(loan, installment)) {
                                Toast.makeText(requireContext(), "Pembayaran angsuran berhasil!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(requireContext(), "Saldo Aktif tidak mencukupi.", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            }

            @Override
            public void onSimulateOverdue(Loan loan) {
                repository.simulateOverdueLoan(loan.getId(), 5);
                Toast.makeText(requireContext(), "Simulasi keterlambatan +5 hari diterapkan.", Toast.LENGTH_SHORT).show();
            }
        });
        rvLoans.setAdapter(adapter);

        view.findViewById(R.id.btnApplyLoan).setOnClickListener(v -> {
            User u = repository.getCurrentUser().getValue();
            if (u == null || !u.isVerified()) {
                Toast.makeText(requireContext(), "Selesaikan verifikasi KYC terlebih dahulu.", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(view).navigate(R.id.kycVerificationFragment);
            } else {
                Navigation.findNavController(view).navigate(R.id.loanApplyFragment);
            }
        });

        observeData();
    }

    private void observeData() {
        repository.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;

            if (!user.isMahasiswa()) {
                cardLockedView.setVisibility(View.VISIBLE);
                containerLoansContent.setVisibility(View.GONE);
                return;
            }

            cardLockedView.setVisibility(View.GONE);
            containerLoansContent.setVisibility(View.VISIBLE);

            tvPersonalPlafond.setText(repository.calculatePlafondLimit(user));

            String tierStatus = "Kualifikasi: Tier 1 (Max Rp 100rb)";
            if (user.getPinjamanLunasTier2Count() >= 3 && user.getSimpananWajib() >= 100000) {
                tierStatus = "Kualifikasi: Tier 3 Terbuka (Lunas 3x Tier 2 • Simpanan ≥ Rp 100rb)";
            } else if (user.getPinjamanLunasTier1Count() >= 2 && user.getSimpananWajib() >= 50000) {
                tierStatus = "Kualifikasi: Tier 2 Terbuka (Lunas 2x Tier 1 • Simpanan ≥ Rp 50rb)";
            }
            tvTierQualification.setText(tierStatus);

            filterUserLoans(user.getId(), repository.getLoans().getValue());
        });

        repository.getLoans().observe(getViewLifecycleOwner(), loans -> {
            User u = repository.getCurrentUser().getValue();
            if (u != null) {
                filterUserLoans(u.getId(), loans);
            }
        });
    }

    private void filterUserLoans(String userId, List<Loan> allLoans) {
        List<Loan> userLoans = new ArrayList<>();
        if (allLoans != null) {
            for (Loan l : allLoans) {
                if (userId.equals(l.getUserId())) {
                    userLoans.add(l);
                }
            }
        }
        adapter.setLoans(userLoans);
    }
}
