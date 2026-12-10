/**
 * Setup skema & data konsep terbaru Koperasi Mahasiswa.
 *
 * Menjalankan:
 *   1. scripts/setup-database.js bila database belum ada
 *   2. kolom tambahan (mahasiswa_induk, lapak, produk, pesanan)
 *   3. tabel acara_kampus, tenant_event, pinjaman_darurat
 *   4. seed data realistis
 *
 * Jalankan: node scripts/setup-v2.js
 */

require("dotenv").config();

const path = require("node:path");
const fs = require("node:fs");
const mysql = require("mysql2/promise");
const bcrypt = require("bcryptjs");
const { execFileSync } = require("node:child_process");

const ROOT = path.resolve(__dirname, "..");
const DB = process.env.DB_NAME || "db_koperasi_kampus";

const base = {
  host: process.env.DB_HOST || "localhost",
  user: process.env.DB_USER || "root",
  password: process.env.DB_PASSWORD || "",
};

async function databaseExists(connection) {
  const [rows] = await connection.query(
    "SELECT SCHEMA_NAME FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = ?",
    [DB]
  );
  return rows.length > 0;
}

async function ensureColumn(connection, table, column, definition) {
  const [rows] = await connection.query(
    `SELECT COLUMN_NAME FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND COLUMN_NAME = ?`,
    [DB, table, column]
  );

  if (rows.length === 0) {
    await connection.query(
      `ALTER TABLE \`${table}\` ADD COLUMN \`${column}\` ${definition}`
    );
    console.log(`  + ${table}.${column}`);
  }
}

async function main() {
  let connection = await mysql.createConnection({ ...base, multipleStatements: true });

  if (!(await databaseExists(connection))) {
    console.log("Database belum ada, menjalankan setup-database.js ...");
    connection.end();
    execFileSync(process.execPath, [path.join(ROOT, "scripts", "setup-database.js")], {
      stdio: "inherit",
      cwd: ROOT,
    });
    connection = await mysql.createConnection({ ...base, multipleStatements: true });
  }

  await connection.query(`USE \`${DB}\``);

  console.log("Menambahkan kolom konsep terbaru ...");
  await ensureColumn(connection, "pengguna", "master_student_id", "INT NULL");
  await ensureColumn(connection, "lapak", "deskripsi", "TEXT NULL");
  await ensureColumn(connection, "lapak", "whatsapp", "VARCHAR(20) NULL");
  await ensureColumn(connection, "lapak", "kategori", "VARCHAR(50) NOT NULL DEFAULT 'Lainnya'");
  await ensureColumn(connection, "produk_marketplace", "gambar_url", "VARCHAR(255) NULL");
  await ensureColumn(connection, "produk_marketplace", "kategori_ui", "VARCHAR(50) NOT NULL DEFAULT 'Lainnya'");
  await ensureColumn(connection, "pesanan_marketplace", "metode_pembayaran", "VARCHAR(20) NOT NULL DEFAULT 'transfer'");
  await ensureColumn(connection, "pesanan_marketplace", "bukti_transfer_url", "VARCHAR(255) NULL");
  await ensureColumn(connection, "pesanan_marketplace", "status_pesanan", "VARCHAR(30) NOT NULL DEFAULT 'pending_payment'");
  await ensureColumn(connection, "pesanan_marketplace", "dibayar_pada", "DATETIME NULL");
  await ensureColumn(connection, "pesanan_marketplace", "referensi_pembayaran", "VARCHAR(100) NULL");
  await ensureColumn(connection, "pesanan_marketplace", "dana_penjual_dikreditkan", "TINYINT(1) NOT NULL DEFAULT 0");
  await ensureColumn(connection, "pengaturan_sistem", "pajak_bulanan", "DECIMAL(15,2) NOT NULL DEFAULT 10000");
  await ensureColumn(connection, "pesanan_marketplace", "metode_pengambilan", "VARCHAR(30) NOT NULL DEFAULT 'Ambil di lapak'");
  await ensureColumn(connection, "pesanan_marketplace", "lokasi_ambil", "VARCHAR(150) NULL");
  await ensureColumn(connection, "pesanan_marketplace", "jam_ambil", "VARCHAR(30) NULL");

  /* ================= SEED ================= */
  /* Sumber tunggal data demo: databases/seed-v2.sql (idempotent). */
  const seedPath = path.join(ROOT, "databases", "seed-v2.sql");
  const seedSql = fs
    .readFileSync(seedPath, "utf8")
    .replace(/^\uFEFF/, "")
    .replace(/\/\*M!999999[^*]*\*\//g, "");
  console.log("Mengimpor data demo databases/seed-v2.sql ...");
  await connection.query(seedSql);
  console.log("Data demo selesai diimpor.");


  const [tables] = await connection.query(`SHOW TABLES FROM \`${DB}\``);
  console.log("Selesai. Total tabel:", tables.length);
  await connection.end();
}

main().catch((error) => {
  console.error("Gagal menyiapkan database v2:", error);
  process.exit(1);
});
