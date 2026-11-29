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
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.adapter.MutationAdapter;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

public class WalletFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private TextView tvWalletBalance, tvWalletDetail;
    private MutationAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wallet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        tvWalletBalance = view.findViewById(R.id.tvWalletBalance);
        tvWalletDetail = view.findViewById(R.id.tvWalletDetail);

        RecyclerView rvMutations = view.findViewById(R.id.rvMutations);
        rvMutations.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MutationAdapter();
        rvMutations.setAdapter(adapter);

        view.findViewById(R.id.btnTopUp).setOnClickListener(v -> {
            User u = repository.getCurrentUser().getValue();
            if (u == null || !u.isVerified()) {
                showKycRequiredDialog();
            } else {
                Navigation.findNavController(view).navigate(R.id.topUpFragment);
            }
        });

        view.findViewById(R.id.btnWithdraw).setOnClickListener(v -> {
            User u = repository.getCurrentUser().getValue();
            if (u == null || !u.isVerified()) {
                showKycRequiredDialog();
            } else {
                Navigation.findNavController(view).navigate(R.id.withdrawFragment);
            }
        });

        view.findViewById(R.id.btnResign).setOnClickListener(v -> {
            User u = repository.getCurrentUser().getValue();
            if (u == null || !u.isVerified()) {
                showKycRequiredDialog();
            } else {
                Navigation.findNavController(view).navigate(R.id.resignFragment);
            }
        });

        observeRepository();
    }

    private void observeRepository() {
        repository.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;
            tvWalletBalance.setText(KoperasiDemoRepository.formatRupiah(user.getSaldoAktif()));

            String detail = "Escrow: " + KoperasiDemoRepository.formatRupiah(user.getSaldoTertahan())
                    + " • Jaminan: " + KoperasiDemoRepository.formatRupiah(user.getUangJaminan())
                    + " • Simpanan: " + KoperasiDemoRepository.formatRupiah(user.getSimpananWajib());
            tvWalletDetail.setText(detail);
        });

        repository.getMutations().observe(getViewLifecycleOwner(), mutations -> {
            adapter.setMutations(mutations);
        });
    }

    private void showKycRequiredDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Aktivasi KYC Diperlukan")
                .setMessage("Fitur Dompet (Top-Up, Withdraw, Resign) hanya dapat digunakan oleh akun yang telah terverifikasi. Selesaikan verifikasi dokumen terlebih dahulu.")
                .setPositiveButton("Lengkapi KYC", (dialog, which) -> {
                    Navigation.findNavController(requireView()).navigate(R.id.kycVerificationFragment);
                })
                .setNegativeButton("Nanti", null)
                .show();
    }
}
