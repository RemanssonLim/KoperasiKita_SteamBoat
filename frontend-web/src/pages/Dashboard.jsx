import { useState } from "react";

import {
  Users,
  Wallet,
  Coins,
  HandCoins,
  List,
  Hourglass,
  Clock,
  ArrowRight,
  Inbox
} from "lucide-react";

import Sidebar from "../components/Sidebar";
import Header from "../components/Header";

import DataAnggota from "./DataAnggota";
import SimpananAnggota from "./SimpananAnggota";
import KoperasiPay from "./KoperasiPay";
import PengajuanPinjaman from "./PengajuanPinjaman";
import Marketplace from "./Marketplace";
import RiwayatTransaksi from "./RiwayatTransaksi";
import AuditLog from "./AuditLog";
import Pengaturan from "./Pengaturan";

import { useKoperasi } from "../context/KoperasiContext";

import "./Dashboard.css";

/* FORMAT RUPIAH */

const rupiah = (value) =>
  new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0
  }).format(value);

/* FORMAT WAKTU */

const formatWaktu = (value) =>
  new Date(value).toLocaleString("id-ID", {
    dateStyle: "medium",
    timeStyle: "short"
  });

/* DAFTAR HALAMAN ADMIN */

const adminPages = [
  {
    name: "Data Anggota & Verifikasi KYC",
    component: DataAnggota
  },
  {
    name: "Simpanan Anggota",
    component: SimpananAnggota
  },
  {
    name: "KoperasiPay",
    component: KoperasiPay
  },
  {
    name: "Pengajuan Pinjaman",
    component: PengajuanPinjaman
  },
  {
    name: "Marketplace & Escrow",
    component: Marketplace
  },
  {
    name: "Riwayat Transaksi",
    component: RiwayatTransaksi
  },
  {
    name: "Audit Log",
    component: AuditLog
  },
  {
    name: "Pengaturan",
    component: Pengaturan
  }
];

/* KARTU RINGKASAN */

function SummaryCard({
  title,
  value,
  icon: Icon,
  color
}) {
  return (
    <div className={`summary-card ${color}`}>

      <div className="summary-icon">
        <Icon size={31} strokeWidth={1.9} />
      </div>

      <div className="summary-info">
        <h3>{title}</h3>
        <strong>{value}</strong>
      </div>

    </div>
  );
}

/* KOMPONEN TABEL DASHBOARD */

function DashboardTable({
  title,
  icon: Icon,
  columns,
  rows = [],
  message,
  description,
  onViewAll
}) {
  return (
    <section className="dashboard-table-card">

      <div className="table-card-heading">

        <div className="table-title">
          <Icon size={25} />
          <h2>{title}</h2>
        </div>

        <button
          className="view-all"
          onClick={onViewAll}
        >
          Lihat Semua
          <ArrowRight size={17} />
        </button>

      </div>

      <div className="table-scroll">

        <table className="admin-table">

          <thead>
            <tr>
              {columns.map((column) => (
                <th key={column}>
                  {column}
                </th>
              ))}
            </tr>
          </thead>

          <tbody>

            {rows.length === 0 ? (

              <tr>

                <td colSpan={columns.length}>

                  <div className="empty-state">

                    <Inbox
                      size={38}
                      strokeWidth={1.5}
                    />

                    <h3>{message}</h3>
                    <p>{description}</p>

                  </div>

                </td>

              </tr>

            ) : (

              rows.map((row) => (

                <tr
                  key={row.id}
                  className="dashboard-data-row"
                >

                  {row.cells.map((cell, index) => (
                    <td key={index}>
                      {cell}
                    </td>
                  ))}

                </tr>

              ))

            )}

          </tbody>

        </table>

      </div>

    </section>
  );
}

/* HALAMAN UTAMA ADMIN */

export default function Dashboard() {

  const [activeMenu, setActiveMenu] =
    useState("Dashboard");

  /* DATA TERHUBUNG DENGAN CONTEXT */

  const {
    anggota,
    transaksiPay,
    pinjaman,
    logs,
    riwayat,

    totalAnggota,
    totalSimpanan,
    saldoKoperasiPay,
    pinjamanAktif,

    pendingKYC,
    pendingPay,
    pendingPinjaman
  } = useKoperasi();

  /* NAVIGASI HALAMAN */

  const handleMenuClick = (name) => {
    setActiveMenu(name);
    window.scrollTo(0, 0);
  };

  /* AKTIVITAS TERBARU */

  const aktivitasRows = logs
    .slice(0, 5)
    .map((item, index) => ({

      id: item.id,

      cells: [
        index + 1,
        item.aktivitas,
        formatWaktu(item.waktu)
      ]

    }));

  /* MENUNGGU PERSETUJUAN */

  const pendingItems = [

    ...anggota
      .filter(
        (item) => item.status === "Menunggu"
      )
      .map((item) => ({

        id: `kyc-${item.id}`,
        jenis: "Verifikasi KYC",
        nama: item.nama,
        nominal: "-",
        menu: "Data Anggota & Verifikasi KYC"

      })),

    ...transaksiPay
      .filter(
        (item) => item.status === "Menunggu"
      )
      .map((item) => ({

        id: `pay-${item.id}`,
        jenis: item.jenis,
        nama: item.nama,
        nominal: rupiah(item.nominal),
        menu: "KoperasiPay"

      })),

    ...pinjaman
      .filter(
        (item) => item.status === "Menunggu"
      )
      .map((item) => ({

        id: `loan-${item.id}`,
        jenis: item.jenis || "Pinjaman",
        nama: item.nama,
        nominal: rupiah(item.nominal),
        menu: "Pengajuan Pinjaman"

      }))

  ];

  const pendingRows = pendingItems
    .slice(0, 5)
    .map((item, index) => ({

      id: item.id,

      cells: [
        index + 1,
        item.jenis,
        item.nama,
        item.nominal,

        <button
          className="dashboard-review"
          onClick={() =>
            handleMenuClick(item.menu)
          }
        >
          Tinjau
        </button>
      ]

    }));

  /* TRANSAKSI TERBARU */

  const transaksiRows = riwayat
    .slice(0, 5)
    .map((item, index) => ({

      id: item.id,

      cells: [
        index + 1,
        item.tanggal,
        item.nama,
        item.jenis,
        rupiah(item.nominal),

        <span
          className={`dashboard-status ${
            item.status.toLowerCase()
          }`}
        >
          {item.status}
        </span>
      ]

    }));

  return (
    <div className="admin-layout">

      {/* SIDEBAR */}

      <Sidebar
        active={activeMenu}
        onMenuClick={handleMenuClick}
      />

      <div className="admin-main">

        {/* HEADER */}

        <Header />

        <main className="dashboard-content">

          {/* DASHBOARD ADMIN */}

          {activeMenu === "Dashboard" && (

            <>

              <div className="dashboard-heading">

                <h1>Dashboard Admin</h1>

                <p>
                  Ringkasan aktivitas dan informasi utama
                  KoperasiKita.
                </p>

              </div>

              {/* EMPAT KARTU RINGKASAN DINAMIS */}

              <div className="summary-grid">

                <SummaryCard
                  title="Total Anggota"
                  value={totalAnggota}
                  icon={Users}
                  color="green"
                />

                <SummaryCard
                  title="Saldo KoperasiPay"
                  value={rupiah(saldoKoperasiPay)}
                  icon={Wallet}
                  color="purple"
                />

                <SummaryCard
                  title="Total Simpanan"
                  value={rupiah(totalSimpanan)}
                  icon={Coins}
                  color="green"
                />

                <SummaryCard
                  title="Pinjaman Aktif"
                  value={pinjamanAktif}
                  icon={HandCoins}
                  color="purple"
                />

              </div>

              {/* AKTIVITAS DAN PERSETUJUAN */}

              <div className="dashboard-middle-grid">

                <DashboardTable
                  title="Aktivitas Terbaru"
                  icon={List}
                  columns={[
                    "No",
                    "Aktivitas",
                    "Waktu"
                  ]}
                  rows={aktivitasRows}
                  message="Belum ada aktivitas"
                  description="Aktivitas akan muncul di sini setelah ada data."
                  onViewAll={() =>
                    handleMenuClick("Audit Log")
                  }
                />

                <DashboardTable
                  title="Menunggu Persetujuan"
                  icon={Hourglass}
                  columns={[
                    "No",
                    "Jenis Pengajuan",
                    "Nama Anggota",
                    "Nominal",
                    "Aksi"
                  ]}
                  rows={pendingRows}
                  message="Belum ada pengajuan"
                  description="Pengajuan yang menunggu persetujuan akan muncul di sini."
                  onViewAll={() =>
                    handleMenuClick(
                      "Menunggu Persetujuan"
                    )
                  }
                />

              </div>

              {/* TRANSAKSI TERBARU */}

              <DashboardTable
                title="Transaksi Terbaru"
                icon={Clock}
                columns={[
                  "No",
                  "Tanggal",
                  "Nama Anggota",
                  "Jenis Transaksi",
                  "Nominal",
                  "Status"
                ]}
                rows={transaksiRows}
                message="Belum ada transaksi"
                description="Data transaksi akan muncul di sini setelah ada aktivitas keuangan."
                onViewAll={() =>
                  handleMenuClick("Riwayat Transaksi")
                }
              />

            </>

          )}

          {/* SELURUH HALAMAN ADMIN */}

          {adminPages.map((page) => {

            const Page = page.component;

            return (
              <div
                key={page.name}
                hidden={activeMenu !== page.name}
              >
                <Page />
              </div>
            );

          })}

          {/* MENU PERSETUJUAN */}

          {activeMenu === "Menunggu Persetujuan" && (

            <>

              <div className="dashboard-heading">

                <h1>Menunggu Persetujuan</h1>

                <p>
                  Pilih jenis pengajuan yang ingin ditinjau.
                </p>

              </div>

              <div className="summary-grid">

                {[
                  {
                    name: "Verifikasi KYC",
                    menu: "Data Anggota & Verifikasi KYC",
                    icon: Users,
                    count: pendingKYC
                  },
                  {
                    name: "Top Up & Tarik Saldo",
                    menu: "KoperasiPay",
                    icon: Wallet,
                    count: pendingPay
                  },
                  {
                    name: "Pengajuan Pinjaman",
                    menu: "Pengajuan Pinjaman",
                    icon: HandCoins,
                    count: pendingPinjaman
                  }
                ].map((item) => {

                  const Icon = item.icon;

                  return (
                    <button
                      key={item.name}
                      className="approval-card"
                      onClick={() =>
                        handleMenuClick(item.menu)
                      }
                    >

                      <div className="approval-icon">
                        <Icon size={28} />
                      </div>

                      <div className="approval-info">

                        <strong>
                          {item.name}
                        </strong>

                        <p>
                          {item.count} pengajuan
                        </p>

                      </div>

                      <ArrowRight size={19} />

                    </button>
                  );

                })}

              </div>

            </>

          )}

        </main>

      </div>

    </div>
  );
}