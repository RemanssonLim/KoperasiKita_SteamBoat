import { useState } from "react";
import {
  ReceiptText,
  CheckCircle,
  Hourglass,
  XCircle,
  Search,
  Download,
  RotateCcw,
  Clock,
  Inbox,
  Eye,
  X,
  Plus
} from "lucide-react";

import { useKoperasi } from "../context/KoperasiContext";

import "./RiwayatTransaksi.css";

const jenisTransaksi = [
  "Simpanan Pokok",
  "Simpanan Wajib",
  "Simpanan Sukarela",
  "Top Up",
  "Tarik Saldo",
  "Pencairan Pinjaman",
  "Pembayaran Pinjaman",
  "Pembayaran Produk",
  "Refund Marketplace"
];

const initialForm = {
  nama: "",
  nim: "",
  jenis: "Top Up",
  nominal: "",
  tanggal: "",
  status: "Berhasil",
  keterangan: ""
};

const rupiah = (value) =>
  new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0
  }).format(value);

/* KARTU RINGKASAN */

function RiwayatCard({ title, value, icon: Icon, color }) {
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

/* HALAMAN RIWAYAT TRANSAKSI */

export default function RiwayatTransaksi() {

  /* DATA TERHUBUNG DENGAN CONTEXT */

  const {
    riwayat: transaksi,
    setRiwayat: setTransaksi
  } = useKoperasi();

  const [search, setSearch] = useState("");
  const [jenis, setJenis] = useState("Semua");
  const [status, setStatus] = useState("Semua");
  const [dariTanggal, setDariTanggal] = useState("");
  const [sampaiTanggal, setSampaiTanggal] = useState("");

  const [modal, setModal] = useState(null);
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState(initialForm);

  /* RINGKASAN */

  const berhasil = transaksi.filter(
    (item) => item.status === "Berhasil"
  );

  const diproses = transaksi.filter(
    (item) => item.status === "Diproses"
  );

  const ditolak = transaksi.filter(
    (item) => item.status === "Ditolak"
  );

  /* PENCARIAN DAN FILTER */

  const filteredTransaksi = transaksi.filter((item) => {

    const keyword = search.trim().toLowerCase();

    const matchesSearch = [
      item.id,
      item.nama,
      item.nim,
      item.keterangan
    ].join(" ").toLowerCase().includes(keyword);

    const matchesJenis =
      jenis === "Semua" || item.jenis === jenis;

    const matchesStatus =
      status === "Semua" || item.status === status;

    const matchesStart =
      !dariTanggal || item.tanggal >= dariTanggal;

    const matchesEnd =
      !sampaiTanggal || item.tanggal <= sampaiTanggal;

    return (
      matchesSearch &&
      matchesJenis &&
      matchesStatus &&
      matchesStart &&
      matchesEnd
    );
  });

  /* RESET FILTER */

  const resetFilter = () => {
    setSearch("");
    setJenis("Semua");
    setStatus("Semua");
    setDariTanggal("");
    setSampaiTanggal("");
  };

  /* MODAL */

  const closeModal = () => {
    setModal(null);
    setSelected(null);
  };

  const openDetail = (item) => {
    setSelected(item);
    setModal("detail");
  };

  const openTambah = () => {
    setForm({ ...initialForm });
    setModal("tambah");
  };

  const handleChange = (e) => {
    const { name, value } = e.target;

    setForm((prev) => ({
      ...prev,
      [name]: value
    }));
  };

  /* TAMBAHKAN DATA DEMO */

  const handleSave = (e) => {
    e.preventDefault();

    const nominal = Number(form.nominal);

    if (
      !form.nama.trim() ||
      !form.nim.trim() ||
      !form.tanggal ||
      !Number.isSafeInteger(nominal) ||
      nominal <= 0
    ) {
      alert("Pastikan seluruh data transaksi valid.");
      return;
    }

    const data = {
      ...form,
      id: "TRX-" + crypto.randomUUID()
        .slice(0, 8).toUpperCase(),
      nama: form.nama.trim(),
      nim: form.nim.trim(),
      nominal
    };

    setTransaksi((prev) => [data, ...prev]);
    closeModal();
  };

  /* EXPORT LAPORAN CSV */

  const exportCSV = () => {

    if (filteredTransaksi.length === 0) {
      alert("Belum ada transaksi untuk diexport.");
      return;
    }

    const headers = [
      "ID Transaksi",
      "Tanggal",
      "Nama Anggota",
      "NIM",
      "Jenis Transaksi",
      "Nominal",
      "Status",
      "Keterangan"
    ];

    const rows = filteredTransaksi.map((item) => [
      item.id,
      item.tanggal,
      item.nama,
      item.nim,
      item.jenis,
      item.nominal,
      item.status,
      item.keterangan
    ]);

    const escapeCSV = (value) => {
      let text = String(value ?? "");

      // Mencegah teks dibaca sebagai formula Excel
      if (/^[\s]*[=+\-@]/.test(text)) {
        text = "'" + text;
      }

      return `"${text.replace(/"/g, '""')}"`;
    };

    const csv = [headers, ...rows]
      .map((row) =>
        row.map(escapeCSV).join(",")
      )
      .join("\r\n");

    const blob = new Blob(
      ["\uFEFF", csv],
      { type: "text/csv;charset=utf-8;" }
    );

    const url = URL.createObjectURL(blob);

    const link = document.createElement("a");

    link.href = url;
    link.download = "Riwayat-Transaksi-KoperasiKita.csv";

    document.body.appendChild(link);
    link.click();
    link.remove();

    setTimeout(() => {
      URL.revokeObjectURL(url);
    }, 1000);
  };

  return (
    <div className="riwayat-page">

      {/* JUDUL */}

      <div className="dashboard-heading">

        <h1>Riwayat Transaksi</h1>

        <p>
          Lihat seluruh aktivitas transaksi
          keuangan koperasi.
        </p>

      </div>

      {/* KARTU RINGKASAN */}

      <div className="summary-grid">

        <RiwayatCard
          title="Total Transaksi"
          value={transaksi.length}
          icon={ReceiptText}
          color="green"
        />

        <RiwayatCard
          title="Transaksi Berhasil"
          value={berhasil.length}
          icon={CheckCircle}
          color="purple"
        />

        <RiwayatCard
          title="Transaksi Diproses"
          value={diproses.length}
          icon={Hourglass}
          color="green"
        />

        <RiwayatCard
          title="Transaksi Ditolak"
          value={ditolak.length}
          icon={XCircle}
          color="red"
        />

      </div>

      {/* SEARCH DAN FILTER */}

      <div className="riwayat-toolbar">

        <div className="riwayat-search">

          <Search size={19} />

          <input
            placeholder="Cari ID transaksi, nama, atau NIM..."
            value={search}
            onChange={(e) =>
              setSearch(e.target.value)
            }
          />

        </div>

        <select
          className="riwayat-filter"
          value={jenis}
          onChange={(e) => setJenis(e.target.value)}
        >
          <option value="Semua">Semua Jenis</option>

          {jenisTransaksi.map((item) => (
            <option key={item}>{item}</option>
          ))}
        </select>

        <select
          className="riwayat-filter"
          value={status}
          onChange={(e) => setStatus(e.target.value)}
        >
          <option value="Semua">Semua Status</option>
          <option>Berhasil</option>
          <option>Diproses</option>
          <option>Ditolak</option>
        </select>

      </div>

      {/* FILTER TANGGAL */}

      <div className="riwayat-date-toolbar">

        <div className="riwayat-date-field">

          <label>Dari Tanggal</label>

          <input
            type="date"
            value={dariTanggal}
            max={sampaiTanggal || undefined}
            onChange={(e) =>
              setDariTanggal(e.target.value)
            }
          />

        </div>

        <div className="riwayat-date-field">

          <label>Sampai Tanggal</label>

          <input
            type="date"
            value={sampaiTanggal}
            min={dariTanggal || undefined}
            onChange={(e) =>
              setSampaiTanggal(e.target.value)
            }
          />

        </div>

        <button
          className="riwayat-reset"
          onClick={resetFilter}
        >
          <RotateCcw size={17} />
          Reset
        </button>

        <div className="riwayat-spacer" />

        <button
          className="riwayat-outline"
          onClick={openTambah}
        >
          <Plus size={18} />
          Simulasi Transaksi
        </button>

        <button
          className="riwayat-primary"
          onClick={exportCSV}
        >
          <Download size={18} />
          Export CSV
        </button>

      </div>

      {/* TABEL */}

      <section className="riwayat-table-card">

        <div className="riwayat-heading">
          <Clock size={24} />
          <h2>Daftar Riwayat Transaksi</h2>
        </div>

        <div className="riwayat-table-scroll">

          <table className="riwayat-table">

            <thead>
              <tr>
                <th>No</th>
                <th>ID Transaksi</th>
                <th>Tanggal</th>
                <th>Nama Anggota</th>
                <th>Jenis Transaksi</th>
                <th>Nominal</th>
                <th>Status</th>
                <th>Aksi</th>
              </tr>
            </thead>

            <tbody>

              {filteredTransaksi.length === 0 ? (

                <tr>
                  <td colSpan={8}>

                    <div className="riwayat-empty">

                      <Inbox size={44} strokeWidth={1.5} />

                      <h3>
                        {transaksi.length === 0
                          ? "Belum ada transaksi"
                          : "Transaksi tidak ditemukan"}
                      </h3>

                      <p>
                        {transaksi.length === 0
                          ? "Riwayat transaksi koperasi akan muncul di sini."
                          : "Coba gunakan pencarian atau filter lainnya."}
                      </p>

                    </div>

                  </td>
                </tr>

              ) : (

                filteredTransaksi.map((item, index) => (

                  <tr key={item.id}>

                    <td>{index + 1}</td>
                    <td>{item.id}</td>
                    <td>{item.tanggal}</td>
                    <td>{item.nama}</td>
                    <td>{item.jenis}</td>
                    <td>{rupiah(item.nominal)}</td>

                    <td>
                      <span
                        className={`riwayat-status ${
                          item.status.toLowerCase()
                        }`}
                      >
                        {item.status}
                      </span>
                    </td>

                    <td>
                      <button
                        className="riwayat-detail-button"
                        onClick={() => openDetail(item)}
                        aria-label="Lihat detail transaksi"
                        title="Lihat detail"
                      >
                        <Eye size={18} />
                      </button>
                    </td>

                  </tr>

                ))

              )}

            </tbody>

          </table>

        </div>

        <div className="riwayat-table-footer">

          Menampilkan {filteredTransaksi.length} dari{" "}
          {transaksi.length} transaksi

        </div>

      </section>

      {/* MODAL SIMULASI */}

      {modal === "tambah" && (

        <div className="riwayat-overlay">

          <div className="riwayat-modal">

            <div className="riwayat-modal-header">

              <h2>Simulasi Transaksi</h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>

            </div>

            <p className="riwayat-demo-note">
              Gunakan data fiktif untuk menguji
              tampilan riwayat transaksi dan export CSV.
            </p>

            <form
              className="riwayat-form"
              onSubmit={handleSave}
            >

              <label>Nama Anggota</label>

              <input
                name="nama"
                value={form.nama}
                onChange={handleChange}
                placeholder="Masukkan nama anggota"
                required
              />

              <label>NIM</label>

              <input
                name="nim"
                value={form.nim}
                onChange={handleChange}
                placeholder="Masukkan NIM"
                required
              />

              <label>Jenis Transaksi</label>

              <select
                name="jenis"
                value={form.jenis}
                onChange={handleChange}
              >
                {jenisTransaksi.map((item) => (
                  <option key={item}>{item}</option>
                ))}
              </select>

              <label>Nominal (Rp)</label>

              <input
                type="number"
                name="nominal"
                value={form.nominal}
                onChange={handleChange}
                min="1"
                step="1"
                required
              />

              <label>Tanggal Transaksi</label>

              <input
                type="date"
                name="tanggal"
                value={form.tanggal}
                onChange={handleChange}
                required
              />

              <label>Status</label>

              <select
                name="status"
                value={form.status}
                onChange={handleChange}
              >
                <option>Berhasil</option>
                <option>Diproses</option>
                <option>Ditolak</option>
              </select>

              <label>Keterangan</label>

              <textarea
                name="keterangan"
                value={form.keterangan}
                onChange={handleChange}
                placeholder="Keterangan transaksi..."
                rows={3}
              />

              <div className="riwayat-modal-footer">

                <button
                  type="button"
                  className="riwayat-reset"
                  onClick={closeModal}
                >
                  Batal
                </button>

                <button
                  type="submit"
                  className="riwayat-primary"
                >
                  Simpan
                </button>

              </div>

            </form>

          </div>

        </div>

      )}

      {/* MODAL DETAIL TRANSAKSI */}

      {modal === "detail" && selected && (

        <div className="riwayat-overlay">

          <div className="riwayat-modal">

            <div className="riwayat-modal-header">

              <h2>Detail Transaksi</h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>

            </div>

            <div className="riwayat-detail-icon">
              <ReceiptText size={36} />
            </div>

            <h2 className="riwayat-detail-value">
              {rupiah(selected.nominal)}
            </h2>

            <div className="riwayat-detail-list">

              {[
                ["ID Transaksi", selected.id],
                ["Nama Anggota", selected.nama],
                ["NIM", selected.nim],
                ["Tanggal", selected.tanggal],
                ["Jenis Transaksi", selected.jenis],
                ["Status", selected.status],
                ["Keterangan", selected.keterangan || "-"]
              ].map(([label, value]) => (

                <div key={label}>
                  <span>{label}</span>
                  <strong>{value}</strong>
                </div>

              ))}

            </div>

            <button
              className="riwayat-primary riwayat-close"
              onClick={closeModal}
            >
              Tutup
            </button>

          </div>

        </div>

      )}

    </div>
  );
}