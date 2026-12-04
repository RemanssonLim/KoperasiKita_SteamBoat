package com.example.demokoperasikita.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.example.demokoperasikita.ui.auth.LoginActivity;
import com.example.demokoperasikita.ui.demo.DemoSimulatorBottomSheet;
import com.example.demokoperasikita.ui.notification.NotificationActivity;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    private KoperasiDemoRepository repository;

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvProfileCategory;
    private TextView tvProfileBadge;

    private TextView tvProfileNik;
    private TextView tvProfileNim;
    private TextView tvProfileAge;

    private TextView tvProfileTier1;
    private TextView tvProfileTier2;

    private AlertDialog activeDialog;

    // =========================================
    // CREATE VIEW
    // =========================================

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        return inflater.inflate(
                R.layout.fragment_profile,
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

        repository =
                KoperasiDemoRepository.getInstance();

        initializeViews(view);

        setupNavigation(view);

        observeUser();
    }

    // =========================================
    // INITIALIZE VIEW
    // =========================================

    private void initializeViews(View view) {

        tvProfileName = view.findViewById(
                R.id.tvProfileName
        );

        tvProfileEmail = view.findViewById(
                R.id.tvProfileEmail
        );

        tvProfileCategory = view.findViewById(
                R.id.tvProfileCategory
        );

        tvProfileBadge = view.findViewById(
                R.id.tvProfileBadge
        );

        tvProfileNik = view.findViewById(
                R.id.tvProfileNik
        );

        tvProfileNim = view.findViewById(
                R.id.tvProfileNim
        );

        tvProfileAge = view.findViewById(
                R.id.tvProfileAge
        );

        tvProfileTier1 = view.findViewById(
                R.id.tvProfileTier1
        );

        tvProfileTier2 = view.findViewById(
                R.id.tvProfileTier2
        );
    }

    // =========================================
    // NAVIGASI
    // =========================================

    private void setupNavigation(View view) {

        // VERIFIKASI KYC

        view.findViewById(R.id.btnProfileKyc)
                .setOnClickListener(v -> {

                    Navigation.findNavController(view)
                            .navigate(
                                    R.id.kycVerificationFragment
                            );
                });

        // RIWAYAT TRANSAKSI

        view.findViewById(R.id.btnProfileHistory)
                .setOnClickListener(v -> {

                    Navigation.findNavController(view)
                            .navigate(
                                    R.id.transactionHistoryFragment
                            );
                });

        // AUDIT LOG

        view.findViewById(R.id.btnProfileAuditLog)
                .setOnClickListener(v -> {

                    Navigation.findNavController(view)
                            .navigate(
                                    R.id.auditLogFragment
                            );
                });

        // PENGATURAN

        view.findViewById(R.id.btnProfileSettings)
                .setOnClickListener(v -> {

                    showSettingsDialog();
                });

        // CONTROL DEMO

        view.findViewById(R.id.btnProfileAdminDemo)
                .setOnClickListener(v -> {

                    if (getParentFragmentManager()
                            .findFragmentByTag(
                                    "DemoSimulatorBottomSheet"
                            ) != null) {

                        return;
                    }

                    DemoSimulatorBottomSheet sheet =
                            new DemoSimulatorBottomSheet();

                    sheet.show(
                            getParentFragmentManager(),
                            "DemoSimulatorBottomSheet"
                    );
                });

        // LOGOUT

        view.findViewById(R.id.btnProfileLogout)
                .setOnClickListener(v -> {

                    showLogoutConfirmation();
                });
    }

    // =========================================
    // OBSERVE DATA ANGGOTA
    // =========================================

    private void observeUser() {

        repository.getCurrentUser().observe(
                getViewLifecycleOwner(),
                user -> {

                    if (user == null) {

                        clearProfile();

                        return;
                    }

                    tvProfileName.setText(
                            safeText(
                                    user.getNama(),
                                    "Nama Anggota"
                            )
                    );

                    tvProfileEmail.setText(
                            safeText(
                                    user.getEmail(),
                                    "-"
                            )
                    );

                    tvProfileCategory.setText(
                            formatCategory(
                                    user.getKategori()
                            )
                    );

                    // NIK DISAMARKAN

                    tvProfileNik.setText(
                            maskNik(
                                    user.getNik()
                            )
                    );

                    // NIM

                    tvProfileNim.setText(
                            safeText(
                                    user.getNim(),
                                    "-"
                            )
                    );

                    // UMUR AKUN

                    if (user.isVerified()) {

                        tvProfileAge.setText(

                                Math.max(
                                        0,
                                        user.getAccountAgeDays()
                                ) + " Hari"
                        );

                    } else {

                        tvProfileAge.setText(
                                "Belum terverifikasi"
                        );
                    }

                    // PINJAMAN LUNAS

                    tvProfileTier1.setText(

                            user.getPinjamanLunasTier1Count()
                                    + " Kali"
                    );

                    tvProfileTier2.setText(

                            user.getPinjamanLunasTier2Count()
                                    + " Kali"
                    );

                    // STATUS VERIFIKASI

                    updateVerificationBadge(
                            user.isVerified(),
                            user.getStatusVerifikasi()
                    );
                }
        );
    }

    // =========================================
    // STATUS VERIFIKASI
    // =========================================

    private void updateVerificationBadge(
            boolean verified,
            String status
    ) {

        if (verified) {

            tvProfileBadge.setText(
                    "Anggota Terverifikasi"
            );

            applyBadge(
                    R.drawable.bg_badge_green,
                    R.color.kk_success
            );

        } else if ("MENUNGGU_VERIFIKASI".equals(status)) {

            tvProfileBadge.setText(
                    "Menunggu Verifikasi"
            );

            applyBadge(
                    R.drawable.bg_badge_yellow,
                    R.color.kk_pending
            );

        } else if ("MENUNGGU_UPGRADE".equals(status)) {

            tvProfileBadge.setText(
                    "Menunggu Upgrade"
            );

            applyBadge(
                    R.drawable.bg_badge_yellow,
                    R.color.kk_pending
            );

        } else if ("DITOLAK".equals(status)) {

            tvProfileBadge.setText(
                    "Verifikasi Ditolak"
            );

            applyBadge(
                    R.drawable.bg_badge_red,
                    R.color.kk_error
            );

        } else {

            tvProfileBadge.setText(
                    "Belum Terverifikasi"
            );

            applyBadge(
                    R.drawable.bg_badge_yellow,
                    R.color.kk_pending
            );
        }
    }

    private void applyBadge(
            int background,
            int textColor
    ) {

        tvProfileBadge.setBackgroundResource(
                background
        );

        tvProfileBadge.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        textColor
                )
        );
    }

    // =========================================
    // PENGATURAN
    // =========================================

    private void showSettingsDialog() {

        if (activeDialog != null) return;

        String[] menus = {

                "Notifikasi",

                "Privasi dan Data",

                "Tentang KoperasiKita"
        };

        activeDialog =
                new AlertDialog.Builder(requireContext())

                        .setTitle(
                                "Pengaturan"
                        )

                        .setItems(
                                menus,
                                (dialog, which) -> {

                                    if (which == 0) {

                                        Intent intent =
                                                new Intent(
                                                        requireContext(),
                                                        NotificationActivity.class
                                                );

                                        startActivity(intent);

                                    } else if (which == 1) {

                                        showPrivacyInformation();

                                    } else if (which == 2) {

                                        showAboutApplication();
                                    }
                                }
                        )

                        .setNegativeButton(
                                "Tutup",
                                null
                        )

                        .create();

        activeDialog.setOnDismissListener(dialog -> {

            if (activeDialog == dialog) {

                activeDialog = null;
            }
        });

        activeDialog.show();
    }

    // =========================================
    // PRIVASI
    // =========================================

    private void showPrivacyInformation() {

        showInformationDialog(

                "Privasi dan Data",

                "KoperasiKita saat ini berjalan "
                        + "dalam mode simulasi."

                        + "\n\nNIK disamarkan pada halaman "
                        + "profil untuk mengurangi "
                        + "paparan data identitas."

                        + "\n\nGunakan akun, identitas, "
                        + "dokumen, dan saldo dummy "
                        + "selama pengujian aplikasi."

                        + "\n\nPengelolaan keamanan data "
                        + "produksi belum diimplementasikan "
                        + "pada halaman ini."
        );
    }

    // =========================================
    // TENTANG APLIKASI
    // =========================================

    private void showAboutApplication() {

        showInformationDialog(

                "Tentang KoperasiKita",

                "KoperasiKita"

                        + "\nEkosistem Koperasi Kampus"

                        + "\n\nAplikasi anggota koperasi "
                        + "untuk pengelolaan simpanan, "
                        + "KoperasiPay, pinjaman dana darurat, "
                        + "serta marketplace berbasis Escrow."

                        + "\n\nStatus: Mode Simulasi"

                        + "\n\n© 2026 KoperasiKita"
        );
    }

    private void showInformationDialog(
            String title,
            String message
    ) {

        activeDialog =
                new AlertDialog.Builder(requireContext())

                        .setTitle(title)

                        .setMessage(message)

                        .setPositiveButton(
                                "Mengerti",
                                null
                        )

                        .create();

        activeDialog.setOnDismissListener(dialog -> {

            if (activeDialog == dialog) {

                activeDialog = null;
            }
        });

        activeDialog.show();
    }

    // =========================================
    // KONFIRMASI LOGOUT
    // =========================================

    private void showLogoutConfirmation() {

        if (activeDialog != null) return;

        activeDialog =
                new AlertDialog.Builder(requireContext())

                        .setTitle(
                                "Keluar dari Akun?"
                        )

                        .setMessage(

                                "Kamu akan kembali ke "
                                        + "halaman masuk KoperasiKita."

                                        + "\n\nKamu dapat masuk kembali "
                                        + "atau menggunakan akun demo lainnya."
                        )

                        .setNegativeButton(
                                "Batal",
                                null
                        )

                        .setPositiveButton(
                                "Keluar",
                                (dialog, which) -> logout()
                        )

                        .create();

        activeDialog.setOnDismissListener(dialog -> {

            if (activeDialog == dialog) {

                activeDialog = null;
            }
        });

        activeDialog.show();

        activeDialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setTextColor(

                ContextCompat.getColor(
                        requireContext(),
                        R.color.kk_error
                )
        );
    }

    private void logout() {

        Intent intent =
                new Intent(
                        requireContext(),
                        LoginActivity.class
                );

        intent.addFlags(

                Intent.FLAG_ACTIVITY_NEW_TASK

                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        requireActivity().finish();
    }

    // =========================================
    // HELPER NIK
    // =========================================

    private String maskNik(String nik) {

        if (nik == null
                || nik.trim().isEmpty()) {

            return "Belum diisi";
        }

        nik = nik.trim();

        if (nik.length() <= 4) {

            return "••••";
        }

        StringBuilder masked =
                new StringBuilder();

        for (int i = 0; i < nik.length() - 4; i++) {

            masked.append("•");
        }

        masked.append(

                nik.substring(
                        nik.length() - 4
                )
        );

        return masked.toString();
    }

    // =========================================
    // HELPER KATEGORI
    // =========================================

    private String formatCategory(
            String category
    ) {

        if (category == null
                || category.trim().isEmpty()) {

            return "Anggota";
        }

        switch (category.trim()
                .toLowerCase(Locale.ROOT)) {

            case "mahasiswa":

                return "Mahasiswa";

            case "dosen":

                return "Dosen";

            case "umum":

                return "Umum";

            default:

                return category;
        }
    }

    private String safeText(
            String value,
            String fallback
    ) {

        return value == null
                || value.trim().isEmpty()

                ? fallback
                : value;
    }

    // =========================================
    // CLEAR PROFILE
    // =========================================

    private void clearProfile() {

        tvProfileName.setText(
                "Data Anggota Tidak Tersedia"
        );

        tvProfileEmail.setText("-");

        tvProfileCategory.setText("-");

        tvProfileNik.setText("-");

        tvProfileNim.setText("-");

        tvProfileAge.setText("-");

        tvProfileTier1.setText("0 Kali");

        tvProfileTier2.setText("0 Kali");

        tvProfileBadge.setText(
                "Tidak Ada Data"
        );

        applyBadge(
                R.drawable.bg_badge_yellow,
                R.color.kk_pending
        );
    }

    @Override
    public void onDestroyView() {

        if (activeDialog != null) {

            activeDialog.dismiss();
        }

        activeDialog = null;

        super.onDestroyView();
    }
}