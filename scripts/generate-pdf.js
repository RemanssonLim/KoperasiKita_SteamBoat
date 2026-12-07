const fs = require("node:fs");
const path = require("node:path");
const PDFDocument = require("pdfkit");

const ROOT = path.resolve(__dirname, "..");
const DESKTOP = path.join(process.env.USERPROFILE || "C:\\Users\\Remansson", "Desktop");
const OUTPUT_DESKTOP = path.join(DESKTOP, "KoperasiKita_Panduan_Aplikasi.pdf");
const OUTPUT_PROJECT = path.join(ROOT, "docs", "KoperasiKita_Panduan_Aplikasi.pdf");

fs.mkdirSync(path.dirname(OUTPUT_PROJECT), { recursive: true });

const doc = new PDFDocument({
  size: "A4",
  margins: { top: 48, bottom: 48, left: 48, right: 48 },
  info: {
    Title: "KoperasiKita - Panduan Aplikasi",
    Author: "KoperasiKita",
    Subject: "Panduan aplikasi, akun tester, dan checklist fitur",
  },
});

const stream = fs.createWriteStream(OUTPUT_DESKTOP);
doc.pipe(stream);

const GREEN = "#006b53";
const DARK = "#1f2d3a";
const MUTED = "#6b7a83";
const LIGHT = "#eef7f3";

function heading(text) {
  doc.moveDown(0.8);
  doc.fillColor(GREEN).fontSize(15).font("Helvetica-Bold").text(text);
  doc.moveDown(0.25);
  doc
    .strokeColor("#cfe6dd")
    .lineWidth(1)
    .moveTo(48, doc.y)
    .lineTo(547, doc.y)
    .stroke();
  doc.moveDown(0.5);
}

function paragraph(text, options = {}) {
  doc
    .fillColor(options.color || DARK)
    .fontSize(options.size || 9.5)
    .font(options.bold ? "Helvetica-Bold" : "Helvetica")
    .text(text, { lineGap: 2, ...options });
}

function bullet(text) {
  doc.fillColor(DARK).fontSize(9).font("Helvetica").text(`- ${text}`, {
    indent: 10,
    lineGap: 2,
  });
}

function table(headers, rows, widths) {
  const startX = 48;
  const rowHeight = 20;
  let y = doc.y;

  doc.fillColor(GREEN).font("Helvetica-Bold").fontSize(8.5);
  headers.forEach((header, index) => {
    const x = startX + widths.slice(0, index).reduce((a, b) => a + b, 0);
    doc.text(header, x + 4, y + 5, { width: widths[index] - 8 });
  });

  doc
    .fillColor("#ffffff")
    .rect(startX, y, widths.reduce((a, b) => a + b, 0), rowHeight)
    .fill();

  doc.fillColor(GREEN).font("Helvetica-Bold").fontSize(8.5);
  headers.forEach((header, index) => {
    const x = startX + widths.slice(0, index).reduce((a, b) => a + b, 0);
    doc.text(header, x + 4, y + 5, { width: widths[index] - 8 });
  });

  y += rowHeight;

  rows.forEach((row, rowIndex) => {
    if (y + rowHeight > 780) {
      doc.addPage();
      y = 48;
    }

    if (rowIndex % 2 === 0) {
      doc.fillColor("#f7faf9").rect(startX, y, widths.reduce((a, b) => a + b, 0), rowHeight).fill();
    }

    doc.fillColor(DARK).font("Helvetica").fontSize(8.2);
    row.forEach((cell, index) => {
      const x = startX + widths.slice(0, index).reduce((a, b) => a + b, 0);
      doc.text(String(cell), x + 4, y + 5, { width: widths[index] - 8, ellipsis: true });
    });

    y += rowHeight;
  });

  doc.y = y + 4;
}

/* ---------- COVER ---------- */
doc
  .fillColor(GREEN)
  .rect(0, 0, 595.28, 165)
  .fill();

doc.fillColor("#ffffff").font("Helvetica-Bold").fontSize(30).text("KoperasiKita", 48, 55);
doc.font("Helvetica").fontSize(13).text("Panduan Aplikasi Koperasi Mahasiswa", 48, 94);
doc.fontSize(9).text("Marketplace, KoperasiPay, Event Tenant, dan Dana Darurat", 48, 118);

doc.y = 190;
doc.fillColor(MUTED).fontSize(9).text("Dokumen ini dibuat untuk pengujian aplikasi oleh tim dan teman tester.");
doc.moveDown(0.5);
doc.fillColor(DARK).fontSize(9).text("Tanggal: 7 Desember 2026");

/* ---------- RINGKASAN ---------- */
heading("1. Ringkasan Aplikasi");
paragraph(
  "KoperasiKita adalah aplikasi koperasi mahasiswa berbasis web dengan portal admin dan portal mahasiswa. " +
    "Mahasiswa dapat mendaftar dengan NIM dan email kampus, berbelanja di marketplace, membuka lapak, " +
    "mendaftar tenant event, menggunakan KoperasiPay, dan mengajukan dana darurat mikro."
);
doc.moveDown(0.4);
bullet("Frontend: React + Vite, tampilan admin dan portal mahasiswa terpisah.");
bullet("Backend: Node.js + Express, REST API di /api/v2.");
bullet("Database: MySQL, skema koperasi + penambahan marketplace dan dompet digital.");
bullet("Keamanan: JWT, bcrypt, validasi stok transaksional, dan audit log.");
bullet("Data awal: 40 produk, 5 akun penjual, 5 lapak, 1 event, dan data contoh pesanan/pinjaman.");

/* ---------- AKUN TESTER ---------- */
heading("2. Akun Tester");
paragraph("Admin:", { bold: true });
table(
  ["Peran", "Email", "Kata Sandi"],
  [
    ["Ketua Koperasi", "admin@koperasikita.id", "admin123"],
    ["Bendahara", "admin2@koperasikita.id", "admin12345"],
  ],
  [120, 230, 145]
);

doc.moveDown(0.4);
paragraph("Mahasiswa (semua memakai kata sandi mahasiswa123):", { bold: true });
table(
  ["Nama", "NIM", "Email Kampus"],
  [
    ["Jonny Anderson", "2532001", "jonny.anderson@student.univ.ac.id"],
    ["Wiliam Gautama Yang", "2532002", "wiliam.gautama@student.univ.ac.id"],
    ["Nia Benedict Villocino", "2532003", "nia.villocino@student.univ.ac.id"],
    ["Cantika Anandita", "2532004", "cantika.anandita@student.univ.ac.id"],
    ["Remansson", "2532005", "remansson@student.univ.ac.id"],
  ],
  [150, 75, 270]
);

/* ---------- MENJALANKAN ---------- */
heading("3. Menjalankan Aplikasi");
paragraph("Dari folder proyek:", { bold: true });
doc.moveDown(0.2);
doc.fillColor("#0f3f35").font("Courier").fontSize(8.5).text("npm.cmd start");
doc.moveDown(0.3);
paragraph("Buka:");
bullet("Portal mahasiswa: http://localhost:3000/mahasiswa");
bullet("Admin: http://localhost:3000/admin");
bullet("QRIS publik: http://localhost:3000/bayar/:token");

doc.moveDown(0.4);
paragraph("Jika database perlu dibuat ulang:", { bold: true });
doc.fillColor("#0f3f35").font("Courier").fontSize(8.5).text("node scripts/setup-v2.js");

/* ---------- CHECKLIST FITUR ---------- */
heading("4. Checklist Fitur yang Perlu Dicoba");
const fitur = [
  "Registrasi mahasiswa dengan NIM dan email kampus, lalu cek status pendaftaran.",
  "Admin Humas menyetujui atau menolak pendaftaran anggota.",
  "Login portal mahasiswa dan melihat katalog 40 produk.",
  "Filter katalog: pencarian, kategori, rentang harga, dan urutan.",
  "Tambah produk ke keranjang, ubah jumlah, dan hapus item.",
  "Checkout multi-item per lapak.",
  "Pembayaran KoperasiPay dengan konfirmasi saldo.",
  "Pembayaran QRIS: tampilkan QR, unduh, lalu buka dari halaman Pesanan.",
  "Scan/pilih foto QR di halaman KoperasiPay dan konfirmasi rincian barang.",
  "QRIS publik: buka /bayar/:token dari kamera biasa dan konfirmasi pembayaran.",
  "Lihat detail pesanan, status, lokasi/jam COD, dan batalkan pesanan.",
  "Buka Lapak Saya, tambah/edit/hapus produk dan gambar.",
  "Daftar Event Tenant, pilih event, kategori, dan kirim pendaftaran.",
  "Ajukan Dana Darurat, lihat rincian biaya, dan ikuti status pinjaman.",
  "Top Up KoperasiPay dengan OTP WhatsApp.",
  "Profil mahasiswa: ubah data, kata sandi, dan kalender agenda.",
  "Kalender otomatis menampilkan pinjaman, pesanan, dan event.",
  "Admin memverifikasi pesanan, tenant, pinjaman, dan melihat Audit Log.",
];
fitur.forEach(bullet);

/* ---------- CATATAN PENTING ---------- */
heading("5. Catatan Penting");
bullet("QRIS pada aplikasi ini adalah QRIS internal. Untuk uang nyata gunakan payment gateway resmi.");
bullet("OTP WhatsApp memerlukan token Fonnte/penyedia WhatsApp. Tanpa konfigurasi, kode tampil di layar.");
bullet("Untuk scan QR dari HP, isi PUBLIC_APP_URL dengan IP LAN komputer, misalnya http://192.168.1.10:3000.");
bullet("Jangan gunakan data produksi sebelum HTTPS, backup database, dan rate limit diterapkan.");
bullet("Stok dikurangi saat checkout dan dikembalikan saat pesanan dibatalkan/ditolak.");
bullet("Dana penjual masuk ke KoperasiPay setelah pembayaran dikonfirmasi.");

/* ---------- STRUKTUR ---------- */
heading("6. Struktur Utama");
bullet("src/routes/koperasi-v2.js - seluruh API marketplace, KoperasiPay, event, dan pinjaman.");
bullet("scripts/setup-v2.js - pembuatan tabel dan data awal.");
bullet("databases/seed-v2.sql - seed SQL untuk komputer/teman lain.");
bullet("frontend-web/src/pages/StudentPortal.jsx - portal mahasiswa.");
bullet("frontend-web/src/pages/Dashboard.jsx - panel admin.");
bullet("frontend-web/src/components/ProfileCalendar.jsx - kalender agenda.");
bullet("docs/KoperasiKita_Panduan_Aplikasi.pdf - salinan dokumen ini di proyek.");

doc.moveDown(1);
doc
  .fillColor(MUTED)
  .fontSize(8)
  .text("KoperasiKita - dokumen panduan aplikasi. Simpan file ini bersama data seed proyek.", {
    align: "center",
  });

doc.end();

stream.on("finish", () => {
  fs.copyFileSync(OUTPUT_DESKTOP, OUTPUT_PROJECT);
  console.log("PDF dibuat:");
  console.log(OUTPUT_DESKTOP);
  console.log(OUTPUT_PROJECT);
});
