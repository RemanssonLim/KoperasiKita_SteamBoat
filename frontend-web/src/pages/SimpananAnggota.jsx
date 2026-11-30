import { useState } from "react";
import {
  Coins,
  Wallet,
  CalendarCheck,
  HandCoins,
  Search,
  Plus,
  Inbox,
  Eye,
  Pencil,
  X
} from "lucide-react";

import { useKoperasi } from "../context/KoperasiContext";

import "./SimpananAnggota.css";

const initialForm = {
  anggotaId: "",
  nama: "",
  nim: "",
  jenis: "Simpanan Pokok",
  nominal: "",
  tanggal: "",
  keterangan: ""
};

/* FORMAT RUPIAH */

const formatRupiah = (value) => {
  return new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0
  }).format(value);
};

/* KARTU RINGKASAN */

function SimpananCard({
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
        <strong>{formatRupiah(value)}</strong>
      </div>

    </div>
  );
}

/* HALAMAN SIMPANAN */

export default function SimpananAnggota() {

  /* DATA TERHUBUNG DENGAN CONTEXT */

  const {
    anggota,
    simpanan,
    setSimpanan,
    setRiwayat,
    tambahRiwayat,
    tambahLog
  } = useKoperasi();

  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("Semua");

  const [modal, setModal] = useState(null);
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState(initialForm);

  /* ANGGOTA AKTIF */

  const anggotaAktif = anggota.filter(
    (item) => item.status === "Aktif"
  );

  /* HITUNG TOTAL SIMPANAN */

  const totalSimpanan = simpanan.reduce(
    (total, item) => total + Number(item.nominal),
    0
  );

  const totalJenis = (jenis) => {
    return simpanan
      .filter((item) => item.jenis === jenis)
      .reduce(
        (total, item) => total + Number(item.nominal),
        0
      );
  };

  /* SEARCH DAN FILTER */

  const filteredSimpanan = simpanan.filter((item) => {

    const keyword = search.toLowerCase();

    const matchesSearch =
      item.nama.toLowerCase().includes(keyword) ||
      item.nim.toLowerCase().includes(keyword);

    const matchesFilter =
      filter === "Semua" || item.jenis === filter;

    return matchesSearch && matchesFilter;
  });

  /* BUKA FORM TAMBAH */

  const openTambah = () => {

    if (anggotaAktif.length === 0) {
      alert(
        "Belum ada anggota aktif. " +
        "Tambahkan dan setujui KYC anggota terlebih dahulu."
      );
      return;
    }

    setSelected(null);
    setForm({ ...initialForm });
    setModal("tambah");
  };

  /* BUKA FORM EDIT */

  const openEdit = (item) => {

    const dataAnggota = item.anggotaId
      ? anggota.find(
          (data) => data.id === item.anggotaId
        )
      : anggota.find(
          (data) => data.nim === item.nim
        );

    setSelected(item);

    setForm({
      ...initialForm,
      ...item,
      anggotaId:
        dataAnggota?.id || item.anggotaId || ""
    });

    setModal("edit");
  };

  /* LIHAT DETAIL */

  const openDetail = (item) => {
    setSelected(item);
    setModal("detail");
  };

  /* TUTUP MODAL */

  const closeModal = () => {
    setModal(null);
    setSelected(null);
    setForm({ ...initialForm });
  };

  /* PILIH ANGGOTA OTOMATIS */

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

  /* SIMPAN DATA, RIWAYAT, DAN AUDIT LOG */

  const handleSave = (e) => {
    e.preventDefault();

    const nominal = Number(form.nominal);

    /* VALIDASI FORM */

    if (
      !form.tanggal ||
      !Number.isSafeInteger(nominal) ||
      nominal <= 0 ||
      ![
        "Simpanan Pokok",
        "Simpanan Wajib",
        "Simpanan Sukarela"
      ].includes(form.jenis)
    ) {
      alert("Pastikan data dan nominal simpanan valid.");
      return;
    }

    /* EDIT SIMPANAN */

    if (modal === "edit") {

      const current = simpanan.find(
        (item) => item.id === selected?.id
      );

      if (!current) {
        alert("Data simpanan tidak ditemukan.");
        return;
      }

      /* PERTAHANKAN IDENTITAS SIMPANAN LAMA */

      const data = {
        ...current,
        anggotaId:
          current.anggotaId || form.anggotaId || "",
        nama: current.nama,
        nim: current.nim,
        jenis: form.jenis,
        nominal,
        tanggal: form.tanggal,
        keterangan: form.keterangan || ""
      };

      /* UPDATE DATA SIMPANAN */

      setSimpanan((prev) =>
        prev.map((item) =>
          item.id === current.id
            ? { ...item, ...data }
            : item
        )
      );

      /* UPDATE RIWAYAT TRANSAKSI TERKAIT */

      setRiwayat((prev) =>
        prev.map((item) =>
          item.keterangan ===
          `Simpanan ID: ${current.id}`
            ? {
                ...item,
                nama: data.nama,
                nim: data.nim,
                jenis: data.jenis,
                nominal: data.nominal,
                tanggal: data.tanggal
              }
            : item
        )
      );

      /* AUDIT LOG EDIT SIMPANAN */

      tambahLog({
        modul: "Simpanan Anggota",

        aktivitas: "Edit Simpanan",

        keterangan:
          `Memperbarui ${data.jenis} anggota ` +
          `${data.nama} (NIM: ${data.nim}). ` +
          `Nominal sebelumnya: ` +
          `${formatRupiah(current.nominal)}. ` +
          `Nominal terbaru: ` +
          `${formatRupiah(data.nominal)}. ` +
          `Simpanan ID: ${current.id}.`,

        status: "Berhasil"
      });

    } else {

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

      /* BUAT ID SIMPANAN */

      const id = crypto.randomUUID();

      /* DATA SIMPANAN BARU */

      const data = {
        id,
        anggotaId: dataAnggota.id,
        nama: dataAnggota.nama,
        nim: dataAnggota.nim,
        jenis: form.jenis,
        nominal,
        tanggal: form.tanggal,
        keterangan: form.keterangan || ""
      };

      /* TAMBAHKAN DATA SIMPANAN */

      setSimpanan((prev) => [
        ...prev,
        data
      ]);

      /* OTOMATIS MASUK RIWAYAT TRANSAKSI */

      tambahRiwayat({
        nama: data.nama,
        nim: data.nim,
        jenis: data.jenis,
        nominal: data.nominal,
        tanggal: data.tanggal,
        status: "Berhasil",
        keterangan: `Simpanan ID: ${id}`
      });

      /* AUDIT LOG CATAT SIMPANAN */

      tambahLog({
        modul: "Simpanan Anggota",

        aktivitas: "Catat Simpanan",

        keterangan:
          `Mencatat ${data.jenis} anggota ` +
          `${data.nama} (NIM: ${data.nim}) ` +
          `sebesar ${formatRupiah(data.nominal)}. ` +
          `Simpanan ID: ${id}.`,

        status: "Berhasil"
      });

    }

    closeModal();
  };

  return (
    <div className="simpanan-page">

      {/* JUDUL HALAMAN */}

      <div className="dashboard-heading">

        <h1>Simpanan Anggota</h1>

        <p>
          Kelola simpanan pokok, wajib, dan sukarela
          anggota koperasi.
        </p>

      </div>

      {/* RINGKASAN SIMPANAN */}

      <div className="summary-grid">

        <SimpananCard
          title="Total Simpanan"
          value={totalSimpanan}
          icon={Coins}
          color="green"
        />

        <SimpananCard
          title="Simpanan Pokok"
          value={totalJenis("Simpanan Pokok")}
          icon={Wallet}
          color="purple"
        />

        <SimpananCard
          title="Simpanan Wajib"
          value={totalJenis("Simpanan Wajib")}
          icon={CalendarCheck}
          color="green"
        />

        <SimpananCard
          title="Simpanan Sukarela"
          value={totalJenis("Simpanan Sukarela")}
          icon={HandCoins}
          color="purple"
        />

      </div>

      {/* SEARCH DAN FILTER */}

      <div className="simpanan-toolbar">

        <div className="simpanan-search">

          <Search size={19} />

          <input
            type="text"
            placeholder="Cari nama atau NIM..."
            value={search}
            onChange={(e) =>
              setSearch(e.target.value)
            }
          />

        </div>

        <select
          className="simpanan-filter"
          value={filter}
          onChange={(e) =>
            setFilter(e.target.value)
          }
        >

          <option value="Semua">
            Semua Jenis
          </option>

          <option>Simpanan Pokok</option>
          <option>Simpanan Wajib</option>
          <option>Simpanan Sukarela</option>

        </select>

        <button
          className="simpanan-primary"
          onClick={openTambah}
        >
          <Plus size={19} />
          Catat Simpanan
        </button>

      </div>

      {/* TABEL SIMPANAN */}

      <section className="simpanan-table-card">

        <div className="simpanan-table-heading">

          <Coins size={24} />

          <h2>Daftar Simpanan Anggota</h2>

        </div>

        <div className="simpanan-table-scroll">

          <table className="simpanan-table">

            <thead>

              <tr>
                <th>No</th>
                <th>Nama Anggota</th>
                <th>NIM</th>
                <th>Jenis Simpanan</th>
                <th>Nominal</th>
                <th>Tanggal</th>
                <th>Aksi</th>
              </tr>

            </thead>

            <tbody>

              {filteredSimpanan.length === 0 ? (

                <tr>

                  <td colSpan={7}>

                    <div className="simpanan-empty">

                      <Inbox
                        size={44}
                        strokeWidth={1.5}
                      />

                      <h3>
                        {simpanan.length === 0
                          ? "Belum ada simpanan"
                          : "Data tidak ditemukan"}
                      </h3>

                      <p>
                        {simpanan.length === 0
                          ? "Data simpanan anggota akan muncul di sini."
                          : "Coba gunakan pencarian atau filter lainnya."}
                      </p>

                    </div>

                  </td>

                </tr>

              ) : (

                filteredSimpanan.map((item, index) => (

                  <tr key={item.id}>

                    <td>{index + 1}</td>

                    <td>{item.nama}</td>

                    <td>{item.nim}</td>

                    <td>

                      <span
                        className={`simpanan-badge ${
                          item.jenis
                            .replace("Simpanan ", "")
                            .toLowerCase()
                        }`}
                      >
                        {item.jenis}
                      </span>

                    </td>

                    <td>
                      {formatRupiah(item.nominal)}
                    </td>

                    <td>{item.tanggal}</td>

                    <td>

                      <div className="simpanan-actions">

                        <button
                          title="Lihat detail"
                          aria-label="Lihat detail"
                          onClick={() =>
                            openDetail(item)
                          }
                        >
                          <Eye size={18} />
                        </button>

                        <button
                          title="Edit simpanan"
                          aria-label="Edit simpanan"
                          onClick={() =>
                            openEdit(item)
                          }
                        >
                          <Pencil size={17} />
                        </button>

                      </div>

                    </td>

                  </tr>

                ))

              )}

            </tbody>

          </table>

        </div>

        <div className="simpanan-table-footer">

          Menampilkan {filteredSimpanan.length} dari{" "}
          {simpanan.length} data simpanan

        </div>

      </section>

      {/* MODAL TAMBAH DAN EDIT */}

      {(modal === "tambah" || modal === "edit") && (

        <div className="simpanan-modal-overlay">

          <div className="simpanan-modal">

            <div className="simpanan-modal-header">

              <h2>
                {modal === "tambah"
                  ? "Catat Simpanan"
                  : "Edit Simpanan"}
              </h2>

              <button
                aria-label="Tutup"
                onClick={closeModal}
              >
                <X size={23} />
              </button>

            </div>

            <form
              className="simpanan-form"
              onSubmit={handleSave}
            >

              {/* DROPDOWN ANGGOTA */}

              {modal === "tambah" ? (

                <>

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

                </>

              ) : (

                <>

                  <label>Nama Anggota</label>

                  <input
                    name="nama"
                    value={form.nama}
                    readOnly
                  />

                </>

              )}

              {/* NIM OTOMATIS */}

              <label>NIM (Otomatis)</label>

              <input
                name="nim"
                value={form.nim}
                placeholder="NIM otomatis terisi"
                readOnly
              />

              <label>Jenis Simpanan</label>

              <select
                name="jenis"
                value={form.jenis}
                onChange={handleChange}
              >

                <option>Simpanan Pokok</option>

                <option>Simpanan Wajib</option>

                <option>Simpanan Sukarela</option>

              </select>

              <label>Nominal Simpanan (Rp)</label>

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

              <label>Tanggal Pembayaran</label>

              <input
                type="date"
                name="tanggal"
                value={form.tanggal}
                onChange={handleChange}
                required
              />

              <label>Keterangan (Opsional)</label>

              <textarea
                name="keterangan"
                value={form.keterangan}
                onChange={handleChange}
                placeholder="Tambahkan keterangan"
                rows={3}
              />

              <div className="simpanan-modal-footer">

                <button
                  type="button"
                  className="simpanan-cancel"
                  onClick={closeModal}
                >
                  Batal
                </button>

                <button
                  type="submit"
                  className="simpanan-primary"
                >
                  Simpan
                </button>

              </div>

            </form>

          </div>

        </div>

      )}

      {/* MODAL DETAIL */}

      {modal === "detail" && selected && (

        <div className="simpanan-modal-overlay">

          <div className="simpanan-modal">

            <div className="simpanan-modal-header">

              <h2>Detail Simpanan</h2>

              <button
                aria-label="Tutup"
                onClick={closeModal}
              >
                <X size={23} />
              </button>

            </div>

            <div className="simpanan-detail-icon">
              <Coins size={36} />
            </div>

            <h2 className="simpanan-detail-value">
              {formatRupiah(selected.nominal)}
            </h2>

            <div className="simpanan-detail-list">

              {[
                ["Nama Anggota", selected.nama],
                ["NIM", selected.nim],
                ["Jenis Simpanan", selected.jenis],
                ["Tanggal", selected.tanggal],
                [
                  "Keterangan",
                  selected.keterangan || "-"
                ]
              ].map(([label, value]) => (

                <div key={label}>

                  <span>{label}</span>

                  <strong>{value}</strong>

                </div>

              ))}

            </div>

            <button
              className="simpanan-primary simpanan-close"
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