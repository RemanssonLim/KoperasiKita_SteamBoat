package com.example.demokoperasikita.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.demokoperasikita.MainActivity;
import com.example.demokoperasikita.R;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.example.demokoperasikita.utils.WindowInsetsHelper;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private CheckBox cbRememberMe;

    private KoperasiDemoRepository repository;
    private SharedPreferences preferences;

    private static final String PREF_NAME = "KoperasiLogin";
    private static final String KEY_EMAIL = "saved_email";
    private static final String KEY_REMEMBER = "remember_me";

    private static final String DEMO_OTP = "123456";

    // =========================================
    // ON CREATE
    // =========================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        // =====================================
        // SAFE AREA LOGIN
        // ATAS HIJAU, BAWAH PUTIH
        // =====================================

        WindowInsetsHelper.apply(
                this,
                R.color.kk_teal_dark,
                R.color.kk_surface,
                false,
                true
        );

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        repository = KoperasiDemoRepository.getInstance();

        preferences = getSharedPreferences(
                PREF_NAME,
                MODE_PRIVATE
        );

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);

        // INGAT SAYA

        loadRememberedEmail();

        cbRememberMe.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    if (!isChecked) {

                        preferences.edit()
                                .remove(KEY_EMAIL)
                                .remove(KEY_REMEMBER)
                                .apply();
                    }
                }
        );

        // LOGIN

        findViewById(R.id.btnLogin)
                .setOnClickListener(v ->
                        handleManualLogin());

        // LUPA PASSWORD

        findViewById(R.id.tvForgotPassword)
                .setOnClickListener(v ->
                        showForgotPasswordDialog());

        // REGISTER

        findViewById(R.id.tvRegister)
                .setOnClickListener(v ->
                        showRegisterDialog());

        // SYARAT DAN KETENTUAN

        findViewById(R.id.tvTerms)
                .setOnClickListener(v ->
                        showTermsDialog());
    }

    // =========================================
    // INGAT EMAIL PENGGUNA
    // =========================================

    private void loadRememberedEmail() {

        boolean remembered = preferences.getBoolean(
                KEY_REMEMBER,
                false
        );

        cbRememberMe.setChecked(remembered);

        if (remembered) {

            String savedEmail = preferences.getString(
                    KEY_EMAIL,
                    ""
            );

            etEmail.setText(savedEmail);
        }
    }

    private void saveRememberedEmail(String email) {

        if (cbRememberMe.isChecked()) {

            preferences.edit()
                    .putBoolean(KEY_REMEMBER, true)
                    .putString(KEY_EMAIL, email)
                    .apply();

        } else {

            preferences.edit()
                    .remove(KEY_EMAIL)
                    .remove(KEY_REMEMBER)
                    .apply();
        }
    }

    // =========================================
    // LOGIN MANUAL
    // =========================================

    private void handleManualLogin() {

        String email = etEmail.getText()
                .toString().trim();

        String pass = etPassword.getText()
                .toString().trim();

        if (email.isEmpty()) {

            etEmail.setError("Email wajib diisi");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            etEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            return;
        }

        if (pass.isEmpty()) {

            etPassword.setError("Kata sandi wajib diisi");
            etPassword.requestFocus();
            return;
        }

        if (repository.login(email, pass)) {

            saveRememberedEmail(email);

            Toast.makeText(
                    this,
                    "Login berhasil!",
                    Toast.LENGTH_SHORT
            ).show();

            openMainActivity();

        } else {

            Toast.makeText(
                    this,
                    "Email atau kata sandi salah.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // =========================================
    // BUKA BERANDA
    // =========================================

    private void openMainActivity() {

        Intent intent = new Intent(
                LoginActivity.this,
                MainActivity.class
        );

        startActivity(intent);
        finish();
    }

    // =========================================
    // PENGATURAN TAMPILAN POP-UP
    // =========================================

    private void configureDialog(AlertDialog dialog) {

        Window window = dialog.getWindow();

        if (window != null) {

            window.setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );

            int screenWidth = getResources()
                    .getDisplayMetrics().widthPixels;

            int maxWidth = (int) (
                    420 * getResources()
                            .getDisplayMetrics().density
            );

            int dialogWidth = Math.min(
                    (int) (screenWidth * 0.92),
                    maxWidth
            );

            window.setLayout(
                    dialogWidth,
                    WindowManager.LayoutParams.WRAP_CONTENT
            );

            window.addFlags(
                    WindowManager.LayoutParams.FLAG_DIM_BEHIND
            );

            window.setDimAmount(0.60f);

            window.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                            | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
            );
        }
    }

    // =========================================
    // STEP 1 : LUPA KATA SANDI
    // =========================================

    private void showForgotPasswordDialog() {

        View dialogView = LayoutInflater.from(this)
                .inflate(
                        R.layout.dialog_forgot_password,
                        null
                );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        EditText etForgotEmail =
                dialogView.findViewById(R.id.etForgotEmail);

        etForgotEmail.setText(
                etEmail.getText().toString().trim()
        );

        // TOMBOL SILANG

        dialogView.findViewById(R.id.btnCloseForgot)
                .setOnClickListener(v -> dialog.dismiss());

        // KEMBALI KE LOGIN

        dialogView.findViewById(R.id.tvForgotBack)
                .setOnClickListener(v -> dialog.dismiss());

        // KIRIM OTP

        dialogView.findViewById(R.id.btnSendOtp)
                .setOnClickListener(v -> {

                    String email = etForgotEmail.getText()
                            .toString().trim();

                    if (email.isEmpty()) {

                        etForgotEmail.setError(
                                "Email wajib diisi"
                        );

                        etForgotEmail.requestFocus();
                        return;
                    }

                    if (!Patterns.EMAIL_ADDRESS
                            .matcher(email).matches()) {

                        etForgotEmail.setError(
                                "Format email tidak valid"
                        );

                        etForgotEmail.requestFocus();
                        return;
                    }

                    dialog.dismiss();

                    Toast.makeText(
                            this,
                            "Simulasi OTP siap. Tidak ada email yang dikirim.",
                            Toast.LENGTH_SHORT
                    ).show();

                    showOtpDialog(email);
                });

        dialog.show();

        configureDialog(dialog);
    }

    // =========================================
    // STEP 2 : VERIFIKASI OTP
    // =========================================

    private void showOtpDialog(String email) {

        View dialogView = LayoutInflater.from(this)
                .inflate(
                        R.layout.dialog_verify_otp,
                        null
                );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        TextView tvOtpEmail =
                dialogView.findViewById(R.id.tvOtpEmail);

        tvOtpEmail.setText(email);

        EditText[] otpFields = {

                dialogView.findViewById(R.id.otp1),
                dialogView.findViewById(R.id.otp2),
                dialogView.findViewById(R.id.otp3),
                dialogView.findViewById(R.id.otp4),
                dialogView.findViewById(R.id.otp5),
                dialogView.findViewById(R.id.otp6)
        };

        setupOtpFields(otpFields);

        // TUTUP DIALOG

        dialogView.findViewById(R.id.btnCloseOtp)
                .setOnClickListener(v -> dialog.dismiss());

        // KEMBALI

        dialogView.findViewById(R.id.tvOtpBack)
                .setOnClickListener(v -> {

                    dialog.dismiss();

                    showForgotPasswordDialog();
                });

        // KIRIM ULANG OTP

        dialogView.findViewById(R.id.tvResendOtp)
                .setOnClickListener(v -> {

                    for (EditText field : otpFields) {

                        field.setText("");
                        field.setError(null);
                    }

                    otpFields[0].requestFocus();

                    Toast.makeText(
                            this,
                            "Kode simulasi: 123456",
                            Toast.LENGTH_SHORT
                    ).show();
                });

        // VERIFIKASI OTP

        dialogView.findViewById(R.id.btnVerifyOtp)
                .setOnClickListener(v -> {

                    StringBuilder otpBuilder =
                            new StringBuilder();

                    for (EditText field : otpFields) {

                        String digit = field.getText()
                                .toString().trim();

                        if (digit.length() != 1) {

                            field.setError(
                                    "Isi digit OTP"
                            );

                            field.requestFocus();
                            return;
                        }

                        otpBuilder.append(digit);
                    }

                    String otp = otpBuilder.toString();

                    if (!DEMO_OTP.equals(otp)) {

                        Toast.makeText(
                                this,
                                "Kode OTP simulasi salah.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    dialog.dismiss();

                    Toast.makeText(
                            this,
                            "Verifikasi simulasi berhasil!",
                            Toast.LENGTH_SHORT
                    ).show();

                    showResetPasswordDialog(email);
                });

        dialog.show();

        configureDialog(dialog);
    }

    // =========================================
    // PERPINDAHAN OTOMATIS OTP
    // =========================================

    private void setupOtpFields(EditText[] otpFields) {

        for (int i = 0; i < otpFields.length; i++) {

            final int index = i;

            otpFields[i].addTextChangedListener(
                    new TextWatcher() {

                        @Override
                        public void beforeTextChanged(
                                CharSequence s,
                                int start,
                                int count,
                                int after
                        ) {
                        }

                        @Override
                        public void onTextChanged(
                                CharSequence s,
                                int start,
                                int before,
                                int count
                        ) {

                            if (s.length() == 1
                                    && index < otpFields.length - 1) {

                                otpFields[index + 1]
                                        .requestFocus();
                            }
                        }

                        @Override
                        public void afterTextChanged(
                                Editable s
                        ) {
                        }
                    }
            );

            // BACKSPACE

            otpFields[i].setOnKeyListener(
                    (v, keyCode, event) -> {

                        if (keyCode == KeyEvent.KEYCODE_DEL
                                && event.getAction()
                                == KeyEvent.ACTION_DOWN
                                && otpFields[index].getText()
                                .length() == 0
                                && index > 0) {

                            otpFields[index - 1]
                                    .requestFocus();

                            otpFields[index - 1]
                                    .setText("");

                            return true;
                        }

                        return false;
                    }
            );
        }
    }

    // =========================================
    // STEP 3 : KATA SANDI BARU
    // =========================================

    private void showResetPasswordDialog(String email) {

        View dialogView = LayoutInflater.from(this)
                .inflate(
                        R.layout.dialog_reset_password,
                        null
                );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        EditText etNewPassword =
                dialogView.findViewById(R.id.etNewPassword);

        EditText etConfirmPassword =
                dialogView.findViewById(R.id.etConfirmPassword);

        // TOMBOL SILANG

        dialogView.findViewById(R.id.btnCloseReset)
                .setOnClickListener(v -> dialog.dismiss());

        // RESET PASSWORD SIMULASI

        dialogView.findViewById(R.id.btnResetPassword)
                .setOnClickListener(v -> {

                    String newPassword =
                            etNewPassword.getText().toString();

                    String confirmPassword =
                            etConfirmPassword.getText().toString();

                    if (newPassword.trim().length() < 6) {

                        etNewPassword.setError(
                                "Kata sandi minimal 6 karakter"
                        );

                        etNewPassword.requestFocus();
                        return;
                    }

                    if (confirmPassword.isEmpty()) {

                        etConfirmPassword.setError(
                                "Konfirmasi kata sandi wajib diisi"
                        );

                        etConfirmPassword.requestFocus();
                        return;
                    }

                    if (!newPassword.equals(confirmPassword)) {

                        etConfirmPassword.setError(
                                "Kata sandi tidak sama"
                        );

                        etConfirmPassword.requestFocus();
                        return;
                    }

                    // TIDAK MENGUBAH PASSWORD REPOSITORY
                    // TIDAK MENYIMPAN PASSWORD KE DATABASE

                    etNewPassword.setText("");
                    etConfirmPassword.setText("");

                    dialog.dismiss();

                    showResetSuccessDialog(email);
                });

        dialog.show();

        configureDialog(dialog);
    }

    // =========================================
    // STEP 4 : SIMULASI RESET SELESAI
    // =========================================

    private void showResetSuccessDialog(String email) {

        new AlertDialog.Builder(this)
                .setTitle("Simulasi Berhasil")
                .setMessage(
                        "Alur pemulihan kata sandi telah selesai.\n\n"
                                + "Ini masih versi simulasi. "
                                + "Kata sandi akun belum diubah."
                )
                .setCancelable(false)
                .setPositiveButton(
                        "Kembali ke Login",
                        (dialog, which) -> {

                            etEmail.setText(email);
                            etPassword.setText("");
                            etPassword.requestFocus();
                        }
                )
                .show();
    }

    // =========================================
    // REGISTRASI PENGGUNA
    // =========================================

    private void showRegisterDialog() {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_register, null);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        EditText etRegNama =
                dialogView.findViewById(R.id.etRegNama);

        EditText etRegEmail =
                dialogView.findViewById(R.id.etRegEmail);

        EditText etRegPassword =
                dialogView.findViewById(R.id.etRegPassword);

        RadioGroup rgKategori =
                dialogView.findViewById(R.id.rgKategori);

        TextView tvKategoriInfo =
                dialogView.findViewById(R.id.tvKategoriInfo);

        CheckBox cbTerms =
                dialogView.findViewById(R.id.cbTerms);

        // TOMBOL SILANG

        dialogView.findViewById(R.id.btnCloseRegister)
                .setOnClickListener(v -> dialog.dismiss());

        // KEMBALI KE LOGIN

        dialogView.findViewById(R.id.tvBackToLogin)
                .setOnClickListener(v -> dialog.dismiss());

        // KATEGORI DEFAULT

        rgKategori.check(R.id.rbMahasiswa);

        updateKategoriInfo(
                R.id.rbMahasiswa,
                tvKategoriInfo
        );

        rgKategori.setOnCheckedChangeListener(
                (group, checkedId) ->
                        updateKategoriInfo(
                                checkedId,
                                tvKategoriInfo
                        )
        );

        // TOMBOL DAFTAR

        dialogView.findViewById(R.id.btnSubmitReg)
                .setOnClickListener(v -> {

                    String nama = etRegNama.getText()
                            .toString().trim();

                    String email = etRegEmail.getText()
                            .toString().trim();

                    String pass = etRegPassword.getText()
                            .toString().trim();

                    if (nama.isEmpty()) {

                        etRegNama.setError(
                                "Nama lengkap wajib diisi"
                        );

                        etRegNama.requestFocus();
                        return;
                    }

                    if (email.isEmpty()) {

                        etRegEmail.setError(
                                "Email wajib diisi"
                        );

                        etRegEmail.requestFocus();
                        return;
                    }

                    if (!Patterns.EMAIL_ADDRESS
                            .matcher(email).matches()) {

                        etRegEmail.setError(
                                "Format email tidak valid"
                        );

                        etRegEmail.requestFocus();
                        return;
                    }

                    if (pass.length() < 6) {

                        etRegPassword.setError(
                                "Kata sandi minimal 6 karakter"
                        );

                        etRegPassword.requestFocus();
                        return;
                    }

                    int checkedId =
                            rgKategori.getCheckedRadioButtonId();

                    if (checkedId == -1) {

                        Toast.makeText(
                                this,
                                "Silakan pilih kategori anggota.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    // CEK PERSETUJUAN SYARAT

                    if (!cbTerms.isChecked()) {

                        new AlertDialog.Builder(this)
                                .setTitle("Persetujuan Diperlukan")
                                .setMessage(
                                        "Anda harus menyetujui "
                                                + "Syarat & Ketentuan "
                                                + "sebelum mendaftar."
                                )
                                .setNeutralButton(
                                        "Baca Ketentuan",
                                        (d, which) ->
                                                showTermsDialog()
                                )
                                .setPositiveButton(
                                        "Mengerti",
                                        null
                                )
                                .show();

                        return;
                    }

                    String kategori = "mahasiswa";

                    if (checkedId == R.id.rbDosen) {

                        kategori = "dosen";

                    } else if (checkedId == R.id.rbUmum) {

                        kategori = "umum";
                    }

                    // REGISTRASI REPOSITORY ASLI

                    if (repository.register(
                            nama,
                            email,
                            pass,
                            kategori
                    )) {

                        Toast.makeText(
                                this,
                                "Registrasi berhasil! Selamat datang.",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();

                        openMainActivity();

                    } else {

                        etRegEmail.setError(
                                "Email sudah terdaftar"
                        );

                        etRegEmail.requestFocus();

                        Toast.makeText(
                                this,
                                "Gunakan alamat email lain.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });

        dialog.show();

        configureDialog(dialog);
    }

    // =========================================
    // INFORMASI KATEGORI ANGGOTA
    // =========================================

    private void updateKategoriInfo(
            int checkedId,
            TextView tvKategoriInfo
    ) {

        if (checkedId == R.id.rbMahasiswa) {

            tvKategoriInfo.setText(
                    "Persyaratan Mahasiswa\n"
                            + "KTP + KTM + Jaminan Rp25.000\n"
                            + "Iuran wajib Rp11.000/bulan"
            );

        } else if (checkedId == R.id.rbDosen) {

            tvKategoriInfo.setText(
                    "Persyaratan Dosen\n"
                            + "KTP + Jaminan Rp25.000\n"
                            + "Bebas iuran wajib"
            );

        } else if (checkedId == R.id.rbUmum) {

            tvKategoriInfo.setText(
                    "Persyaratan Umum / Alumni\n"
                            + "KTP + Jaminan Rp25.000\n"
                            + "Bebas iuran wajib"
            );
        }
    }

    // =========================================
    // SYARAT DAN KETENTUAN - DESAIN BARU
    // =========================================

    private void showTermsDialog() {

        View dialogView = LayoutInflater.from(this)
                .inflate(
                        R.layout.dialog_terms_conditions,
                        null
                );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        LinearLayout container =
                dialogView.findViewById(
                        R.id.containerTerms
                );

        // =====================================
        // 01. KEANGGOTAAN DAN VERIFIKASI
        // =====================================

        addTermsSection(
                container,

                "01",

                "Keanggotaan & Verifikasi",

                "BR-01, BR-02, BR-03",

                "• Pendaftaran awal berstatus BELUM_VERIF. "
                        + "Pembelian, Top-Up, dan Pinjaman "
                        + "memerlukan Verifikasi KYC."

                        + "\n\n• Mahasiswa wajib mengunggah NIK, "
                        + "Foto KTP, NIM, Foto KTM, dan Bukti "
                        + "Transfer Jaminan awal Rp25.000."

                        + "\n\n• Dosen & Umum wajib NIK, "
                        + "Foto KTP, dan Bukti Jaminan Rp25.000."
        );

        // =====================================
        // 02. KOPERASIPAY DAN IURAN BULANAN
        // =====================================

        addTermsSection(
                container,

                "02",

                "KoperasiPay & Iuran Bulanan",

                "BR-04, BR-06, BR-07",

                "• Mahasiswa terverifikasi dikenakan "
                        + "Iuran Wajib Rp11.000/bulan."

                        + "\n\n  Rp10.000 Simpanan Wajib"
                        + "\n  Rp1.000 Biaya Admin"

                        + "\n\n• Jika saldo kurang saat auto-debit, "
                        + "tunggakan bertambah dan menu "
                        + "Pinjaman terkunci sementara."

                        + "\n\n• Penarikan jaminan (Resign) "
                        + "kurang dari 30 hari dikenakan "
                        + "penalti 30%."

                        + "\n\n  Pencairan: Rp17.500."

                        + "\n\n• Resign setelah 30 hari atau lebih "
                        + "cair 100% utuh."
        );

        // =====================================
        // 03. MARKETPLACE DAN ESCROW
        // =====================================

        addTermsSection(
                container,

                "03",

                "Marketplace & Escrow",

                "BR-05, BR-11",

                "• Pembayaran marketplace langsung "
                        + "dipotong dari Saldo Aktif "
                        + "dengan komisi 0%."

                        + "\n\n• Dana ditahan di Saldo Escrow "
                        + "Penjual sampai Pembeli "
                        + "mengonfirmasi 'Pesanan Selesai'."
        );

        // =====================================
        // 04. PINJAMAN DANA DARURAT
        // =====================================

        addTermsSection(
                container,

                "04",

                "Pinjaman Dana Darurat Mahasiswa",

                "BR-08, BR-09, BR-10",

                "• Khusus Mahasiswa Terverifikasi "
                        + "dengan Plafon Personal maksimal 2x "
                        + "(Jaminan + Simpanan Wajib)."

                        + "\n\n• Pengaman Kas Koperasi membatasi "
                        + "total pinjaman aktif maksimal 75% "
                        + "dari total Kas Koperasi."
        );

        // TOMBOL SILANG

        dialogView.findViewById(R.id.btnCloseTerms)
                .setOnClickListener(v -> dialog.dismiss());

        // TOMBOL SAYA MENGERTI

        dialogView.findViewById(R.id.btnUnderstandTerms)
                .setOnClickListener(v -> dialog.dismiss());

        // UKURAN SCROLL RESPONSIF

        ScrollView scrollTerms =
                dialogView.findViewById(R.id.scrollTerms);

        int screenHeight = getResources()
                .getDisplayMetrics().heightPixels;

        float density = getResources()
                .getDisplayMetrics().density;

        int maxHeight = (int) (340 * density);

        int responsiveHeight = (int) (screenHeight * 0.40f);

        ViewGroup.LayoutParams params =
                scrollTerms.getLayoutParams();

        params.height = Math.min(
                maxHeight,
                responsiveHeight
        );

        scrollTerms.setLayoutParams(params);

        // TAMPILKAN DIALOG

        dialog.show();

        configureDialog(dialog);

        scrollTerms.scrollTo(0, 0);
    }

    // =========================================
    // MEMBUAT KARTU SYARAT DAN KETENTUAN
    // =========================================

    private void addTermsSection(
            LinearLayout container,
            String number,
            String title,
            String rule,
            String body
    ) {

        View sectionView = LayoutInflater.from(this)
                .inflate(
                        R.layout.item_terms_section,
                        container,
                        false
                );

        TextView tvNumber =
                sectionView.findViewById(
                        R.id.tvTermsNumber
                );

        TextView tvTitle =
                sectionView.findViewById(
                        R.id.tvTermsTitle
                );

        TextView tvRule =
                sectionView.findViewById(
                        R.id.tvTermsRule
                );

        TextView tvBody =
                sectionView.findViewById(
                        R.id.tvTermsBody
                );

        tvNumber.setText(number);

        tvTitle.setText(title);

        tvRule.setText(rule);

        tvBody.setText(body);

        container.addView(sectionView);
    }
}