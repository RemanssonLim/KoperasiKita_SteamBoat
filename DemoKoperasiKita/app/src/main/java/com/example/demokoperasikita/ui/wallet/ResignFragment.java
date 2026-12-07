package com.example.demokoperasikita.ui.wallet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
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

    private TextView tvAccountAgeText;
    private TextView tvPenaltyStatus;
    private TextView tvRefundBreakdown;
    private TextView tvTotalRefund;

    private TextView tvResignDeposit;
    private TextView tvResignPenalty;
    private TextView tvResignDepositRefund;
    private TextView tvResignSavings;
    private TextView tvResignBalance;

    private CheckBox cbResignAgreement;

    private MaterialButton btnSubmitResign;
    private MaterialButton btnCancelResign;

    private boolean submitting = false;
    private boolean hasVerifiedUser = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        return inflater.inflate(
                R.layout.fragment_resign,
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

        submitting = false;

        hasVerifiedUser = false;

        initializeViews(view);

        setupListeners();

        observeCurrentUser();
    }

    // =========================================
    // INISIALISASI KOMPONEN
    // =========================================

    private void initializeViews(View view) {

        tvAccountAgeText =
                view.findViewById(
                        R.id.tvAccountAgeText
                );

        tvPenaltyStatus =
                view.findViewById(
                        R.id.tvPenaltyStatus
                );

        tvRefundBreakdown =
                view.findViewById(
                        R.id.tvRefundBreakdown
                );

        tvTotalRefund =
                view.findViewById(
                        R.id.tvTotalRefund
                );

        tvResignDeposit =
                view.findViewById(
                        R.id.tvResignDeposit
                );

        tvResignPenalty =
                view.findViewById(
                        R.id.tvResignPenalty
                );

        tvResignDepositRefund =
                view.findViewById(
                        R.id.tvResignDepositRefund
                );

        tvResignSavings =
                view.findViewById(
                        R.id.tvResignSavings
                );

        tvResignBalance =
                view.findViewById(
                        R.id.tvResignBalance
                );

        cbResignAgreement =
                view.findViewById(
                        R.id.cbResignAgreement
                );

        btnSubmitResign =
                view.findViewById(
                        R.id.btnSubmitResign
                );

        btnCancelResign =
                view.findViewById(
                        R.id.btnCancelResign
                );
    }

    // =========================================
    // LISTENER TOMBOL
    // =========================================

    private void setupListeners() {

        cbResignAgreement.setOnCheckedChangeListener(

                (buttonView, isChecked) ->

                        updateSubmitButton()
        );

        btnSubmitResign.setOnClickListener(

                v -> handleSubmitResign()
        );

        btnCancelResign.setOnClickListener(

                v -> Navigation.findNavController(v)
                        .navigateUp()
        );
    }

    // =========================================
    // AMBIL DATA PENGGUNA
    // =========================================

    private void observeCurrentUser() {

        repository.getCurrentUser().observe(

                getViewLifecycleOwner(),

                user -> {

                    hasVerifiedUser =
                            user != null
                                    && user.isVerified();

                    if (!hasVerifiedUser) {

                        clearResignData();

                    } else {

                        updateResignData(user);
                    }

                    cbResignAgreement.setEnabled(
                            hasVerifiedUser && !submitting
                    );

                    if (!hasVerifiedUser) {

                        cbResignAgreement.setChecked(false);
                    }

                    updateSubmitButton();
                }
        );
    }

    // =========================================
    // PERHITUNGAN PENCAIRAN
    // MENGIKUTI LOGIKA BAWAAN BR-07
    // =========================================

    private void updateResignData(User user) {

        long ageDays =
                user.getAccountAgeDays();

        boolean hasPenalty =
                ageDays < 30;

        int penaltyPercentage =
                hasPenalty ? 30 : 0;

        double deposit =
                user.getUangJaminan();

        double depositRefund =
                hasPenalty
                        ? deposit * 0.70
                        : deposit;

        double penaltyAmount =
                deposit - depositRefund;

        double savingsRefund =
                user.getSimpananWajib();

        double balanceRefund =
                user.getSaldoAktif();

        double totalRefund =
                depositRefund
                        + savingsRefund
                        + balanceRefund;

        // =====================================
        // UMUR AKUN
        // =====================================

        tvAccountAgeText.setText(
                ageDays + " Hari"
        );

        // =====================================
        // STATUS PENALTI
        // =====================================

        if (hasPenalty) {

            tvPenaltyStatus.setText(
                    "Penalti 30% • "
                            + formatRupiah(penaltyAmount)
            );

            tvPenaltyStatus.setBackgroundResource(
                    R.drawable.bg_badge_red
            );

            tvPenaltyStatus.setTextColor(

                    ContextCompat.getColor(
                            requireContext(),
                            R.color.kk_error
                    )
            );

        } else {

            tvPenaltyStatus.setText(
                    "Bebas Penalti (0%)"
            );

            tvPenaltyStatus.setBackgroundResource(
                    R.drawable.bg_badge_green
            );

            tvPenaltyStatus.setTextColor(

                    ContextCompat.getColor(
                            requireContext(),
                            R.color.kk_success
                    )
            );
        }

        // =====================================
        // RINCIAN DANA
        // =====================================

        tvResignDeposit.setText(
                formatRupiah(deposit)
        );

        tvResignPenalty.setText(

                hasPenalty
                        ? "- " + formatRupiah(penaltyAmount)
                        : formatRupiah(0)
        );

        tvResignPenalty.setTextColor(

                ContextCompat.getColor(

                        requireContext(),

                        hasPenalty
                                ? R.color.kk_error
                                : R.color.kk_text_primary
                )
        );

        tvResignDepositRefund.setText(
                formatRupiah(depositRefund)
        );

        tvResignSavings.setText(
                formatRupiah(savingsRefund)
        );

        tvResignBalance.setText(
                formatRupiah(balanceRefund)
        );

        // =====================================
        // TOTAL PENCAIRAN
        // =====================================

        tvTotalRefund.setText(
                formatRupiah(totalRefund)
        );

        tvRefundBreakdown.setText(

                "Estimasi mencakup jaminan setelah penalti "
                        + penaltyPercentage
                        + "%, simpanan wajib, dan saldo aktif. "
                        + "Pencairan mengikuti persetujuan Admin."
        );
    }

    // =========================================
    // FORMAT RUPIAH BAWAAN REPOSITORY
    // =========================================

    private String formatRupiah(double amount) {

        return KoperasiDemoRepository.formatRupiah(
                amount
        );
    }

    // =========================================
    // DATA PENGGUNA TIDAK TERSEDIA
    // =========================================

    private void clearResignData() {

        tvAccountAgeText.setText("—");

        tvPenaltyStatus.setText(
                "Keanggotaan belum aktif"
        );

        tvPenaltyStatus.setBackgroundResource(
                R.drawable.bg_badge_yellow
        );

        tvPenaltyStatus.setTextColor(

                ContextCompat.getColor(
                        requireContext(),
                        R.color.kk_pending
                )
        );

        tvResignDeposit.setText("—");

        tvResignPenalty.setText("—");

        tvResignDepositRefund.setText("—");

        tvResignSavings.setText("—");

        tvResignBalance.setText("—");

        tvTotalRefund.setText("—");

        tvRefundBreakdown.setText(
                "Pengunduran diri hanya tersedia "
                        + "untuk anggota terverifikasi."
        );
    }

    // =========================================
    // STATUS TOMBOL PENGAJUAN
    // =========================================

    private void updateSubmitButton() {

        boolean enabled =

                hasVerifiedUser

                        && cbResignAgreement.isChecked()

                        && !submitting;

        btnSubmitResign.setEnabled(enabled);

        btnSubmitResign.setAlpha(
                enabled ? 1.0f : 0.5f
        );

        btnCancelResign.setEnabled(
                !submitting
        );
    }

    // =========================================
    // VALIDASI PENGUNDURAN DIRI
    // =========================================

    private void handleSubmitResign() {

        if (submitting) return;

        User user =
                repository.getCurrentUser().getValue();

        if (user == null || !user.isVerified()) {

            showKycRequiredDialog();

            return;
        }

        if (!cbResignAgreement.isChecked()) {

            Toast.makeText(

                    requireContext(),

                    "Baca dan setujui ketentuan terlebih dahulu.",

                    Toast.LENGTH_SHORT

            ).show();

            return;
        }

        // VALIDASI KELAYAKAN BAWAAN

        String error =
                repository.checkResignEligibility();

        if (error != null) {

            showRejectedDialog(error);

            return;
        }

        showConfirmationDialog(user);
    }

    // =========================================
    // DIALOG RESIGN DITOLAK
    // =========================================

    private void showRejectedDialog(String error) {

        new AlertDialog.Builder(requireContext())

                .setTitle(
                        "Pengajuan Belum Dapat Diproses"
                )

                .setMessage(error)

                .setPositiveButton(
                        "Saya Mengerti",
                        null
                )

                .show();
    }

    // =========================================
    // KONFIRMASI PENGUNDURAN DIRI
    // =========================================

    private void showConfirmationDialog(User user) {

        long ageDays =
                user.getAccountAgeDays();

        boolean hasPenalty =
                ageDays < 30;

        double depositRefund =

                hasPenalty

                        ? user.getUangJaminan() * 0.70

                        : user.getUangJaminan();

        double totalRefund =

                depositRefund

                        + user.getSimpananWajib()

                        + user.getSaldoAktif();

        AlertDialog dialog =

                new AlertDialog.Builder(requireContext())

                        .setTitle(
                                "Konfirmasi Pengunduran Diri"
                        )

                        .setMessage(

                                "Apakah Anda yakin ingin mengajukan "
                                        + "pengunduran diri dari KoperasiKita?"

                                        + "\n\nUmur akun: "
                                        + ageDays
                                        + " hari"

                                        + "\nPenalti: "
                                        + (hasPenalty ? "30%" : "0%")

                                        + "\nEstimasi pencairan: "
                                        + formatRupiah(totalRefund)

                                        + "\n\nSetelah disetujui, status akun "
                                        + "akan kembali menjadi BELUM_VERIF."

                                        + "\n\nPengajuan ini hanya simulasi."
                        )

                        .setNegativeButton(
                                "Batal",
                                null
                        )

                        .setPositiveButton(

                                "Ya, Ajukan Resign",

                                (d, which) -> submitResign()
                        )

                        .create();

        dialog.show();

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setTextColor(

                ContextCompat.getColor(
                        requireContext(),
                        R.color.kk_error
                )
        );
    }

    // =========================================
    // SUBMIT RESIGN KE REPOSITORY DEMO
    // =========================================

    private void submitResign() {

        if (submitting) return;

        User user =
                repository.getCurrentUser().getValue();

        // PERIKSA KEMBALI STATUS PENGGUNA

        if (user == null || !user.isVerified()) {

            showKycRequiredDialog();

            return;
        }

        if (!cbResignAgreement.isChecked()) {

            return;
        }

        // CEK KELAYAKAN SEKALI LAGI

        String error =
                repository.checkResignEligibility();

        if (error != null) {

            showRejectedDialog(error);

            return;
        }

        submitting = true;

        cbResignAgreement.setEnabled(false);

        updateSubmitButton();

        try {

            repository.submitResign();

        } catch (RuntimeException e) {

            submitting = false;

            cbResignAgreement.setEnabled(
                    hasVerifiedUser
            );

            updateSubmitButton();

            Toast.makeText(

                    requireContext(),

                    "Pengajuan Resign demo gagal diproses.",

                    Toast.LENGTH_SHORT

            ).show();

            return;
        }

        Toast.makeText(

                requireContext(),

                "Pengajuan Resign demo berhasil dikirim! "
                        + "Menunggu persetujuan Admin.",

                Toast.LENGTH_LONG

        ).show();

        Navigation.findNavController(
                requireView()
        ).navigateUp();
    }

    // =========================================
    // DIALOG VERIFIKASI KYC
    // =========================================

    private void showKycRequiredDialog() {

        new AlertDialog.Builder(requireContext())

                .setTitle(
                        "Aktivasi KYC Diperlukan"
                )

                .setMessage(

                        "Fitur pengunduran diri hanya tersedia "
                                + "untuk anggota terverifikasi."
                )

                .setNegativeButton(
                        "Kembali",
                        null
                )

                .setPositiveButton(

                        "Lengkapi KYC",

                        (dialog, which) -> {

                            Navigation.findNavController(
                                    requireView()
                            ).navigate(
                                    R.id.kycVerificationFragment
                            );
                        }
                )

                .show();
    }
}