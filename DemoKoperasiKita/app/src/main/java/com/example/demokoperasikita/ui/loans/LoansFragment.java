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
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.adapter.LoansAdapter;
import com.example.demokoperasikita.model.Loan;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LoansFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private LoansAdapter adapter;

    private MaterialCardView cardLockedView;

    private LinearLayout containerLoansContent;
    private LinearLayout layoutEmptyLoans;

    private TextView tvLoansLockedTitle;
    private TextView tvLoansLockedDescription;

    private TextView tvPersonalPlafond;
    private TextView tvTierQualification;
    private TextView tvLoanDeposit;
    private TextView tvLoanSavings;
    private TextView tvLoanEligibility;

    private TextView tvTier1Status;
    private TextView tvTier2Status;
    private TextView tvTier3Status;
    private TextView tvTier2Progress;
    private TextView tvTier3Progress;

    private TextView tvLoanPoolPercentage;
    private TextView tvLoanPoolDetail;
    private TextView tvLoanCount;

    private LinearProgressIndicator progressLoanPool;

    private MaterialButton btnApplyLoan;
    private MaterialButton btnLockedLoanKyc;

    private RecyclerView rvLoans;

    private boolean paying = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_loans,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        repository = KoperasiDemoRepository.getInstance();

        paying = false;

        initializeViews(view);
        setupRecyclerView();
        setupNavigation(view);
        observeData();
    }

    // ==============================
    // INITIALIZE VIEW
    // ==============================

    private void initializeViews(View view) {

        cardLockedView =
                view.findViewById(R.id.cardLockedView);

        containerLoansContent =
                view.findViewById(R.id.containerLoansContent);

        layoutEmptyLoans =
                view.findViewById(R.id.layoutEmptyLoans);

        tvLoansLockedTitle =
                view.findViewById(R.id.tvLoansLockedTitle);

        tvLoansLockedDescription =
                view.findViewById(R.id.tvLoansLockedDescription);

        tvPersonalPlafond =
                view.findViewById(R.id.tvPersonalPlafond);

        tvTierQualification =
                view.findViewById(R.id.tvTierQualification);

        tvLoanDeposit =
                view.findViewById(R.id.tvLoanDeposit);

        tvLoanSavings =
                view.findViewById(R.id.tvLoanSavings);

        tvLoanEligibility =
                view.findViewById(R.id.tvLoanEligibility);

        tvTier1Status =
                view.findViewById(R.id.tvTier1Status);

        tvTier2Status =
                view.findViewById(R.id.tvTier2Status);

        tvTier3Status =
                view.findViewById(R.id.tvTier3Status);

        tvTier2Progress =
                view.findViewById(R.id.tvTier2Progress);

        tvTier3Progress =
                view.findViewById(R.id.tvTier3Progress);

        tvLoanPoolPercentage =
                view.findViewById(R.id.tvLoanPoolPercentage);

        tvLoanPoolDetail =
                view.findViewById(R.id.tvLoanPoolDetail);

        tvLoanCount =
                view.findViewById(R.id.tvLoanCount);

        progressLoanPool =
                view.findViewById(R.id.progressLoanPool);

        btnApplyLoan =
                view.findViewById(R.id.btnApplyLoan);

        btnLockedLoanKyc =
                view.findViewById(R.id.btnLockedLoanKyc);

        rvLoans =
                view.findViewById(R.id.rvLoans);
    }

    // ==============================
    // RECYCLER VIEW
    // ==============================

    private void setupRecyclerView() {

        rvLoans.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        rvLoans.setNestedScrollingEnabled(false);

        adapter = new LoansAdapter(
                new LoansAdapter.OnLoanActionListener() {

                    @Override
                    public void onPayInstallment(Loan loan) {
                        showPaymentConfirmation(loan);
                    }

                    @Override
                    public void onSimulateOverdue(Loan loan) {
                        simulateOverdue(loan);
                    }
                }
        );

        rvLoans.setAdapter(adapter);
    }

    // ==============================
    // NAVIGATION
    // ==============================

    private void setupNavigation(View view) {

        btnApplyLoan.setOnClickListener(v -> {

            User user =
                    repository.getCurrentUser().getValue();

            if (user == null) {
                showMessage("Data anggota tidak tersedia.");
                return;
            }

            if (!user.isMahasiswa()) {
                showMessage(
                        "Fitur khusus anggota mahasiswa."
                );
                return;
            }

            if (!user.isVerified()) {

                Navigation.findNavController(view)
                        .navigate(R.id.kycVerificationFragment);

                return;
            }

            if (user.getTunggakanIuran() > 0) {

                showMessage(
                        "Terdapat tunggakan iuran sebesar "
                                + rupiah(user.getTunggakanIuran())
                );

                return;
            }

            Navigation.findNavController(view)
                    .navigate(R.id.loanApplyFragment);
        });

        btnLockedLoanKyc.setOnClickListener(v ->

                Navigation.findNavController(view)
                        .navigate(R.id.kycVerificationFragment)
        );
    }

    // ==============================
    // OBSERVE DATA
    // ==============================

    private void observeData() {

        repository.getCurrentUser().observe(
                getViewLifecycleOwner(),
                user -> {

                    if (user == null) {

                        showLocked(
                                "Data Anggota Tidak Tersedia",
                                "Silakan masuk menggunakan akun anggota.",
                                false
                        );

                        updateLoans(null, null);

                        return;
                    }

                    if (!user.isMahasiswa()) {

                        showLocked(
                                "Fitur Khusus Mahasiswa",
                                "Pinjaman Dana Darurat tersedia "
                                        + "untuk mahasiswa terverifikasi.",
                                true
                        );

                        updateLoans(null, null);

                        return;
                    }

                    cardLockedView.setVisibility(View.GONE);
                    containerLoansContent.setVisibility(View.VISIBLE);

                    updateUserInformation(user);
                    updateTierInformation(user);
                    updateEligibility(user);

                    updateLoans(
                            user.getId(),
                            repository.getLoans().getValue()
                    );
                }
        );

        repository.getLoans().observe(
                getViewLifecycleOwner(),
                loans -> {

                    User user =
                            repository.getCurrentUser().getValue();

                    if (user != null && user.isMahasiswa()) {

                        updateLoans(user.getId(), loans);

                    } else {

                        updateLoans(null, null);
                    }
                }
        );

        repository.getCooperativePool().observe(
                getViewLifecycleOwner(),
                pool -> {

                    if (pool == null) {

                        tvLoanPoolPercentage.setText("—");
                        tvLoanPoolDetail.setText(
                                "Data kas belum tersedia."
                        );

                        progressLoanPool.setProgress(0);

                        return;
                    }

                    double percentage =
                            pool.getUsagePercentage();

                    if (Double.isNaN(percentage)
                            || Double.isInfinite(percentage)) {

                        tvLoanPoolPercentage.setText("—");

                        tvLoanPoolDetail.setText(
                                "Data kas belum dapat dihitung."
                        );

                        progressLoanPool.setProgress(0);

                        return;
                    }

                    tvLoanPoolPercentage.setText(
                            String.format(
                                    new Locale("id", "ID"),
                                    "%.1f%%",
                                    percentage
                            )
                    );

                    progressLoanPool.setProgress(
                            (int) Math.max(
                                    0,
                                    Math.min(100, percentage)
                            )
                    );

                    int color = ContextCompat.getColor(
                            requireContext(),
                            percentage >= 75
                                    ? R.color.kk_error
                                    : R.color.kk_teal
                    );

                    progressLoanPool.setIndicatorColor(color);

                    tvLoanPoolPercentage.setTextColor(color);

                    tvLoanPoolDetail.setText(

                            "Total kas: "
                                    + rupiah(pool.getTotalKas())

                                    + "\nPinjaman aktif: "
                                    + rupiah(pool.getTotalPinjamanAktif())

                                    + "\nBatas maksimal 75%: "
                                    + rupiah(pool.getPoolLimit75())
                    );
                }
        );
    }

    // ==============================
    // FITUR TERKUNCI
    // ==============================

    private void showLocked(
            String title,
            String message,
            boolean showKyc
    ) {

        cardLockedView.setVisibility(View.VISIBLE);

        containerLoansContent.setVisibility(View.GONE);

        tvLoansLockedTitle.setText(title);

        tvLoansLockedDescription.setText(message);

        btnLockedLoanKyc.setVisibility(
                showKyc ? View.VISIBLE : View.GONE
        );
    }

    // ==============================
    // INFORMASI ANGGOTA
    // ==============================

    private void updateUserInformation(User user) {

        tvPersonalPlafond.setText(
                repository.calculatePlafondLimit(user)
        );

        tvLoanDeposit.setText(
                rupiah(user.getUangJaminan())
        );

        tvLoanSavings.setText(
                rupiah(user.getSimpananWajib())
        );
    }

    // ==============================
    // INFORMASI TIER
    // ==============================

    private void updateTierInformation(User user) {

        boolean tier2 =
                user.getPinjamanLunasTier1Count() >= 2
                        && user.getSimpananWajib() >= 50000;

        boolean tier3 =
                user.getPinjamanLunasTier2Count() >= 3
                        && user.getSimpananWajib() >= 100000;

        boolean verified = user.isVerified();

        if (!verified) {

            tvTierQualification.setText(
                    "Menunggu aktivasi KYC"
            );

        } else if (tier3) {

            tvTierQualification.setText(
                    "Kualifikasi: Tier 3 Terbuka"
            );

        } else if (tier2) {

            tvTierQualification.setText(
                    "Kualifikasi: Tier 2 Terbuka"
            );

        } else {

            tvTierQualification.setText(
                    "Kualifikasi: Tier 1"
            );
        }

        setTierStatus(
                tvTier1Status,
                verified,
                verified ? "Tier Awal" : "Belum Aktif"
        );

        setTierStatus(
                tvTier2Status,
                verified && tier2,
                verified && tier2 ? "Terbuka" : "Terkunci"
        );

        setTierStatus(
                tvTier3Status,
                verified && tier3,
                verified && tier3 ? "Terbuka" : "Terkunci"
        );

        tvTier2Progress.setText(
                "Pelunasan Tier 1: "
                        + user.getPinjamanLunasTier1Count()
                        + "/2"
        );

        tvTier3Progress.setText(
                "Pelunasan Tier 2: "
                        + user.getPinjamanLunasTier2Count()
                        + "/3"
        );
    }

    private void setTierStatus(
            TextView textView,
            boolean unlocked,
            String label
    ) {

        textView.setText(label);

        textView.setBackgroundResource(
                unlocked
                        ? R.drawable.bg_badge_green
                        : R.drawable.bg_badge_yellow
        );

        textView.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        unlocked
                                ? R.color.kk_success
                                : R.color.kk_pending
                )
        );
    }

    // ==============================
    // KELAYAKAN PINJAMAN
    // ==============================

    private void updateEligibility(User user) {

        if (!user.isVerified()) {

            tvLoanEligibility.setText(
                    "Lengkapi verifikasi KYC terlebih dahulu."
            );

            tvLoanEligibility.setBackgroundResource(
                    R.drawable.bg_badge_yellow
            );

            tvLoanEligibility.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.kk_pending
                    )
            );

            btnApplyLoan.setText(
                    "Lengkapi Verifikasi KYC"
            );

        } else if (user.getTunggakanIuran() > 0) {

            tvLoanEligibility.setText(
                    "Tunggakan iuran: "
                            + rupiah(user.getTunggakanIuran())
            );

            tvLoanEligibility.setBackgroundResource(
                    R.drawable.bg_badge_red
            );

            tvLoanEligibility.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.kk_error
                    )
            );

            btnApplyLoan.setText(
                    "Lihat Kendala Pengajuan"
            );

        } else {

            tvLoanEligibility.setText(
                    "KYC terverifikasi dan tanpa tunggakan. "
                            + "Kelayakan akhir diperiksa oleh sistem."
            );

            tvLoanEligibility.setBackgroundResource(
                    R.drawable.bg_badge_green
            );

            tvLoanEligibility.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.kk_success
                    )
            );

            btnApplyLoan.setText("Ajukan Pinjaman");
        }
    }

    // ==============================
    // FILTER PINJAMAN ANGGOTA
    // ==============================

    private void updateLoans(
            String userId,
            List<Loan> allLoans
    ) {

        List<Loan> filtered = new ArrayList<>();

        if (userId != null && allLoans != null) {

            for (Loan loan : allLoans) {

                if (loan != null
                        && userId.equals(loan.getUserId())) {

                    filtered.add(loan);
                }
            }
        }

        adapter.setLoans(filtered);

        tvLoanCount.setText(
                filtered.size() + " Pinjaman"
        );

        layoutEmptyLoans.setVisibility(
                filtered.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );

        rvLoans.setVisibility(
                filtered.isEmpty()
                        ? View.GONE
                        : View.VISIBLE
        );
    }

    // ==============================
    // VALIDASI PINJAMAN DEMO
    // ==============================

    private boolean isOwnedActiveLoan(Loan loan) {

        User user =
                repository.getCurrentUser().getValue();

        return loan != null
                && user != null
                && user.getId().equals(loan.getUserId())
                && "AKTIF".equals(loan.getStatus());
    }

    // ==============================
    // KONFIRMASI PEMBAYARAN DEMO
    // ==============================

    private void showPaymentConfirmation(Loan loan) {

        if (paying || !isOwnedActiveLoan(loan)) return;

        double installment = Math.min(
                loan.getMonthlyInstallment(),
                loan.getRemainingAmount()
        );

        double fine = loan.getAccumulatedFine();

        double total = installment + fine;

        if (Double.isNaN(total)
                || Double.isInfinite(total)
                || installment < 0
                || fine < 0
                || total <= 0) {

            showMessage("Nominal angsuran tidak valid.");

            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Angsuran Demo")
                .setMessage(

                        "Angsuran: " + rupiah(installment)

                                + "\nDenda: " + rupiah(fine)

                                + "\nTotal: " + rupiah(total)

                                + "\n\nHanya simulasi pembayaran "
                                + "menggunakan saldo demo."
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton(
                        "Bayar Demo",
                        (dialog, which) -> payLoan(
                                loan,
                                installment,
                                total
                        )
                )
                .show();
    }

    private void payLoan(
            Loan loan,
            double installment,
            double total
    ) {

        if (paying || !isOwnedActiveLoan(loan)) return;

        User user =
                repository.getCurrentUser().getValue();

        double currentInstallment = Math.min(
                loan.getMonthlyInstallment(),
                loan.getRemainingAmount()
        );

        double currentTotal =
                currentInstallment + loan.getAccumulatedFine();

        if (Double.compare(currentInstallment, installment) != 0
                || Double.compare(currentTotal, total) != 0) {

            showMessage("Nominal berubah. Periksa kembali.");
            return;
        }

        if (user.getSaldoAktif() < total) {

            showMessage("Saldo demo tidak mencukupi.");
            return;
        }

        paying = true;

        try {

            boolean success =
                    repository.payLoanInstallment(
                            loan,
                            installment
                    );

            Toast.makeText(
                    requireContext(),
                    success
                            ? "Pembayaran demo berhasil."
                            : "Pembayaran belum dapat diproses.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (RuntimeException e) {

            showMessage("Pembayaran demo gagal diproses.");

        } finally {

            paying = false;
        }
    }

    // ==============================
    // SIMULASI KETERLAMBATAN
    // ==============================

    private void simulateOverdue(Loan loan) {

        if (!isOwnedActiveLoan(loan)) return;

        new AlertDialog.Builder(requireContext())
                .setTitle("Simulasi Keterlambatan")
                .setMessage(
                        "Tambahkan keterlambatan 5 hari "
                                + "pada data pinjaman demo?"
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton(
                        "Simulasikan",
                        (dialog, which) -> {

                            if (!isOwnedActiveLoan(loan)) return;

                            repository.simulateOverdueLoan(
                                    loan.getId(),
                                    5
                            );

                            Toast.makeText(
                                    requireContext(),
                                    "Simulasi keterlambatan diterapkan.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                )
                .show();
    }

    // ==============================
    // HELPER
    // ==============================

    private void showMessage(String message) {

        new AlertDialog.Builder(requireContext())
                .setTitle("Informasi Pinjaman")
                .setMessage(message)
                .setPositiveButton("Mengerti", null)
                .show();
    }

    private String rupiah(double amount) {

        return KoperasiDemoRepository.formatRupiah(amount);
    }
}