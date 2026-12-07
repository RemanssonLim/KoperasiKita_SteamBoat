package com.example.demokoperasikita.ui.wallet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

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

    private TextView tvWalletBalance;
    private TextView tvWalletDetail;

    private TextView tvWalletEscrow;
    private TextView tvWalletJaminan;
    private TextView tvWalletSimpanan;

    private LinearLayout layoutEmptyWallet;

    private RecyclerView rvMutations;

    private MutationAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        return inflater.inflate(
                R.layout.fragment_wallet,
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

        view.findViewById(R.id.btnViewAllTransactions)
                .setOnClickListener(v -> {

                    Navigation.findNavController(view)
                            .navigate(
                                    R.id.transactionHistoryFragment
                            );
                });

        repository = KoperasiDemoRepository.getInstance();

        initializeViews(view);

        setupRecyclerView();

        setupNavigation(view);

        observeRepository();
    }

    // =========================================
    // INISIALISASI KOMPONEN
    // =========================================

    private void initializeViews(View view) {

        tvWalletBalance =
                view.findViewById(R.id.tvWalletBalance);

        tvWalletDetail =
                view.findViewById(R.id.tvWalletDetail);

        tvWalletEscrow =
                view.findViewById(R.id.tvWalletEscrow);

        tvWalletJaminan =
                view.findViewById(R.id.tvWalletJaminan);

        tvWalletSimpanan =
                view.findViewById(R.id.tvWalletSimpanan);

        layoutEmptyWallet =
                view.findViewById(R.id.layoutEmptyWallet);

        rvMutations =
                view.findViewById(R.id.rvMutations);
    }

    // =========================================
    // RECYCLER VIEW
    // =========================================

    private void setupRecyclerView() {

        rvMutations.setLayoutManager(

                new LinearLayoutManager(requireContext())
        );

        rvMutations.setNestedScrollingEnabled(false);

        adapter = new MutationAdapter();

        rvMutations.setAdapter(adapter);
    }

    // =========================================
    // NAVIGASI MENU KOPERASIPAY
    // =========================================

    private void setupNavigation(View view) {

        // TOP UP

        view.findViewById(R.id.btnTopUp)
                .setOnClickListener(v -> {

                    navigateIfVerified(
                            view,
                            R.id.topUpFragment
                    );
                });

        // TARIK SALDO

        view.findViewById(R.id.btnWithdraw)
                .setOnClickListener(v -> {

                    navigateIfVerified(
                            view,
                            R.id.withdrawFragment
                    );
                });

        // RESIGN

        view.findViewById(R.id.btnResign)
                .setOnClickListener(v -> {

                    navigateIfVerified(
                            view,
                            R.id.resignFragment
                    );
                });
    }

    // =========================================
    // VALIDASI KYC SEBELUM TRANSAKSI
    // =========================================

    private void navigateIfVerified(
            View view,
            int destination
    ) {

        User user =
                repository.getCurrentUser().getValue();

        if (user == null || !user.isVerified()) {

            showKycRequiredDialog();

        } else {

            Navigation.findNavController(view)
                    .navigate(destination);
        }
    }

    // =========================================
    // OBSERVE DATA REPOSITORY
    // =========================================

    private void observeRepository() {

        repository.getCurrentUser().observe(

                getViewLifecycleOwner(),

                user -> {

                    if (user == null) {

                        clearWalletData();

                        return;
                    }

                    updateWalletData(user);
                }
        );

        // RIWAYAT MUTASI SALDO

        repository.getMutations().observe(

                getViewLifecycleOwner(),

                mutations -> {

                    if (mutations == null) {

                        adapter.setMutations(
                                java.util.Collections.emptyList()
                        );

                        showEmptyState(true);

                        return;
                    }

                    adapter.setMutations(mutations);

                    showEmptyState(
                            mutations.isEmpty()
                    );
                }
        );
    }

    // =========================================
    // UPDATE DATA SALDO
    // =========================================

    private void updateWalletData(User user) {

        // SALDO AKTIF

        tvWalletBalance.setText(

                KoperasiDemoRepository.formatRupiah(
                        user.getSaldoAktif()
                )
        );

        tvWalletDetail.setText(
                "Saldo tersedia untuk transaksi"
        );

        // SALDO ESCROW

        tvWalletEscrow.setText(

                KoperasiDemoRepository.formatRupiah(
                        user.getSaldoTertahan()
                )
        );

        // UANG JAMINAN

        tvWalletJaminan.setText(

                KoperasiDemoRepository.formatRupiah(
                        user.getUangJaminan()
                )
        );

        // SIMPANAN WAJIB

        tvWalletSimpanan.setText(

                KoperasiDemoRepository.formatRupiah(
                        user.getSimpananWajib()
                )
        );
    }

    // =========================================
    // DATA KOSONG
    // =========================================

    private void clearWalletData() {

        tvWalletBalance.setText("—");

        tvWalletDetail.setText(
                "Data saldo tidak tersedia"
        );

        tvWalletEscrow.setText("—");

        tvWalletJaminan.setText("—");

        tvWalletSimpanan.setText("—");
    }

    // =========================================
    // EMPTY STATE RIWAYAT
    // =========================================

    private void showEmptyState(boolean empty) {

        layoutEmptyWallet.setVisibility(

                empty
                        ? View.VISIBLE
                        : View.GONE
        );

        rvMutations.setVisibility(

                empty
                        ? View.GONE
                        : View.VISIBLE
        );
    }

    // =========================================
    // DIALOG VERIFIKASI KYC
    // =========================================

    private void showKycRequiredDialog() {

        new AlertDialog.Builder(requireContext())

                .setTitle("Aktivasi KYC Diperlukan")

                .setMessage(

                        "Fitur Top Up, Tarik Saldo, dan Resign "
                                + "hanya dapat digunakan oleh akun "
                                + "yang telah terverifikasi.\n\n"
                                + "Silakan lengkapi verifikasi "
                                + "identitas terlebih dahulu."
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

                .setNegativeButton(
                        "Nanti",
                        null
                )

                .show();
    }
}