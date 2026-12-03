package com.example.demokoperasikita.ui.loans;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

public class LoanApplyFragment extends Fragment {

    private KoperasiDemoRepository repository;

    private RadioGroup rgLoanTier;
    private RadioGroup rgLoanTenor;

    private EditText etLoanAmount;

    private TextView tvLoanSimulation;

    private CheckBox cbLoanAgreement;

    private View btnSubmitLoan;

    private View root;

    private boolean submitting = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_loan_apply,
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

        root = view;

        repository = KoperasiDemoRepository.getInstance();

        submitting = false;

        rgLoanTier = view.findViewById(R.id.rgLoanTier);
        rgLoanTenor = view.findViewById(R.id.rgLoanTenor);

        etLoanAmount = view.findViewById(R.id.etLoanAmount);

        tvLoanSimulation =
                view.findViewById(R.id.tvLoanSimulation);

        cbLoanAgreement =
                view.findViewById(R.id.cbLoanAgreement);

        btnSubmitLoan =
                view.findViewById(R.id.btnSubmitLoan);

        View btnCancelLoan =
                view.findViewById(R.id.btnCancelLoan);

        rgLoanTier.setOnCheckedChangeListener(
                (group, checkedId) -> updateSimulation()
        );

        rgLoanTenor.setOnCheckedChangeListener(
                (group, checkedId) -> updateSimulation()
        );

        etLoanAmount.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after
                    ) {}

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count
                    ) {
                        updateSimulation();
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s
                    ) {}
                }
        );

        if (cbLoanAgreement != null) {
            cbLoanAgreement.setOnCheckedChangeListener(
                    (buttonView, checked) ->
                            updateButton()
            );
        }

        btnSubmitLoan.setOnClickListener(
                v -> handleSubmitLoan()
        );

        if (btnCancelLoan != null) {
            btnCancelLoan.setOnClickListener(
                    v -> Navigation.findNavController(view)
                            .navigateUp()
            );
        }

        repository.getCurrentUser().observe(
                getViewLifecycleOwner(),
                this::updateUserInformation
        );

        updateSimulation();
    }

    // ==============================
    // INFORMASI ANGGOTA
    // ==============================

    private void updateUserInformation(User user) {

        if (user == null) {

            setText(R.id.tvApplyLoanLimit, "—");

            setText(
                    R.id.tvApplyLoanEligibility,
                    "Data anggota tidak tersedia."
            );

            updateButton();

            return;
        }

        setText(
                R.id.tvApplyLoanLimit,
                repository.calculatePlafondLimit(user)
        );

        boolean tier2 =
                user.getPinjamanLunasTier1Count() >= 2
                        && user.getSimpananWajib() >= 50000;

        boolean tier3 =
                user.getPinjamanLunasTier2Count() >= 3
                        && user.getSimpananWajib() >= 100000;

        int highestTier =
                tier3 ? 3 : tier2 ? 2 : 1;

        setText(
                R.id.tvApplyLoanQualification,
                "Kualifikasi: Tier " + highestTier
        );

        String error = membershipError(user);

        setText(
                R.id.tvApplyLoanEligibility,
                error == null
                        ? "KYC terverifikasi dan tanpa tunggakan."
                        : error
        );

        RadioButton rbTier1 =
                root.findViewById(R.id.rbTier1);

        RadioButton rbTier2 =
                root.findViewById(R.id.rbTier2);

        RadioButton rbTier3 =
                root.findViewById(R.id.rbTier3);

        boolean eligible = error == null;

        rbTier1.setEnabled(eligible);

        rbTier2.setEnabled(eligible && tier2);

        rbTier3.setEnabled(eligible && tier3);

        rbTier2.setAlpha(
                eligible && tier2 ? 1f : 0.5f
        );

        rbTier3.setAlpha(
                eligible && tier3 ? 1f : 0.5f
        );

        if ((getSelectedTier() == 2 && !tier2)
                || (getSelectedTier() == 3 && !tier3)) {

            rgLoanTier.check(R.id.rbTier1);
        }

        updateSimulation();
    }

    // ==============================
    // PILIHAN TIER
    // ==============================

    private int getSelectedTier() {

        int id = rgLoanTier.getCheckedRadioButtonId();

        if (id == R.id.rbTier2) return 2;

        if (id == R.id.rbTier3) return 3;

        return 1;
    }

    // ==============================
    // PILIHAN TENOR
    // ==============================

    private int getSelectedTenor() {

        int id = rgLoanTenor.getCheckedRadioButtonId();

        if (id == R.id.rbTenor2) return 2;

        if (id == R.id.rbTenor3) return 3;

        return 1;
    }

    // ==============================
    // INPUT NOMINAL
    // ==============================

    private double getAmount() {

        try {

            double amount = Double.parseDouble(
                    etLoanAmount.getText()
                            .toString()
                            .trim()
            );

            if (Double.isNaN(amount)
                    || Double.isInfinite(amount)
                    || amount < 0) {

                return 0;
            }

            return amount;

        } catch (NumberFormatException e) {

            return 0;
        }
    }

    private double getRate() {

        return getSelectedTier() == 3
                ? 0.0125
                : 0.015;
    }

    // ==============================
    // ESTIMASI PLAFON
    // ==============================

    private double getLimit(User user) {

        if (user == null) return 0;

        int tier = getSelectedTier();

        double tierLimit =
                tier == 3 ? 500000
                        : tier == 2 ? 300000
                        : 100000;

        double personalLimit = 2 * (
                user.getUangJaminan()
                        + user.getSimpananWajib()
        );

        if (Double.isNaN(personalLimit)
                || Double.isInfinite(personalLimit)) {

            return 0;
        }

        return Math.max(
                0,
                Math.min(tierLimit, personalLimit)
        );
    }

    // ==============================
    // SIMULASI PINJAMAN
    // ==============================

    private void updateSimulation() {

        double amount = getAmount();

        int tier = getSelectedTier();

        int tenor = getSelectedTenor();

        double rate = getRate();

        double interest = amount * rate * tenor;

        double total = amount + interest;

        double monthly = total / tenor;

        if (Double.isInfinite(total)
                || Double.isNaN(total)) {

            amount = 0;
            interest = 0;
            total = 0;
            monthly = 0;
        }

        User user =
                repository.getCurrentUser().getValue();

        setText(
                R.id.tvSelectedTierLimit,
                "Estimasi batas Tier " + tier
                        + ": " + rupiah(getLimit(user))
        );

        setText(
                R.id.tvApplyPrincipal,
                rupiah(amount)
        );

        setText(
                R.id.tvApplyInterestRate,
                tier == 3 ? "1,25%" : "1,5%"
        );

        setText(
                R.id.tvApplyTotalInterest,
                rupiah(interest)
        );

        setText(
                R.id.tvApplyTotalRepay,
                rupiah(total)
        );

        setText(
                R.id.tvApplyMonthlyInstallment,
                rupiah(monthly)
        );

        tvLoanSimulation.setText(
                "Tier " + tier
                        + " • Tenor " + tenor
                        + " bulan"
        );

        if (cbLoanAgreement != null) {
            cbLoanAgreement.setChecked(false);
        }

        updateButton();
    }

    // ==============================
    // VALIDASI ANGGOTA
    // ==============================

    private String membershipError(User user) {

        if (user == null) {
            return "Data anggota tidak tersedia.";
        }

        if (!user.isMahasiswa()) {
            return "Fitur khusus mahasiswa.";
        }

        if (!user.isVerified()) {
            return "Selesaikan verifikasi KYC.";
        }

        if (user.getTunggakanIuran() > 0) {
            return "Masih terdapat tunggakan iuran.";
        }

        return null;
    }

    private String validateForm() {

        User user =
                repository.getCurrentUser().getValue();

        String error = membershipError(user);

        if (error != null) return error;

        int tier = getSelectedTier();

        if (tier == 2
                && (user.getPinjamanLunasTier1Count() < 2
                || user.getSimpananWajib() < 50000)) {

            return "Tier 2 masih terkunci.";
        }

        if (tier == 3
                && (user.getPinjamanLunasTier2Count() < 3
                || user.getSimpananWajib() < 100000)) {

            return "Tier 3 masih terkunci.";
        }

        if (getAmount() < 20000) {

            return "Minimal nominal Rp20.000.";
        }

        if (getAmount() > getLimit(user)) {

            return "Nominal melebihi estimasi plafon.";
        }

        return null;
    }

    // ==============================
    // STATUS TOMBOL
    // ==============================

    private void updateButton() {

        boolean agreed =
                cbLoanAgreement == null
                        || cbLoanAgreement.isChecked();

        btnSubmitLoan.setEnabled(
                validateForm() == null
                        && agreed
                        && !submitting
        );
    }

    // ==============================
    // KONFIRMASI PENGAJUAN DEMO
    // ==============================

    private void handleSubmitLoan() {

        if (submitting) return;

        String error = validateForm();

        if (error != null) {

            showMessage(error);

            return;
        }

        if (cbLoanAgreement != null
                && !cbLoanAgreement.isChecked()) {

            return;
        }

        User user =
                repository.getCurrentUser().getValue();

        String userId = user.getId();

        int tier = getSelectedTier();

        int tenor = getSelectedTenor();

        double amount = getAmount();

        double interest =
                amount * getRate() * tenor;

        double total = amount + interest;

        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Pengajuan Demo")
                .setMessage(
                        "Tier: " + tier
                                + "\nNominal: " + rupiah(amount)
                                + "\nTenor: " + tenor + " bulan"
                                + "\nTotal bunga: " + rupiah(interest)
                                + "\nTotal pengembalian: "
                                + rupiah(total)
                                + "\n\nHanya simulasi aplikasi. "
                                + "Tidak ada transaksi uang sungguhan."
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton(
                        "Kirim Demo",
                        (dialog, which) -> submitLoan(
                                userId,
                                tier,
                                amount,
                                tenor
                        )
                )
                .show();
    }

    private void submitLoan(
            String userId,
            int tier,
            double amount,
            int tenor
    ) {

        if (submitting) return;

        User user =
                repository.getCurrentUser().getValue();

        if (user == null
                || !userId.equals(user.getId())) {

            showMessage("Data akun berubah.");

            return;
        }

        String error = validateForm();

        if (error != null) {

            showMessage(error);

            return;
        }

        if (tier != getSelectedTier()
                || tenor != getSelectedTenor()
                || Double.compare(amount, getAmount()) != 0
                || (cbLoanAgreement != null
                && !cbLoanAgreement.isChecked())) {

            showMessage("Periksa kembali rincian pengajuan.");

            return;
        }

        submitting = true;

        updateButton();

        try {

            // REPOSITORY DEMO BAWAAN

            String err = repository.applyLoan(
                    tier,
                    amount,
                    tenor
            );

            if (err != null) {

                showMessage(err);

                return;
            }

            Toast.makeText(
                    requireContext(),
                    "Pengajuan demo terkirim.",
                    Toast.LENGTH_LONG
            ).show();

            Navigation.findNavController(requireView())
                    .navigateUp();

        } catch (RuntimeException e) {

            showMessage("Pengajuan demo gagal diproses.");

        } finally {

            submitting = false;

            if (getView() != null) {
                updateButton();
            }
        }
    }

    // ==============================
    // HELPER
    // ==============================

    private void setText(int id, String text) {

        TextView textView = root.findViewById(id);

        if (textView != null) {

            textView.setText(text);
        }
    }

    private String rupiah(double amount) {

        return KoperasiDemoRepository.formatRupiah(amount);
    }

    private void showMessage(String message) {

        new AlertDialog.Builder(requireContext())
                .setTitle("Informasi Pinjaman")
                .setMessage(message)
                .setPositiveButton("Mengerti", null)
                .show();
    }
}