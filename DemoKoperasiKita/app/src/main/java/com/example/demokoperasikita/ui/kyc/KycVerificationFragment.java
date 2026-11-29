package com.example.demokoperasikita.ui.kyc;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

public class KycVerificationFragment extends Fragment {

    private KoperasiDemoRepository repository;

    private TextView tvKycStatusTitle, tvKycStatusDetail;
    private RadioGroup rgKycCategory;
    private RadioButton rbKycMahasiswa, rbKycDosen, rbKycUmum;
    private EditText etNik, etNim;
    private TextInputLayout tilNim;
    private MaterialButton btnPickKtp, btnPickKtm, btnPickJaminan, btnSubmitKyc;

    private Uri ktpUri, ktmUri, jaminanUri;

    private final ActivityResultLauncher<String> pickKtpLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    ktpUri = uri;
                    btnPickKtp.setText("✓ Foto KTP Dipilih");
                    btnPickKtp.setStrokeColorResource(R.color.status_green);
                }
            }
    );

    private final ActivityResultLauncher<String> pickKtmLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    ktmUri = uri;
                    btnPickKtm.setText("✓ Foto KTM Dipilih");
                    btnPickKtm.setStrokeColorResource(R.color.status_green);
                }
            }
    );

    private final ActivityResultLauncher<String> pickJaminanLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    jaminanUri = uri;
                    btnPickJaminan.setText("✓ Bukti Transfer Jaminan Dipilih");
                    btnPickJaminan.setStrokeColorResource(R.color.status_green);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kyc_verification, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        tvKycStatusTitle = view.findViewById(R.id.tvKycStatusTitle);
        tvKycStatusDetail = view.findViewById(R.id.tvKycStatusDetail);
        rgKycCategory = view.findViewById(R.id.rgKycCategory);
        rbKycMahasiswa = view.findViewById(R.id.rbKycMahasiswa);
        rbKycDosen = view.findViewById(R.id.rbKycDosen);
        rbKycUmum = view.findViewById(R.id.rbKycUmum);
        etNik = view.findViewById(R.id.etNik);
        etNim = view.findViewById(R.id.etNim);
        tilNim = view.findViewById(R.id.tilNim);

        btnPickKtp = view.findViewById(R.id.btnPickKtp);
        btnPickKtm = view.findViewById(R.id.btnPickKtm);
        btnPickJaminan = view.findViewById(R.id.btnPickJaminan);
        btnSubmitKyc = view.findViewById(R.id.btnSubmitKyc);

        btnPickKtp.setOnClickListener(v -> pickKtpLauncher.launch("image/*"));
        btnPickKtm.setOnClickListener(v -> pickKtmLauncher.launch("image/*"));
        btnPickJaminan.setOnClickListener(v -> pickJaminanLauncher.launch("image/*"));

        rgKycCategory.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbKycMahasiswa) {
                tilNim.setVisibility(View.VISIBLE);
                btnPickKtm.setVisibility(View.VISIBLE);
            } else {
                tilNim.setVisibility(View.GONE);
                btnPickKtm.setVisibility(View.GONE);
            }
        });

        btnSubmitKyc.setOnClickListener(v -> handleSubmitKyc());

        observeCurrentUser();
    }

    private void observeCurrentUser() {
        repository.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;

            tvKycStatusTitle.setText("Status Verifikasi: " + user.getStatusVerifikasi());

            if (user.isMahasiswa()) {
                rbKycMahasiswa.setChecked(true);
                tilNim.setVisibility(View.VISIBLE);
                btnPickKtm.setVisibility(View.VISIBLE);
            } else if ("dosen".equalsIgnoreCase(user.getKategori())) {
                rbKycDosen.setChecked(true);
                tilNim.setVisibility(View.GONE);
                btnPickKtm.setVisibility(View.GONE);
            } else {
                rbKycUmum.setChecked(true);
                tilNim.setVisibility(View.GONE);
                btnPickKtm.setVisibility(View.GONE);
            }

            if (user.getNik() != null) etNik.setText(user.getNik());
            if (user.getNim() != null) etNim.setText(user.getNim());

            if ("TERVERIFIKASI".equals(user.getStatusVerifikasi())) {
                tvKycStatusDetail.setText("Akun Anda telah terverifikasi penuh. Anda dapat mengajukan upgrade kategori di bawah ini.");
                btnSubmitKyc.setText("AJUKAN UPGRADE KATEGORI KE MAHASISWA");
            } else if ("MENUNGGU_VERIFIKASI".equals(user.getStatusVerifikasi()) || "MENUNGGU_UPGRADE".equals(user.getStatusVerifikasi())) {
                tvKycStatusDetail.setText("Pengajuan verifikasi/upgrade sedang ditinjau oleh Admin. Gunakan Panel Control Demo di kanan atas toolbar untuk menyetujui.");
            } else if ("DITOLAK".equals(user.getStatusVerifikasi())) {
                tvKycStatusDetail.setText("Pengajuan ditolak. Alasan: " + (user.getAlasanPenolakan() != null ? user.getAlasanPenolakan() : "-"));
            }
        });
    }

    private void handleSubmitKyc() {
        User u = repository.getCurrentUser().getValue();
        if (u == null) return;

        if (u.isVerified() && !"mahasiswa".equals(u.getKategori())) {
            // Upgrade request flow
            if (ktmUri == null) {
                Toast.makeText(requireContext(), "Harap unggah Foto KTM untuk pengajuan upgrade ke Mahasiswa.", Toast.LENGTH_SHORT).show();
                return;
            }
            repository.requestCategoryUpgrade(ktmUri.toString());
            Toast.makeText(requireContext(), "Pengajuan Upgrade dikirim! Gunakan Panel Control Demo untuk menyetujui.", Toast.LENGTH_LONG).show();
            Navigation.findNavController(requireView()).navigateUp();
            return;
        }

        String nik = etNik.getText().toString().trim();
        String nim = etNim.getText().toString().trim();

        if (nik.length() != 16) {
            Toast.makeText(requireContext(), "NIK harus terdiri dari 16 digit angka.", Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedCategory = rgKycCategory.getCheckedRadioButtonId();
        String selectedCategory = "mahasiswa";
        if (checkedCategory == R.id.rbKycDosen) selectedCategory = "dosen";
        else if (checkedCategory == R.id.rbKycUmum) selectedCategory = "umum";

        if ("mahasiswa".equals(selectedCategory) && nim.isEmpty()) {
            Toast.makeText(requireContext(), "NIM Mahasiswa wajib diisi.", Toast.LENGTH_SHORT).show();
            return;
        }

        repository.updateCategoryBeforeVerif(selectedCategory);
        repository.submitKyc(
                nik,
                nim,
                ktpUri != null ? ktpUri.toString() : "demo_ktp.jpg",
                ktmUri != null ? ktmUri.toString() : "demo_ktm.jpg",
                jaminanUri != null ? jaminanUri.toString() : "demo_jaminan.jpg"
        );

        Toast.makeText(requireContext(), "Dokumen KYC & Jaminan Rp25.000 berhasil dikirim! Silakan setujui via Panel Control Demo.", Toast.LENGTH_LONG).show();
        Navigation.findNavController(requireView()).navigateUp();
    }
}
