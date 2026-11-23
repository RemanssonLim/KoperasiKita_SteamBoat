CREATE DATABASE IF NOT EXISTS db_koperasi_kampus;
USE db_koperasi_kampus;

-- 1. User accounts, cooperative membership, and verification
CREATE TABLE pengguna (
    id INT AUTO_INCREMENT,
    nama_lengkap VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    kata_sandi VARCHAR(255) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    peran ENUM('anggota', 'admin_aplikasi', 'kepala_koperasi') NOT NULL DEFAULT 'anggota',
    kategori_akun ENUM('mahasiswa', 'dosen', 'umum') NOT NULL,
    nik VARCHAR(16) NOT NULL,
    nim VARCHAR(30) NULL,
    status_verifikasi ENUM('BELUM_VERIF', 'MENUNGGU', 'TERVERIFIKASI', 'DITOLAK', 'MENUNGGU_UPGRADE', 'DIBLOKIR') NOT NULL DEFAULT 'BELUM_VERIF',
    alasan_penolakan TEXT NULL,
    tanggal_terverifikasi TIMESTAMP NULL,
    tanggal_tagih_bulanan INT NULL,
    versi_sesi INT NOT NULL DEFAULT 1,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_pengguna_email (email),
    UNIQUE KEY uq_pengguna_no_hp (no_hp),
    UNIQUE KEY uq_pengguna_nik (nik),
    UNIQUE KEY uq_pengguna_nim (nim),
    CHECK (
        tanggal_tagih_bulanan IS NULL
        OR (tanggal_tagih_bulanan >= 1 AND tanggal_tagih_bulanan <= 28)
    ),
    CHECK (versi_sesi >= 1)
) ENGINE=InnoDB;

-- 2. Verification documents (KTP, KTM, and initial guarantee transfer proof)
CREATE TABLE dokumen_verifikasi (
    id INT AUTO_INCREMENT,
    id_pengguna INT NOT NULL,
    jenis_pengajuan ENUM('DAFTAR_BARU', 'UPGRADE_MAHASISWA', 'VERIF_ULANG') NOT NULL,
    kategori_tujuan ENUM('mahasiswa', 'dosen', 'umum') NOT NULL,
    foto_ktp VARCHAR(255) NOT NULL,
    foto_ktm VARCHAR(255) NULL,
    bukti_transfer_jaminan VARCHAR(255) NULL,
    status ENUM('MENUNGGU', 'DISETUJUI', 'DITOLAK') NOT NULL DEFAULT 'MENUNGGU',
    diverifikasi_oleh INT NULL,
    waktu_verifikasi TIMESTAMP NULL,
    catatan_admin TEXT NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (diverifikasi_oleh)
        REFERENCES pengguna(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 3. Member digital wallet (active balance, escrow, guarantee, mandatory savings, arrears)
CREATE TABLE dompet (
    id INT AUTO_INCREMENT,
    id_pengguna INT NOT NULL,
    saldo_aktif DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    saldo_tertahan DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    uang_jaminan DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    simpanan_wajib DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    tunggakan_iuran DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    dibekukan BOOLEAN NOT NULL DEFAULT FALSE,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_dompet_id_pengguna (id_pengguna),
    FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (saldo_aktif >= 0),
    CHECK (saldo_tertahan >= 0),
    CHECK (uang_jaminan >= 0),
    CHECK (simpanan_wajib >= 0),
    CHECK (tunggakan_iuran >= 0)
) ENGINE=InnoDB;

-- 4. Immutable wallet ledger / mutation history
CREATE TABLE mutasi_dompet (
    id INT AUTO_INCREMENT,
    kode_mutasi VARCHAR(50) NOT NULL,
    id_dompet INT NOT NULL,
    jenis_kantong ENUM('SALDO_AKTIF', 'TERTAHAN', 'JAMINAN', 'SIMPANAN_WAJIB', 'TUNGGAKAN') NOT NULL,
    arah_dana ENUM('MASUK', 'KELUAR') NOT NULL,
    nominal DECIMAL(15,2) NOT NULL,
    saldo_sebelum DECIMAL(15,2) NOT NULL,
    saldo_sesudah DECIMAL(15,2) NOT NULL,
    sumber_transaksi ENUM('JAMINAN_AWAL', 'TOPUP', 'TARIK_SALDO', 'BELANJA', 'CAIR_JUALAN', 'IURAN_BULANAN', 'CAIR_PINJAMAN', 'BAYAR_PINJAMAN', 'RESIGN') NOT NULL,
    id_referensi INT NULL,
    keterangan VARCHAR(255) NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_mutasi_dompet_kode (kode_mutasi),
    FOREIGN KEY (id_dompet)
        REFERENCES dompet(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (nominal > 0),
    CHECK (saldo_sebelum >= 0),
    CHECK (saldo_sesudah >= 0)
) ENGINE=InnoDB;

-- 5. Top-up, withdrawal, and resign guarantee refund requests
CREATE TABLE pengajuan_saldo (
    id INT AUTO_INCREMENT,
    kode_pengajuan VARCHAR(50) NOT NULL,
    id_pengguna INT NOT NULL,
    jenis_pengajuan ENUM('TOPUP', 'TARIK_SALDO', 'TARIK_JAMINAN_RESIGN') NOT NULL,
    nominal_pengajuan DECIMAL(15,2) NOT NULL,
    potongan_pinalti DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    potongan_tunggakan DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    nominal_bersih DECIMAL(15,2) NOT NULL,
    nama_bank VARCHAR(100) NULL,
    nomor_rekening VARCHAR(50) NULL,
    nama_pemilik_rekening VARCHAR(150) NULL,
    bukti_transfer VARCHAR(255) NULL,
    status ENUM('MENUNGGU', 'DISETUJUI', 'DITOLAK') NOT NULL DEFAULT 'MENUNGGU',
    diverifikasi_oleh INT NULL,
    waktu_verifikasi TIMESTAMP NULL,
    alasan_penolakan TEXT NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_pengajuan_saldo_kode (kode_pengajuan),
    FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (diverifikasi_oleh)
        REFERENCES pengguna(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CHECK (nominal_pengajuan > 0),
    CHECK (potongan_pinalti >= 0),
    CHECK (potongan_tunggakan >= 0),
    CHECK (nominal_bersih >= 0)
) ENGINE=InnoDB;

-- 6. Monthly mandatory savings & admin fee billing
CREATE TABLE tagihan_iuran_bulanan (
    id INT AUTO_INCREMENT,
    id_pengguna INT NOT NULL,
    periode_bulan CHAR(7) NOT NULL,
    nominal_simpanan DECIMAL(15,2) NOT NULL DEFAULT 10000.00,
    biaya_admin DECIMAL(15,2) NOT NULL DEFAULT 1000.00,
    total_tagihan DECIMAL(15,2) NOT NULL DEFAULT 11000.00,
    status ENUM('LUNAS_OTOMATIS', 'TERTUNGGAK', 'LUNAS_SAAT_TOPUP') NOT NULL,
    tanggal_jatuh_tempo DATE NOT NULL,
    waktu_lunas TIMESTAMP NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_tagihan_pengguna_periode (id_pengguna, periode_bulan),
    FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (nominal_simpanan >= 0),
    CHECK (biaya_admin >= 0),
    CHECK (total_tagihan >= 0)
) ENGINE=InnoDB;

-- 7. Cooperative treasury summary (single row id = 1)
CREATE TABLE kas_koperasi (
    id INT NOT NULL,
    total_uang_jaminan DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    total_simpanan_wajib DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    total_pinjaman_aktif DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    pendapatan_admin DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    pendapatan_bunga DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    pendapatan_pinalti DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CHECK (id = 1),
    CHECK (total_uang_jaminan >= 0),
    CHECK (total_simpanan_wajib >= 0),
    CHECK (total_pinjaman_aktif >= 0),
    CHECK (pendapatan_admin >= 0),
    CHECK (pendapatan_bunga >= 0),
    CHECK (pendapatan_pinalti >= 0)
) ENGINE=InnoDB;

-- 8. Marketplace products, services, used items, and equipment rentals
CREATE TABLE produk_marketplace (
    id INT AUTO_INCREMENT,
    id_penjual INT NOT NULL,
    kategori ENUM('MAKANAN_PRODUK', 'JASA_SKILL', 'BARANG_BEKAS', 'SEWA_ALAT') NOT NULL,
    nama_produk VARCHAR(200) NOT NULL,
    deskripsi TEXT NULL,
    harga DECIMAL(15,2) NOT NULL,
    satuan_harga ENUM('PER_ITEM', 'PER_JAM', 'PER_HARI', 'PER_PAKET') NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    deposit_sewa DECIMAL(15,2) NULL DEFAULT 0.00,
    adalah_po_festival BOOLEAN NOT NULL DEFAULT FALSE,
    batas_waktu_po TIMESTAMP NULL,
    foto_produk VARCHAR(255) NULL,
    status ENUM('AKTIF', 'HABIS', 'DIARSIPKAN', 'DITURUNKAN_ADMIN') NOT NULL DEFAULT 'AKTIF',
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (id_penjual)
        REFERENCES pengguna(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (harga >= 0),
    CHECK (stok >= 0),
    CHECK (deposit_sewa IS NULL OR deposit_sewa >= 0)
) ENGINE=InnoDB;

-- 9. Marketplace orders and equipment rentals
CREATE TABLE pesanan_marketplace (
    id INT AUTO_INCREMENT,
    kode_pesanan VARCHAR(50) NOT NULL,
    id_pembeli INT NOT NULL,
    id_penjual INT NOT NULL,
    total_bayar DECIMAL(15,2) NOT NULL,
    komisi_koperasi DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    status ENUM('DIBAYAR_TERTAHAN', 'DIPROSES', 'DIKIRIM_ATAU_DISEWA', 'SELESAI', 'SENGKETA', 'DIKEMBALIKAN', 'DIBATALKAN') NOT NULL,
    catatan_pembeli TEXT NULL,
    mulai_sewa TIMESTAMP NULL,
    selesai_sewa TIMESTAMP NULL,
    waktu_selesai TIMESTAMP NULL,
    batas_rilis_otomatis TIMESTAMP NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_pesanan_marketplace_kode (kode_pesanan),
    FOREIGN KEY (id_pembeli)
        REFERENCES pengguna(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (id_penjual)
        REFERENCES pengguna(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (total_bayar >= 0),
    CHECK (komisi_koperasi >= 0),
    CHECK (
        selesai_sewa IS NULL
        OR mulai_sewa IS NULL
        OR selesai_sewa >= mulai_sewa
    )
) ENGINE=InnoDB;

-- 10. Order line items
CREATE TABLE detail_pesanan_marketplace (
    id INT AUTO_INCREMENT,
    id_pesanan INT NOT NULL,
    id_produk INT NOT NULL,
    nama_produk_saat_beli VARCHAR(200) NOT NULL,
    harga_satuan_saat_beli DECIMAL(15,2) NOT NULL,
    jumlah INT NOT NULL,
    durasi_sewa INT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (id_pesanan)
        REFERENCES pesanan_marketplace(id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (id_produk)
        REFERENCES produk_marketplace(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (harga_satuan_saat_beli >= 0),
    CHECK (jumlah > 0),
    CHECK (durasi_sewa IS NULL OR durasi_sewa > 0),
    CHECK (subtotal >= 0)
) ENGINE=InnoDB;

-- 11. Loan tiers and interest/penalty rules
CREATE TABLE tingkat_pinjaman (
    id INT AUTO_INCREMENT,
    level_tier INT NOT NULL,
    nama_tier VARCHAR(100) NOT NULL,
    plafon_minimal DECIMAL(15,2) NOT NULL,
    plafon_maksimal DECIMAL(15,2) NOT NULL,
    tenor_maksimal_bulan INT NOT NULL,
    bunga_per_bulan DECIMAL(5,2) NOT NULL,
    denda_per_hari DECIMAL(15,2) NOT NULL,
    batas_maksimal_denda DECIMAL(5,2) NOT NULL,
    masa_tenggang_hari INT NOT NULL DEFAULT 3,
    syarat_simpanan_wajib DECIMAL(15,2) NOT NULL,
    syarat_lunas_tier_sebelumnya INT NOT NULL DEFAULT 0,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_tingkat_pinjaman_level (level_tier),
    CHECK (level_tier > 0),
    CHECK (plafon_minimal >= 0),
    CHECK (plafon_maksimal >= plafon_minimal),
    CHECK (tenor_maksimal_bulan > 0),
    CHECK (bunga_per_bulan >= 0),
    CHECK (denda_per_hari >= 0),
    CHECK (batas_maksimal_denda >= 0),
    CHECK (masa_tenggang_hari >= 0),
    CHECK (syarat_simpanan_wajib >= 0),
    CHECK (syarat_lunas_tier_sebelumnya >= 0)
) ENGINE=InnoDB;

-- 12. Member loans
CREATE TABLE pinjaman (
    id INT AUTO_INCREMENT,
    kode_pinjaman VARCHAR(50) NOT NULL,
    id_peminjam INT NOT NULL,
    id_tier INT NOT NULL,
    pokok_pinjaman DECIMAL(15,2) NOT NULL,
    tenor_bulan INT NOT NULL,
    persentase_bunga DECIMAL(5,2) NOT NULL,
    total_bunga DECIMAL(15,2) NOT NULL,
    total_harus_dibayar DECIMAL(15,2) NOT NULL,
    total_sudah_dibayar DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    total_denda_berjalan DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    batas_maksimal_denda DECIMAL(15,2) NOT NULL,
    tujuan_pinjaman TEXT NOT NULL,
    status ENUM('MENUNGGU_PERSETUJUAN', 'AKTIF', 'LUNAS_TEPAT_WAKTU', 'LUNAS_TERLAMBAT', 'DITOLAK', 'GAGAL_BAYAR') NOT NULL DEFAULT 'MENUNGGU_PERSETUJUAN',
    disetujui_oleh INT NULL,
    waktu_disetujui TIMESTAMP NULL,
    waktu_dicairkan TIMESTAMP NULL,
    alasan_penolakan TEXT NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_pinjaman_kode (kode_pinjaman),
    FOREIGN KEY (id_peminjam)
        REFERENCES pengguna(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (id_tier)
        REFERENCES tingkat_pinjaman(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (disetujui_oleh)
        REFERENCES pengguna(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CHECK (pokok_pinjaman > 0),
    CHECK (tenor_bulan > 0),
    CHECK (persentase_bunga >= 0),
    CHECK (total_bunga >= 0),
    CHECK (total_harus_dibayar >= 0),
    CHECK (total_sudah_dibayar >= 0),
    CHECK (total_denda_berjalan >= 0),
    CHECK (batas_maksimal_denda >= 0)
) ENGINE=InnoDB;

-- 13. Loan installment schedules and payments
CREATE TABLE cicilan_pinjaman (
    id INT AUTO_INCREMENT,
    id_pinjaman INT NOT NULL,
    cicilan_ke INT NOT NULL,
    tanggal_jatuh_tempo DATE NOT NULL,
    akhir_masa_tenggang DATE NOT NULL,
    tagihan_pokok DECIMAL(15,2) NOT NULL,
    tagihan_bunga DECIMAL(15,2) NOT NULL,
    tagihan_denda DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    nominal_terbayar DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    status ENUM('BELUM_BAYAR', 'TERLAMBAT', 'LUNAS_TEPAT_WAKTU', 'LUNAS_TERLAMBAT') NOT NULL DEFAULT 'BELUM_BAYAR',
    waktu_bayar TIMESTAMP NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    diubah_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    dihapus_pada TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_cicilan_pinjaman_ke (id_pinjaman, cicilan_ke),
    FOREIGN KEY (id_pinjaman)
        REFERENCES pinjaman(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CHECK (cicilan_ke > 0),
    CHECK (akhir_masa_tenggang >= tanggal_jatuh_tempo),
    CHECK (tagihan_pokok >= 0),
    CHECK (tagihan_bunga >= 0),
    CHECK (tagihan_denda >= 0),
    CHECK (nominal_terbayar >= 0)
) ENGINE=InnoDB;

-- 14. System activity logs
CREATE TABLE log_aktivitas (
    id INT AUTO_INCREMENT,
    id_pelaku INT NULL,
    peran_pelaku VARCHAR(50) NOT NULL,
    jenis_aksi VARCHAR(100) NOT NULL,
    nama_tabel VARCHAR(100) NOT NULL,
    id_data INT NOT NULL,
    data_sebelum JSON NULL,
    data_sesudah JSON NULL,
    alamat_ip VARCHAR(45) NULL,
    info_perangkat VARCHAR(255) NULL,
    dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (id_pelaku)
        REFERENCES pengguna(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CHECK (id_data > 0)
) ENGINE=InnoDB;