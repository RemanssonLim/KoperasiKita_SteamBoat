const mysql = require("mysql2/promise");

/* POOL KONEKSI MYSQL UNTUK SELURUH API */

const pool = mysql.createPool({
  host: process.env.DB_HOST || "localhost",
  port: Number(process.env.DB_PORT) || 3306,
  user: process.env.DB_USER || "root",
  password: process.env.DB_PASSWORD || "",
  database: process.env.DB_NAME || "db_koperasi_kampus",
  waitForConnections: true,
  connectionLimit: 10,
  queueLimit: 0,
  decimalNumbers: true,
  dateStrings: true,
  timezone: process.env.DB_TIMEZONE || "+07:00",
  allowPublicKeyRetrieval: true,
});

module.exports = pool;
