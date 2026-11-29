package com.example.demokoperasikita.ui.loans;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

public class LoanApplyFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private RadioGroup rgLoanTier, rgLoanTenor;
    private EditText etLoanAmount;
    private TextView tvLoanSimulation;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_loan_apply, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        rgLoanTier = view.findViewById(R.id.rgLoanTier);
        rgLoanTenor = view.findViewById(R.id.rgLoanTenor);
        etLoanAmount = view.findViewById(R.id.etLoanAmount);
        tvLoanSimulation = view.findViewById(R.id.tvLoanSimulation);

        rgLoanTier.setOnCheckedChangeListener((group, checkedId) -> updateSimulation());
        rgLoanTenor.setOnCheckedChangeListener((group, checkedId) -> updateSimulation());
        etLoanAmount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateSimulation(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        view.findViewById(R.id.btnSubmitLoan).setOnClickListener(v -> handleSubmitLoan());
        updateSimulation();
    }

    private int getSelectedTier() {
        int id = rgLoanTier.getCheckedRadioButtonId();
        if (id == R.id.rbTier2) return 2;
        if (id == R.id.rbTier3) return 3;
        return 1;
    }

    private int getSelectedTenor() {
        int id = rgLoanTenor.getCheckedRadioButtonId();
        if (id == R.id.rbTenor2) return 2;
        if (id == R.id.rbTenor3) return 3;
        return 1;
    }

    private void updateSimulation() {
        String amountStr = etLoanAmount.getText().toString().trim();
        double amount = amountStr.isEmpty() ? 0 : Double.parseDouble(amountStr);
        int tier = getSelectedTier();
        int tenor = getSelectedTenor();
        double rate = (tier == 3) ? 0.0125 : 0.015;

        double totalInterest = amount * rate * tenor;
        double totalRepay = amount + totalInterest;
        double monthly = totalRepay / tenor;

        String summary = "• Pokok Pinjaman: " + KoperasiDemoRepository.formatRupiah(amount) + "\n"
                + "• Total Bunga (" + (rate * 100) + "% x " + tenor + " bln): " + KoperasiDemoRepository.formatRupiah(totalInterest) + "\n"
                + "• Total Pengembalian: " + KoperasiDemoRepository.formatRupiah(totalRepay) + "\n"
                + "• Estimasi Cicilan: " + KoperasiDemoRepository.formatRupiah(monthly) + " / bulan";
        tvLoanSimulation.setText(summary);
    }

    private void handleSubmitLoan() {
        String amountStr = etLoanAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), "Harap masukkan nominal pinjaman.", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        if (amount < 20000) {
            Toast.makeText(requireContext(), "Minimal pinjaman adalah Rp 20.000.", Toast.LENGTH_SHORT).show();
            return;
        }

        int tier = getSelectedTier();
        int tenor = getSelectedTenor();

        String err = repository.applyLoan(tier, amount, tenor);
        if (err != null) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Pengajuan Pinjaman Ditolak")
                    .setMessage(err)
                    .setPositiveButton("Mengerti", null)
                    .show();
        } else {
            Toast.makeText(requireContext(), "Pengajuan Pinjaman terkirim! Setujui lewat Panel Control Demo di Toolbar.", Toast.LENGTH_LONG).show();
            Navigation.findNavController(requireView()).navigateUp();
        }
    }
}
