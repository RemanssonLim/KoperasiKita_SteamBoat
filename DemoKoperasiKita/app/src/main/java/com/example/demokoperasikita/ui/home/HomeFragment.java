package com.example.demokoperasikita.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.CooperativePool;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.example.demokoperasikita.ui.demo.DemoSimulatorBottomSheet;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

public class HomeFragment extends Fragment {

    private KoperasiDemoRepository repository;

    private TextView tvUserName, tvStatusBadge, tvUserCategory;
    private MaterialCardView cardKycBanner, cardArrearsBanner;
    private TextView tvArrearsText;
    private TextView tvSaldoAktif, tvSaldoTertahan, tvUangJaminan, tvSimpananWajib;
    private TextView tvPoolPercentage, tvKasPoolDetail;
    private LinearProgressIndicator progressKasPool;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        tvUserName = view.findViewById(R.id.tvUserName);
        tvStatusBadge = view.findViewById(R.id.tvStatusBadge);
        tvUserCategory = view.findViewById(R.id.tvUserCategory);
        cardKycBanner = view.findViewById(R.id.cardKycBanner);
        cardArrearsBanner = view.findViewById(R.id.cardArrearsBanner);
        tvArrearsText = view.findViewById(R.id.tvArrearsText);

        tvSaldoAktif = view.findViewById(R.id.tvSaldoAktif);
        tvSaldoTertahan = view.findViewById(R.id.tvSaldoTertahan);
        tvUangJaminan = view.findViewById(R.id.tvUangJaminan);
        tvSimpananWajib = view.findViewById(R.id.tvSimpananWajib);

        tvPoolPercentage = view.findViewById(R.id.tvPoolPercentage);
        tvKasPoolDetail = view.findViewById(R.id.tvKasPoolDetail);
        progressKasPool = view.findViewById(R.id.progressKasPool);

        view.findViewById(R.id.btnGoToKyc).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.kycVerificationFragment)
        );

        view.findViewById(R.id.btnNavMarketplace).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.navigation_marketplace)
        );

        view.findViewById(R.id.btnNavTopUp).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.topUpFragment)
        );

        view.findViewById(R.id.btnNavLoans).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.navigation_loans)
        );

        view.findViewById(R.id.btnNavAdmin).setOnClickListener(v -> {
            DemoSimulatorBottomSheet bottomSheet = new DemoSimulatorBottomSheet();
            bottomSheet.show(getParentFragmentManager(), "DemoSimulatorBottomSheet");
        });

        observeRepository();
    }

    private void observeRepository() {
        repository.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;

            tvUserName.setText(user.getNama());
            String katLabel = user.getKategori().substring(0, 1).toUpperCase() + user.getKategori().substring(1);
            String catDetail = "Kategori: " + katLabel;
            if (user.isMahasiswa()) {
                catDetail += " • Simpanan Wajib " + KoperasiDemoRepository.formatRupiah(user.getSimpananWajib());
            } else {
                catDetail += " • Bebas Iuran Bulanan";
            }
            tvUserCategory.setText(catDetail);

            // Update Badge & Banner
            String status = user.getStatusVerifikasi();
            tvStatusBadge.setText(status);
            if ("TERVERIFIKASI".equals(status)) {
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_green);
                tvStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_green));
                cardKycBanner.setVisibility(View.GONE);
            } else if ("MENUNGGU_VERIFIKASI".equals(status) || "MENUNGGU_UPGRADE".equals(status)) {
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_yellow);
                tvStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_yellow));
                cardKycBanner.setVisibility(View.VISIBLE);
            } else { // BELUM_VERIF or DITOLAK
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_red);
                tvStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_red));
                cardKycBanner.setVisibility(View.VISIBLE);
            }

            // Arrears Banner
            if (user.getTunggakanIuran() > 0) {
                cardArrearsBanner.setVisibility(View.VISIBLE);
                tvArrearsText.setText("⚠️ Ada Tunggakan Iuran Bulanan " + KoperasiDemoRepository.formatRupiah(user.getTunggakanIuran()));
            } else {
                cardArrearsBanner.setVisibility(View.GONE);
            }

            // 4 Balance Pockets
            tvSaldoAktif.setText(KoperasiDemoRepository.formatRupiah(user.getSaldoAktif()));
            tvSaldoTertahan.setText(KoperasiDemoRepository.formatRupiah(user.getSaldoTertahan()));
            tvUangJaminan.setText(KoperasiDemoRepository.formatRupiah(user.getUangJaminan()));
            tvSimpananWajib.setText(KoperasiDemoRepository.formatRupiah(user.getSimpananWajib()));
        });

        repository.getCooperativePool().observe(getViewLifecycleOwner(), pool -> {
            if (pool == null) return;
            double pct = pool.getUsagePercentage();
            tvPoolPercentage.setText(String.format("%.1f%%", pct));
            progressKasPool.setProgress((int) Math.min(pct, 100));

            String poolText = "Total Kas: " + KoperasiDemoRepository.formatRupiah(pool.getTotalKas())
                    + " • Pinjaman Aktif: " + KoperasiDemoRepository.formatRupiah(pool.getTotalPinjamanAktif())
                    + " (Maks 75%: " + KoperasiDemoRepository.formatRupiah(pool.getPoolLimit75()) + ")";
            tvKasPoolDetail.setText(poolText);
        });
    }
}
