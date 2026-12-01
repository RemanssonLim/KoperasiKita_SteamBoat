import { useState } from "react";
import {
  Wallet,
  ArrowDownLeft,
  ArrowUpRight,
  Hourglass,
  Search,
  Inbox,
  Eye,
  X,
  Plus
} from "lucide-react";

import { useKoperasi } from "../context/KoperasiContext";

import "./KoperasiPay.css";

const initialForm = {
  anggotaId: "",
  nama: "",
  nim: "",
  jenis: "Top Up",
  nominal: "",
  metode: "Transfer Bank"
};

const formatRupiah = (value) =>
  new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0
  }).format(value);

/* KARTU RINGKASAN */

function PayCard({ title, value, icon: Icon, color }) {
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

/* HALAMAN KOPERASIPAY */

export default function KoperasiPay() {

  /* DATA TERHUBUNG DENGAN CONTEXT */

  const {
    anggota,
    transaksiPay: transaksi,
    setTransaksiPay: setTransaksi,
    riwayat,
    tambahRiwayat,
    tambahLog
  } = useKoperasi();

  const [tab, setTab] = useState("Semua");
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("Semua");

  const [modal, setModal] = useState(null);
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState(initialForm);

  /* ANGGOTA AKTIF */

  const anggotaAktif = anggota.filter(
    (item) => item.status === "Aktif"
  );

  /* RINGKASAN TRANSAKSI */

  const totalTopUp = transaksi
    .filter(
      (item) =>
        item.jenis === "Top Up" &&
        item.status === "Berhasil"
    )
    .reduce(
      (total, item) => total + Number(item.nominal),
      0
    );

  const totalTarik = transaksi
    .filter(
      (item) =>
        item.jenis === "Tarik Saldo" &&
        item.status === "Berhasil"
    )
    .reduce(
      (total, item) => total + Number(item.nominal),
      0
    );

  const totalSaldo = totalTopUp - totalTarik;

  const pending = transaksi.filter(
    (item) => item.status === "Menunggu"
  );

  /* FILTER TRANSAKSI */

  const filteredTransaksi = transaksi.filter((item) => {

    const keyword = search.toLowerCase();

    const matchesSearch =
      item.nama.toLowerCase().includes(keyword) ||
      item.nim.toLowerCase().includes(keyword);

    const matchesTab =
      tab === "Semua" || item.jenis === tab;

    const matchesStatus =
      filter === "Semua" || item.status === filter;

    return matchesSearch && matchesTab && matchesStatus;
  });

  /* FORM SIMULASI */

  const openTambah = () => {

    if (anggotaAktif.length === 0) {
      alert(
        "Belum ada anggota aktif. " +
        "Tambahkan dan setujui KYC anggota terlebih dahulu."
      );
      return;
    }

    setSelected(null);

    setForm({
      ...initialForm,
      jenis: tab === "Tarik Saldo"
        ? "Tarik Saldo"
        : "Top Up"
    });

    setModal("tambah");
  };

  const closeModal = () => {
    setModal(null);
    setSelected(null);
    setForm({ ...initialForm });
  };

  /* DROPDOWN ANGGOTA */

  const handleAnggotaChange = (e) => {

    const anggotaId = e.target.value;

    const dataAnggota = anggotaAktif.find(
      (item) => item.id === anggotaId
    );

    setForm((prev) => ({
      ...prev,
      anggotaId: dataAnggota?.id || "",
      nama: dataAnggota?.nama || "",
      nim: dataAnggota?.nim || ""
    }));

  };

  /* HANDLE INPUT */

  const handleChange = (e) => {

    const { name, value } = e.target;

    setForm((prev) => ({
      ...prev,
      [name]: value
    }));

  };

  /* HITUNG SALDO ANGGOTA DEMO */

  const getSaldoAnggota = (nim, anggotaId = "") =>
    transaksi
      .filter(
        (item) =>
          (
            anggotaId && item.anggotaId
              ? item.anggotaId === anggotaId
              : item.nim === nim
          ) &&
          item.status === "Berhasil"
      )
      .reduce(
        (total, item) =>
          total +
          (item.jenis === "Top Up"
            ? Number(item.nominal)
            : -Number(item.nominal)),
        0
      );

  /* SALDO ANGGOTA YANG DIPILIH */

  const saldoAnggotaDipilih = form.anggotaId
    ? getSaldoAnggota(form.nim, form.anggotaId)
    : 0;

  /* TAMBAHKAN TRANSAKSI DEMO */

  const handleSave = (e) => {
    e.preventDefault();

    const nominal = Number(form.nominal);

    /* VALIDASI ANGGOTA AKTIF */

    const dataAnggota = anggota.find(
      (item) =>
        item.id === form.anggotaId &&
        item.status === "Aktif"
    );

    if (!dataAnggota) {
      alert("Pilih anggota yang berstatus aktif.");
      return;
    }

    /* VALIDASI FORM */

    if (
      !Number.isSafeInteger(nominal) ||
      nominal <= 0 ||
      !["Top Up", "Tarik Saldo"].includes(form.jenis) ||
      !["Transfer Bank", "QRIS", "Tunai"].includes(
        form.metode
      )
    ) {
      alert("Pastikan data dan nominal valid.");
      return;
    }

    /* BUAT DATA TRANSAKSI */

    const data = {
      anggotaId: dataAnggota.id,
      nama: dataAnggota.nama,
      nim: dataAnggota.nim,
      jenis: form.jenis,
      metode: form.metode,
      nominal,
      id: crypto.randomUUID(),
      tanggal: new Date().toLocaleString("id-ID"),
      status: "Menunggu"
    };

    /* SIMPAN TRANSAKSI */

    setTransaksi((prev) => [
      data,
      ...prev
    ]);

    /* AUDIT LOG PEMBUATAN TRANSAKSI */

    tambahLog({
      modul: "KoperasiPay",

      aktivitas: `Pengajuan ${data.jenis}`,

      keterangan:
        `Membuat pengajuan ${data.jenis} untuk ` +
        `${data.nama} (NIM: ${data.nim}) ` +
        `sebesar ${formatRupiah(data.nominal)}. ` +
        `Metode: ${data.metode}. ` +
        `Status: Menunggu Persetujuan. ` +
        `KoperasiPay ID: ${data.id}.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* SETUJUI / TOLAK, RIWAYAT, DAN AUDIT LOG */

  const handleStatus = (item, status) => {

    const current = transaksi.find(
      (data) => data.id === item.id
    );

    /* VALIDASI TRANSAKSI */

    if (!current || current.status !== "Menunggu") {
      return;
    }

    if (
      status !== "Berhasil" &&
      status !== "Ditolak"
    ) {
      return;
    }

    const nominal = Number(current.nominal);

    if (
      !Number.isSafeInteger(nominal) ||
      nominal <= 0
    ) {
      alert("Nominal transaksi tidak valid.");
      return;
    }

    /* CARI ANGGOTA TERKAIT */

    const dataAnggota = current.anggotaId
      ? anggota.find(
          (data) => data.id === current.anggotaId
        )
      : anggota.find(
          (data) => data.nim === current.nim
        );

    /* VALIDASI STATUS ANGGOTA SAAT PERSETUJUAN */

    if (
      status === "Berhasil" &&
      (!dataAnggota || dataAnggota.status !== "Aktif")
    ) {

      tambahLog({
        modul: "KoperasiPay",

        aktivitas: "Persetujuan Transaksi Gagal",

        keterangan:
          `Transaksi demo ${current.id} gagal disetujui ` +
          `karena anggota tidak ditemukan atau tidak aktif.`,

        status: "Gagal"
      });

      alert("Anggota tidak ditemukan atau tidak aktif.");
      return;
    }

    /* SALDO SEBELUM TRANSAKSI */

    const saldoSebelum = getSaldoAnggota(
      dataAnggota?.nim || current.nim,
      dataAnggota?.id || current.anggotaId
    );

    /* VALIDASI SALDO */

    if (
      status === "Berhasil" &&
      current.jenis === "Tarik Saldo" &&
      nominal > saldoSebelum
    ) {

      /* AUDIT LOG TRANSAKSI GAGAL */

      tambahLog({
        modul: "KoperasiPay",

        aktivitas: "Persetujuan Tarik Saldo Gagal",

        keterangan:
          `Gagal menyetujui Tarik Saldo anggota ` +
          `${current.nama} (NIM: ${current.nim}). ` +
          `Nominal pengajuan: ${formatRupiah(nominal)}. ` +
          `Saldo tersedia: ${formatRupiah(saldoSebelum)}. ` +
          `Alasan: Saldo tidak mencukupi. ` +
          `KoperasiPay ID: ${current.id}.`,

        status: "Gagal"
      });

      alert("Saldo anggota tidak mencukupi.");
      return;
    }

    /* KONFIRMASI ADMIN */

    const confirmed = window.confirm(
      status === "Berhasil"
        ? "Setujui transaksi demo ini?"
        : "Tolak transaksi demo ini?"
    );

    if (!confirmed) return;

    /* UPDATE STATUS TRANSAKSI */

    setTransaksi((prev) =>
      prev.map((data) =>
        data.id === current.id &&
        data.status === "Menunggu"
          ? {
              ...data,
              anggotaId:
                current.anggotaId ||
                dataAnggota?.id ||
                "",
              status
            }
          : data
      )
    );

    /* IDENTITAS RIWAYAT TRANSAKSI */

    const keterangan =
      `KoperasiPay ID: ${current.id}`;

    /* CEGAH RIWAYAT TRANSAKSI GANDA */

    const sudahTercatat = riwayat.some(
      (data) => data.keterangan === keterangan
    );

    /* OTOMATIS MASUK KE RIWAYAT TRANSAKSI */

    if (!sudahTercatat) {

      tambahRiwayat({
        nama: current.nama,
        nim: current.nim,
        jenis: current.jenis,
        nominal,
        status,
        keterangan
      });

    }

    /* HITUNG SALDO SESUDAH TRANSAKSI */

    const saldoSesudah =
      status === "Berhasil"
        ? current.jenis === "Top Up"
          ? saldoSebelum + nominal
          : saldoSebelum - nominal
        : saldoSebelum;

    /* AUDIT LOG PERSETUJUAN ATAU PENOLAKAN */

    tambahLog({
      modul: "KoperasiPay",

      aktivitas:
        status === "Berhasil"
          ? `Persetujuan ${current.jenis}`
          : `Penolakan ${current.jenis}`,

      keterangan:
        `${current.jenis} anggota ${current.nama} ` +
        `(NIM: ${current.nim}) ` +
        `sebesar ${formatRupiah(nominal)} ` +
        `${status === "Berhasil"
          ? "disetujui"
          : "ditolak"}. ` +
        `Saldo sebelumnya: ` +
        `${formatRupiah(saldoSebelum)}. ` +
        `Saldo terbaru: ` +
        `${formatRupiah(saldoSesudah)}. ` +
        `KoperasiPay ID: ${current.id}.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* LIHAT DETAIL */

  const openDetail = (item) => {
    setSelected(item);
    setModal("detail");
  };

  return (
    <div className="pay-page">

      {/* JUDUL */}

      <div className="dashboard-heading">

        <h1>KoperasiPay</h1>

        <p>
          Kelola saldo dan transaksi dompet digital
          anggota koperasi.
        </p>

      </div>

      {/* KARTU RINGKASAN */}

      <div className="summary-grid">

        <PayCard
          title="Total Saldo KoperasiPay"
          value={formatRupiah(totalSaldo)}
          icon={Wallet}
          color="purple"
        />

        <PayCard
          title="Total Top Up"
          value={formatRupiah(totalTopUp)}
          icon={ArrowDownLeft}
          color="green"
        />

        <PayCard
          title="Total Tarik Saldo"
          value={formatRupiah(totalTarik)}
          icon={ArrowUpRight}
          color="purple"
        />

        <PayCard
          title="Menunggu Persetujuan"
          value={pending.length}
          icon={Hourglass}
          color="green"
        />

      </div>

      {/* TAB TRANSAKSI */}

      <div className="pay-tabs">

        <button
          className={tab === "Semua" ? "active" : ""}
          onClick={() => setTab("Semua")}
        >
          Semua Transaksi
        </button>

        <button
          className={tab === "Top Up" ? "active" : ""}
          onClick={() => setTab("Top Up")}
        >

          <ArrowDownLeft size={18} />

          Top Up

          <span>
            {
              pending.filter(
                (item) => item.jenis === "Top Up"
              ).length
            }
          </span>

        </button>

        <button
          className={
            tab === "Tarik Saldo" ? "active" : ""
          }
          onClick={() => setTab("Tarik Saldo")}
        >

          <ArrowUpRight size={18} />

          Tarik Saldo

          <span>
            {
              pending.filter(
                (item) => item.jenis === "Tarik Saldo"
              ).length
            }
          </span>

        </button>

      </div>

      {/* SEARCH DAN FILTER */}

      <div className="pay-toolbar">

        <div className="pay-search">

          <Search size={19} />

          <input
            placeholder="Cari nama atau NIM..."
            value={search}
            onChange={(e) =>
              setSearch(e.target.value)
            }
          />

        </div>

        <select
          className="pay-filter"
          value={filter}
          onChange={(e) =>
            setFilter(e.target.value)
          }
        >

          <option value="Semua">
            Semua Status
          </option>

          <option>Menunggu</option>
          <option>Berhasil</option>
          <option>Ditolak</option>

        </select>

        <button
          className="pay-primary"
          onClick={openTambah}
        >
          <Plus size={18} />
          Simulasi Transaksi
        </button>

      </div>

      {/* TABEL TRANSAKSI */}

      <section className="pay-table-card">

        <div className="pay-table-heading">

          <Wallet size={24} />

          <h2>Transaksi KoperasiPay</h2>

        </div>

        <div className="pay-table-scroll">

          <table className="pay-table">

            <thead>

              <tr>
                <th>No</th>
                <th>Nama Anggota</th>
                <th>NIM</th>
                <th>Jenis Transaksi</th>
                <th>Nominal</th>
                <th>Metode</th>
                <th>Status</th>
                <th>Aksi</th>
              </tr>

            </thead>

            <tbody>

              {filteredTransaksi.length === 0 ? (

                <tr>

                  <td colSpan={8}>

                    <div className="pay-empty">

                      <Inbox
                        size={44}
                        strokeWidth={1.5}
                      />

                      <h3>
                        {transaksi.length === 0
                          ? "Belum ada transaksi"
                          : "Data tidak ditemukan"}
                      </h3>

                      <p>
                        Transaksi KoperasiPay akan
                        muncul di sini.
                      </p>

                    </div>

                  </td>

                </tr>

              ) : (

                filteredTransaksi.map((item, index) => (

                  <tr key={item.id}>

                    <td>{index + 1}</td>

                    <td>{item.nama}</td>

                    <td>{item.nim}</td>

                    <td>

                      <span
                        className={`pay-type ${
                          item.jenis === "Top Up"
                            ? "topup"
                            : "withdraw"
                        }`}
                      >
                        {item.jenis}
                      </span>

                    </td>

                    <td>
                      {formatRupiah(item.nominal)}
                    </td>

                    <td>{item.metode}</td>

                    <td>

                      <span
                        className={`pay-status ${
                          item.status.toLowerCase()
                        }`}
                      >
                        {item.status}
                      </span>

                    </td>

                    <td>

                      <button
                        className="pay-review"
                        onClick={() =>
                          openDetail(item)
                        }
                      >

                        {item.status === "Menunggu" ? (
                          "Tinjau"
                        ) : (
                          <Eye size={18} />
                        )}

                      </button>

                    </td>

                  </tr>

                ))

              )}

            </tbody>

          </table>

        </div>

        <div className="pay-table-footer">

          Menampilkan {filteredTransaksi.length} dari{" "}
          {transaksi.length} transaksi

        </div>

      </section>

      {/* MODAL SIMULASI TRANSAKSI */}

      {modal === "tambah" && (

        <div className="pay-modal-overlay">

          <div className="pay-modal">

            <div className="pay-modal-header">

              <h2>Simulasi Transaksi</h2>

              <button
                aria-label="Tutup"
                onClick={closeModal}
              >
                <X size={23} />
              </button>

            </div>

            <p className="pay-demo-note">
              Gunakan data fiktif untuk pengujian frontend.
            </p>

            <form
              className="pay-form"
              onSubmit={handleSave}
            >

              {/* DROPDOWN ANGGOTA */}

              <label>Pilih Anggota</label>

              <select
                name="anggotaId"
                value={form.anggotaId}
                onChange={handleAnggotaChange}
                required
              >

                <option value="">
                  -- Pilih Anggota --
                </option>

                {anggotaAktif.map((item) => (

                  <option
                    key={item.id}
                    value={item.id}
                  >
                    {item.nama} - {item.nim}
                  </option>

                ))}

              </select>

              {/* NIM OTOMATIS */}

              <label>NIM (Otomatis)</label>

              <input
                name="nim"
                value={form.nim}
                placeholder="NIM otomatis terisi"
                readOnly
              />

              {/* SALDO ANGGOTA OTOMATIS */}

              <label>Saldo Anggota Demo</label>

              <input
                value={formatRupiah(saldoAnggotaDipilih)}
                readOnly
                style={{
                  backgroundColor: "#E5F4EE",
                  color: "#006B53",
                  fontWeight: 600
                }}
              />

              {/* JENIS TRANSAKSI */}

              <label>Jenis Transaksi</label>

              <select
                name="jenis"
                value={form.jenis}
                onChange={handleChange}
              >

                <option>Top Up</option>
                <option>Tarik Saldo</option>

              </select>

              <label>Nominal (Rp)</label>

              <input
                type="number"
                name="nominal"
                min="1"
                step="1"
                value={form.nominal}
                onChange={handleChange}
                placeholder="Masukkan nominal"
                required
              />

              {/* PERINGATAN SALDO */}

              {form.anggotaId &&
                form.jenis === "Tarik Saldo" &&
                Number(form.nominal) > saldoAnggotaDipilih && (

                <p
                  className="pay-demo-note"
                  style={{
                    color: "#B91C1C"
                  }}
                >
                  Nominal tarik saldo melebihi saldo
                  anggota yang tersedia. Pengajuan dapat
                  dibuat, tetapi belum dapat disetujui.
                </p>

              )}

              <label>Metode Transaksi</label>

              <select
                name="metode"
                value={form.metode}
                onChange={handleChange}
              >

                <option>Transfer Bank</option>
                <option>QRIS</option>
                <option>Tunai</option>

              </select>

              <div className="pay-modal-footer">

                <button
                  type="button"
                  className="pay-cancel"
                  onClick={closeModal}
                >
                  Batal
                </button>

                <button
                  type="submit"
                  className="pay-primary"
                >
                  Simpan
                </button>

              </div>

            </form>

          </div>

        </div>

      )}

      {/* MODAL DETAIL DAN PERSETUJUAN */}

      {modal === "detail" && selected && (

        <div className="pay-modal-overlay">

          <div className="pay-modal">

            <div className="pay-modal-header">

              <h2>Detail Transaksi</h2>

              <button
                aria-label="Tutup"
                onClick={closeModal}
              >
                <X size={23} />
              </button>

            </div>

            <div className="pay-detail-icon">
              <Wallet size={36} />
            </div>

            <h2 className="pay-detail-value">
              {formatRupiah(selected.nominal)}
            </h2>

            <div className="pay-detail-list">

              {[
                ["Nama Anggota", selected.nama],
                ["NIM", selected.nim],
                ["Jenis Transaksi", selected.jenis],
                ["Metode", selected.metode],
                ["Tanggal", selected.tanggal],
                ["Status", selected.status],
                [
                  "Saldo Anggota Demo",
                  formatRupiah(
                    getSaldoAnggota(
                      anggota.find(
                        (item) =>
                          item.id === selected.anggotaId
                      )?.nim || selected.nim,
                      selected.anggotaId
                    )
                  )
                ]
              ].map(([label, value]) => (

                <div key={label}>

                  <span>{label}</span>

                  <strong>{value}</strong>

                </div>

              ))}

            </div>

            <div className="pay-modal-footer">

              {selected.status === "Menunggu" ? (

                <>

                  <button
                    className="pay-reject"
                    onClick={() =>
                      handleStatus(selected, "Ditolak")
                    }
                  >
                    Tolak
                  </button>

                  <button
                    className="pay-approve"
                    onClick={() =>
                      handleStatus(selected, "Berhasil")
                    }
                  >
                    Setujui
                  </button>

                </>

              ) : (

                <button
                  className="pay-primary"
                  onClick={closeModal}
                >
                  Tutup
                </button>

              )}

            </div>

          </div>

        </div>

      )}

    </div>
  );
}