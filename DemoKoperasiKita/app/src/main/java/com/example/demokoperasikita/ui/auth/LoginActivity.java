package com.example.demokoperasikita.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.demokoperasikita.MainActivity;
import com.example.demokoperasikita.R;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private KoperasiDemoRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        repository = KoperasiDemoRepository.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        findViewById(R.id.btnLogin).setOnClickListener(v -> handleManualLogin());

        // Quick Preset Logins
        findViewById(R.id.btnPresetBudi).setOnClickListener(v -> loginPreset("budi.mhs@kampus.ac.id", "123456"));
        findViewById(R.id.btnPresetSiti).setOnClickListener(v -> loginPreset("siti.baru@kampus.ac.id", "123456"));
        findViewById(R.id.btnPresetHendra).setOnClickListener(v -> loginPreset("dr.hendra@kampus.ac.id", "123456"));
        findViewById(R.id.btnPresetAndi).setOnClickListener(v -> loginPreset("andi.alumni@gmail.com", "123456"));

        findViewById(R.id.tvRegister).setOnClickListener(v -> showRegisterDialog());
        findViewById(R.id.tvTerms).setOnClickListener(v -> showTermsDialog());
    }

    private void handleManualLogin() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Harap isi email dan kata sandi.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (repository.login(email, pass)) {
            Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Email atau kata sandi salah.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loginPreset(String email, String password) {
        if (repository.login(email, password)) {
            Toast.makeText(this, "Quick Login Berhasil!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Gagal login ke akun preset.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRegisterDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_register, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        EditText etRegNama = dialogView.findViewById(R.id.etRegNama);
        EditText etRegEmail = dialogView.findViewById(R.id.etRegEmail);
        EditText etRegPassword = dialogView.findViewById(R.id.etRegPassword);
        RadioGroup rgKategori = dialogView.findViewById(R.id.rgKategori);
        CheckBox cbTerms = dialogView.findViewById(R.id.cbTerms);

        dialogView.findViewById(R.id.btnSubmitReg).setOnClickListener(v -> {
            String nama = etRegNama.getText().toString().trim();
            String email = etRegEmail.getText().toString().trim();
            String pass = etRegPassword.getText().toString().trim();

            if (nama.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Harap lengkapi semua kolom registrasi.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!cbTerms.isChecked()) {
                Toast.makeText(this, "Anda harus menyetujui Syarat & Ketentuan.", Toast.LENGTH_SHORT).show();
                return;
            }

            String kategori = "mahasiswa";
            int checkedId = rgKategori.getCheckedRadioButtonId();
            if (checkedId == R.id.rbDosen) {
                kategori = "dosen";
            } else if (checkedId == R.id.rbUmum) {
                kategori = "umum";
            }

            if (repository.register(nama, email, pass, kategori)) {
                Toast.makeText(this, "Registrasi berhasil! Selamat datang.", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Email sudah terdaftar. Gunakan email lain.", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showTermsDialog() {
        String termsContent = "SYARAT & KETENTUAN KOPERASIKITA (T&C)\n\n" +
                "1. KEANGGOTAAN & VERIFIKASI (BR-01, BR-02, BR-03):\n" +
                "• Pendaftaran awal berstatus BELUM_VERIF. Pembelian, Top-Up, dan Pinjaman memerlukan Verifikasi KYC.\n" +
                "• Mahasiswa wajib mengunggah NIK, Foto KTP, NIM, Foto KTM, dan Bukti Transfer Jaminan awal Rp 25.000.\n" +
                "• Dosen & Umum wajib NIK, Foto KTP, dan Bukti Jaminan Rp 25.000.\n\n" +
                "2. DOMPET KOPERASIPAY & IURAN BULANAN (BR-04, BR-06, BR-07):\n" +
                "• Mahasiswa terverifikasi dikenakan Iuran Wajib Rp 11.000/bulan (Rp 10.000 Simpanan Wajib + Rp 1.000 Biaya Admin).\n" +
                "• Jika saldo kurang saat auto-debit, tunggakan bertambah dan menu Pinjaman terkunci sementara.\n" +
                "• Penarikan jaminan (Resign) < 30 hari dikenakan pinalti 30% (pencairan Rp 17.500). Resign >= 30 hari cair 100% utuh.\n\n" +
                "3. MARKETPLACE & REKBER ESCROW (BR-05, BR-11):\n" +
                "• Pembayaran marketplace langsung dipotong dari Saldo Aktif dengan komisi 0%.\n" +
                "• Dana ditahan di Saldo Escrow Penjual sampai Pembeli mengonfirmasi 'Pesanan Selesai'.\n\n" +
                "4. PINJAMAN DANA DARURAT MAHASISWA (BR-08, BR-09, BR-10):\n" +
                "• Khusus Mahasiswa Terverifikasi dengan Plafon Personal max 2x (Jaminan + Simpanan Wajib).\n" +
                "• Pengaman Kas Koperasi membatasi total pinjaman aktif max 75% dari total Kas Koperasi.";

        new AlertDialog.Builder(this)
                .setTitle("Syarat & Ketentuan (T&C)")
                .setMessage(termsContent)
                .setPositiveButton("Saya Mengerti", null)
                .show();
    }
}
