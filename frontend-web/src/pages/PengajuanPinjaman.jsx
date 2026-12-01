import { useState } from "react";
import {
  FileText,
  Hourglass,
  HandCoins,
  XCircle,
  Search,
  Plus,
  Inbox,
  Eye,
  X
} from "lucide-react";

import { useKoperasi } from "../context/KoperasiContext";

import "./PengajuanPinjaman.css";

const initialForm = {
  anggotaId: "",
  nama: "",
  nim: "",
  jenis: "Dana Darurat",
  nominal: "",
  tenor: "3",
  tujuan: ""
};

const formatRupiah = (value) =>
  new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0
  }).format(value);

/* KARTU RINGKASAN */

function PinjamanCard({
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

/* HALAMAN PENGAJUAN PINJAMAN */

export default function PengajuanPinjaman() {

  /* DATA TERHUBUNG DENGAN CONTEXT */

  const {
    anggota,
    pinjaman,
    setPinjaman,
    riwayat,
    tambahRiwayat,
    tambahLog
  } = useKoperasi();

  const [tab, setTab] = useState("Semua");
  const [search, setSearch] = useState("");
  const [jenisFilter, setJenisFilter] =
    useState("Semua");

  const [modal, setModal] = useState(null);
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState(initialForm);
  const [alasan, setAlasan] = useState("");

  /* ANGGOTA AKTIF */

  const anggotaAktif = anggota.filter(
    (item) => item.status === "Aktif"
  );

  /* RINGKASAN DATA */

  const menunggu = pinjaman.filter(
    (item) => item.status === "Menunggu"
  );

  const disetujui = pinjaman.filter(
    (item) => item.status === "Disetujui"
  );

  const aktif = pinjaman.filter(
    (item) => item.status === "Aktif"
  );

  const ditolak = pinjaman.filter(
    (item) => item.status === "Ditolak"
  );

  /* FILTER DATA */

  const filteredPinjaman = pinjaman.filter((item) => {

    const keyword = search.toLowerCase();

    const matchesSearch =
      item.nama.toLowerCase().includes(keyword) ||
      item.nim.toLowerCase().includes(keyword);

    const matchesTab =
      tab === "Semua" || item.status === tab;

    const matchesJenis =
      jenisFilter === "Semua" ||
      item.jenis === jenisFilter;

    return (
      matchesSearch &&
      matchesTab &&
      matchesJenis
    );
  });

  /* CARI ANGGOTA TERKAIT */

  const cariAnggota = (item) => {

    if (!item) return null;

    return item.anggotaId
      ? anggota.find(
          (data) => data.id === item.anggotaId
        )
      : anggota.find(
          (data) => data.nim === item.nim
        );

  };

  /* BUKA FORM */

  const openTambah = () => {

    if (anggotaAktif.length === 0) {
      alert(
        "Belum ada anggota aktif. " +
        "Tambahkan dan setujui KYC anggota terlebih dahulu."
      );
      return;
    }

    setForm({ ...initialForm });
    setSelected(null);
    setModal("tambah");
  };

  const openDetail = (item) => {
    setSelected(item);
    setAlasan("");
    setModal("detail");
  };

  const closeModal = () => {
    setModal(null);
    setSelected(null);
    setAlasan("");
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

  /* INPUT FORM */

  const handleChange = (e) => {

    const { name, value } = e.target;

    setForm((prev) => ({
      ...prev,
      [name]: value
    }));

  };

  /* SIMPAN PENGAJUAN DEMO */

  const handleSave = (e) => {
    e.preventDefault();

    const nominal = Number(form.nominal);
    const tenor = Number(form.tenor);

    /* VALIDASI ANGGOTA */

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
      !form.tujuan.trim() ||
      !Number.isSafeInteger(nominal) ||
      nominal <= 0 ||
      ![1, 2, 3, 6, 12].includes(tenor) ||
      ![
        "Dana Darurat",
        "Pinjaman Umum"
      ].includes(form.jenis)
    ) {
      alert("Pastikan seluruh data pengajuan valid.");
      return;
    }

    /* BUAT DATA PENGAJUAN */

    const data = {
      id: crypto.randomUUID(),
      anggotaId: dataAnggota.id,
      nama: dataAnggota.nama,
      nim: dataAnggota.nim,
      jenis: form.jenis,
      tujuan: form.tujuan.trim(),
      nominal,
      tenor,
      tanggal: new Date().toLocaleDateString("id-ID"),
      status: "Menunggu",
      alasanPenolakan: ""
    };

    /* SIMPAN DATA PINJAMAN */

    setPinjaman((prev) => [
      data,
      ...prev
    ]);

    /* AUDIT LOG PENGAJUAN PINJAMAN */

    tambahLog({
      modul: "Pengajuan Pinjaman",

      aktivitas: "Pengajuan Pinjaman Baru",

      keterangan:
        `Membuat pengajuan ${data.jenis} untuk ` +
        `${data.nama} (NIM: ${data.nim}). ` +
        `Nominal: ${formatRupiah(data.nominal)}. ` +
        `Tenor: ${data.tenor} bulan. ` +
        `Status: Menunggu Persetujuan. ` +
        `Pinjaman ID: ${data.id}.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* PERSETUJUAN PINJAMAN */

  const handleApprove = () => {

    const current = pinjaman.find(
      (item) => item.id === selected?.id
    );

    if (!current || current.status !== "Menunggu") {
      return;
    }

    /* VALIDASI STATUS ANGGOTA */

    const dataAnggota = cariAnggota(current);

    if (
      !dataAnggota ||
      dataAnggota.status !== "Aktif"
    ) {

      tambahLog({
        modul: "Pengajuan Pinjaman",

        aktivitas: "Persetujuan Pinjaman Gagal",

        keterangan:
          `Pengajuan pinjaman ${current.id} ` +
          `gagal disetujui karena anggota ` +
          `tidak ditemukan atau tidak aktif.`,

        status: "Gagal"
      });

      alert("Anggota tidak ditemukan atau tidak aktif.");
      return;
    }

    /* KONFIRMASI PERSETUJUAN */

    if (!window.confirm(
      "Setujui pengajuan demo ini?"
    )) {
      return;
    }

    /* UPDATE STATUS PINJAMAN */

    setPinjaman((prev) =>
      prev.map((item) =>
        item.id === current.id &&
        item.status === "Menunggu"
          ? {
              ...item,
              anggotaId: dataAnggota.id,
              status: "Disetujui"
            }
          : item
      )
    );

    /* AUDIT LOG PERSETUJUAN */

    tambahLog({
      modul: "Pengajuan Pinjaman",

      aktivitas: "Persetujuan Pinjaman",

      keterangan:
        `Menyetujui pengajuan ${current.jenis} ` +
        `anggota ${current.nama} ` +
        `(NIM: ${current.nim}). ` +
        `Nominal: ${formatRupiah(current.nominal)}. ` +
        `Tenor: ${current.tenor} bulan. ` +
        `Status berubah dari Menunggu menjadi Disetujui. ` +
        `Pinjaman ID: ${current.id}.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* PENOLAKAN PINJAMAN */

  const handleReject = () => {

    const current = pinjaman.find(
      (item) => item.id === selected?.id
    );

    if (!current || current.status !== "Menunggu") {
      return;
    }

    if (!alasan.trim()) {
      alert("Masukkan alasan penolakan.");
      return;
    }

    if (!window.confirm(
      "Tolak pengajuan demo ini?"
    )) {
      return;
    }

    /* UPDATE STATUS PINJAMAN */

    setPinjaman((prev) =>
      prev.map((item) =>
        item.id === current.id &&
        item.status === "Menunggu"
          ? {
              ...item,
              status: "Ditolak",
              alasanPenolakan: alasan.trim()
            }
          : item
      )
    );

    /* AUDIT LOG PENOLAKAN */

    tambahLog({
      modul: "Pengajuan Pinjaman",

      aktivitas: "Penolakan Pinjaman",

      keterangan:
        `Menolak pengajuan ${current.jenis} ` +
        `anggota ${current.nama} ` +
        `(NIM: ${current.nim}). ` +
        `Nominal: ${formatRupiah(current.nominal)}. ` +
        `Alasan penolakan: ${alasan.trim()}. ` +
        `Pinjaman ID: ${current.id}.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* SIMULASI PENCAIRAN, RIWAYAT, DAN AUDIT LOG */

  const handleCairkan = () => {

    const current = pinjaman.find(
      (item) => item.id === selected?.id
    );

    /* VALIDASI STATUS PINJAMAN */

    if (!current || current.status !== "Disetujui") {
      return;
    }

    /* VALIDASI STATUS ANGGOTA */

    const dataAnggota = cariAnggota(current);

    if (
      !dataAnggota ||
      dataAnggota.status !== "Aktif"
    ) {

      tambahLog({
        modul: "Pengajuan Pinjaman",

        aktivitas: "Pencairan Pinjaman Gagal",

        keterangan:
          `Simulasi pencairan pinjaman ${current.id} ` +
          `gagal karena anggota tidak ditemukan ` +
          `atau tidak aktif.`,

        status: "Gagal"
      });

      alert("Anggota tidak ditemukan atau tidak aktif.");
      return;
    }

    const nominal = Number(current.nominal);

    /* VALIDASI NOMINAL */

    if (
      !Number.isSafeInteger(nominal) ||
      nominal <= 0
    ) {

      tambahLog({
        modul: "Pengajuan Pinjaman",

        aktivitas: "Pencairan Pinjaman Gagal",

        keterangan:
          `Simulasi pencairan pinjaman anggota ` +
          `${current.nama} gagal karena nominal ` +
          `pinjaman tidak valid. ` +
          `Pinjaman ID: ${current.id}.`,

        status: "Gagal"
      });

      alert("Nominal pinjaman tidak valid.");
      return;
    }

    /* KONFIRMASI PENCAIRAN DEMO */

    if (!window.confirm(
      "Simulasikan pencairan pinjaman ini?"
    )) {
      return;
    }

    const tanggalPencairan =
      new Date().toISOString();

    /* UPDATE STATUS MENJADI AKTIF */

    setPinjaman((prev) =>
      prev.map((item) =>
        item.id === current.id &&
        item.status === "Disetujui"
          ? {
              ...item,
              anggotaId: dataAnggota.id,
              status: "Aktif",
              tanggalPencairan
            }
          : item
      )
    );

    /* IDENTITAS RIWAYAT TRANSAKSI */

    const keterangan =
      `Pinjaman ID: ${current.id}`;

    /* CEGAH PENCATATAN GANDA */

    const sudahTercatat = riwayat.some(
      (item) => item.keterangan === keterangan
    );

    /* OTOMATIS MASUK KE RIWAYAT TRANSAKSI */

    if (!sudahTercatat) {

      tambahRiwayat({
        nama: current.nama,
        nim: current.nim,
        jenis: "Pencairan Pinjaman",
        nominal,
        status: "Berhasil",
        keterangan
      });

    }

    /* AUDIT LOG PENCAIRAN PINJAMAN */

    tambahLog({
      modul: "Pengajuan Pinjaman",

      aktivitas: "Pencairan Pinjaman",

      keterangan:
        `Melakukan simulasi pencairan ${current.jenis} ` +
        `untuk anggota ${current.nama} ` +
        `(NIM: ${current.nim}). ` +
        `Nominal: ${formatRupiah(nominal)}. ` +
        `Tenor: ${current.tenor} bulan. ` +
        `Status berubah dari Disetujui menjadi Aktif. ` +
        `Pinjaman ID: ${current.id}.`,

      status: "Berhasil"
    });

    closeModal();
  };

  return (
    <div className="pinjaman-page">

      {/* JUDUL HALAMAN */}

      <div className="dashboard-heading">

        <h1>Pengajuan Pinjaman</h1>

        <p>
          Kelola dan tinjau pengajuan pinjaman
          anggota koperasi.
        </p>

      </div>

      {/* KARTU RINGKASAN */}

      <div className="summary-grid">

        <PinjamanCard
          title="Total Pengajuan"
          value={pinjaman.length}
          icon={FileText}
          color="green"
        />

        <PinjamanCard
          title="Menunggu Persetujuan"
          value={menunggu.length}
          icon={Hourglass}
          color="purple"
        />

        <PinjamanCard
          title="Pinjaman Aktif"
          value={aktif.length}
          icon={HandCoins}
          color="green"
        />

        <PinjamanCard
          title="Pengajuan Ditolak"
          value={ditolak.length}
          icon={XCircle}
          color="red"
        />

      </div>

      {/* TAB STATUS */}

      <div className="pinjaman-tabs">

        {[
          ["Semua", "Semua Pengajuan"],
          ["Menunggu", `Menunggu (${menunggu.length})`],
          ["Disetujui", `Disetujui (${disetujui.length})`],
          ["Aktif", `Aktif (${aktif.length})`],
          ["Ditolak", `Ditolak (${ditolak.length})`]
        ].map(([value, label]) => (

          <button
            key={value}
            className={tab === value ? "active" : ""}
            onClick={() => setTab(value)}
          >
            {label}
          </button>

        ))}

      </div>

      {/* SEARCH DAN FILTER */}

      <div className="pinjaman-toolbar">

        <div className="pinjaman-search">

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
          className="pinjaman-filter"
          value={jenisFilter}
          onChange={(e) =>
            setJenisFilter(e.target.value)
          }
        >

          <option value="Semua">
            Semua Jenis
          </option>

          <option>Dana Darurat</option>

          <option>Pinjaman Umum</option>

        </select>

        <button
          className="pinjaman-primary"
          onClick={openTambah}
        >
          <Plus size={19} />
          Simulasi Pengajuan
        </button>

      </div>

      {/* TABEL PENGAJUAN */}

      <section className="pinjaman-table-card">

        <div className="pinjaman-table-heading">

          <FileText size={24} />

          <h2>Daftar Pengajuan Pinjaman</h2>

        </div>

        <div className="pinjaman-table-scroll">

          <table className="pinjaman-table">

            <thead>

              <tr>
                <th>No</th>
                <th>Nama Anggota</th>
                <th>NIM</th>
                <th>Jenis Pinjaman</th>
                <th>Nominal</th>
                <th>Tenor</th>
                <th>Status</th>
                <th>Aksi</th>
              </tr>

            </thead>

            <tbody>

              {filteredPinjaman.length === 0 ? (

                <tr>

                  <td colSpan={8}>

                    <div className="pinjaman-empty">

                      <Inbox
                        size={44}
                        strokeWidth={1.5}
                      />

                      <h3>
                        {pinjaman.length === 0
                          ? "Belum ada pengajuan pinjaman"
                          : "Data tidak ditemukan"}
                      </h3>

                      <p>
                        Pengajuan pinjaman anggota
                        akan muncul di sini.
                      </p>

                    </div>

                  </td>

                </tr>

              ) : (

                filteredPinjaman.map((item, index) => (

                  <tr key={item.id}>

                    <td>{index + 1}</td>

                    <td>{item.nama}</td>

                    <td>{item.nim}</td>

                    <td>{item.jenis}</td>

                    <td>
                      {formatRupiah(item.nominal)}
                    </td>

                    <td>{item.tenor} bulan</td>

                    <td>

                      <span
                        className={`pinjaman-status ${
                          item.status.toLowerCase()
                        }`}
                      >
                        {item.status}
                      </span>

                    </td>

                    <td>

                      <button
                        className="pinjaman-review"
                        onClick={() =>
                          openDetail(item)
                        }
                      >
                        {item.status === "Menunggu"
                          ? "Tinjau"
                          : item.status === "Disetujui"
                          ? "Detail"
                          : <Eye size={18} />}
                      </button>

                    </td>

                  </tr>

                ))

              )}

            </tbody>

          </table>

        </div>

        <div className="pinjaman-table-footer">

          Menampilkan {filteredPinjaman.length} dari{" "}
          {pinjaman.length} pengajuan

        </div>

      </section>

      {/* MODAL SIMULASI PENGAJUAN */}

      {modal === "tambah" && (

        <div className="pinjaman-modal-overlay">

          <div className="pinjaman-modal">

            <div className="pinjaman-modal-header">

              <h2>Simulasi Pengajuan Pinjaman</h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>

            </div>

            <p className="pinjaman-demo-note">
              Gunakan data fiktif untuk menguji frontend.
              Tidak ada pinjaman atau pencairan uang nyata.
            </p>

            <form
              className="pinjaman-form"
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

              <label>Jenis Pinjaman</label>

              <select
                name="jenis"
                value={form.jenis}
                onChange={handleChange}
              >

                <option>Dana Darurat</option>

                <option>Pinjaman Umum</option>

              </select>

              <label>Nominal Pinjaman (Rp)</label>

              <input
                type="number"
                name="nominal"
                min="1"
                step="1"
                value={form.nominal}
                onChange={handleChange}
                placeholder="Masukkan nominal pinjaman"
                required
              />

              <label>Tenor Pinjaman</label>

              <select
                name="tenor"
                value={form.tenor}
                onChange={handleChange}
              >

                <option value="1">1 Bulan</option>

                <option value="2">2 Bulan</option>

                <option value="3">3 Bulan</option>

                <option value="6">6 Bulan</option>

                <option value="12">12 Bulan</option>

              </select>

              <label>Tujuan Pinjaman</label>

              <textarea
                name="tujuan"
                value={form.tujuan}
                onChange={handleChange}
                placeholder="Masukkan tujuan pinjaman"
                rows={3}
                required
              />

              <div className="pinjaman-modal-footer">

                <button
                  type="button"
                  className="pinjaman-cancel"
                  onClick={closeModal}
                >
                  Batal
                </button>

                <button
                  type="submit"
                  className="pinjaman-primary"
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

        <div className="pinjaman-modal-overlay">

          <div className="pinjaman-modal">

            <div className="pinjaman-modal-header">

              <h2>Detail Pengajuan Pinjaman</h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>

            </div>

            <div className="pinjaman-detail-icon">

              <HandCoins size={36} />

            </div>

            <h2 className="pinjaman-detail-value">

              {formatRupiah(selected.nominal)}

            </h2>

            <div className="pinjaman-detail-list">

              {[
                ["Nama Anggota", selected.nama],
                ["NIM", selected.nim],
                [
                  "Status Anggota",
                  cariAnggota(selected)?.status ||
                  "Tidak ditemukan"
                ],
                ["Jenis Pinjaman", selected.jenis],
                ["Tenor", `${selected.tenor} bulan`],
                ["Tujuan Pinjaman", selected.tujuan],
                ["Tanggal Pengajuan", selected.tanggal],
                ["Status", selected.status]
              ].map(([label, value]) => (

                <div key={label}>

                  <span>{label}</span>

                  <strong>{value}</strong>

                </div>

              ))}

              {selected.status === "Aktif" &&
                selected.tanggalPencairan && (

                <div>

                  <span>Tanggal Pencairan</span>

                  <strong>
                    {new Date(
                      selected.tanggalPencairan
                    ).toLocaleString("id-ID")}
                  </strong>

                </div>

              )}

              {selected.status === "Ditolak" && (

                <div>

                  <span>Alasan Penolakan</span>

                  <strong>
                    {selected.alasanPenolakan}
                  </strong>

                </div>

              )}

            </div>

            {selected.status === "Menunggu" && (

              <div className="pinjaman-reason">

                <label>
                  Alasan Penolakan
                  (wajib diisi jika ditolak)
                </label>

                <textarea
                  value={alasan}
                  onChange={(e) =>
                    setAlasan(e.target.value)
                  }
                  placeholder="Masukkan alasan penolakan..."
                  rows={3}
                />

              </div>

            )}

            <div className="pinjaman-modal-footer">

              {selected.status === "Menunggu" ? (

                <>

                  <button
                    className="pinjaman-reject"
                    onClick={handleReject}
                  >
                    Tolak
                  </button>

                  <button
                    className="pinjaman-approve"
                    onClick={handleApprove}
                  >
                    Setujui
                  </button>

                </>

              ) : selected.status === "Disetujui" ? (

                <>

                  <button
                    className="pinjaman-cancel"
                    onClick={closeModal}
                  >
                    Tutup
                  </button>

                  <button
                    className="pinjaman-approve"
                    onClick={handleCairkan}
                  >
                    Simulasi Pencairan
                  </button>

                </>

              ) : (

                <button
                  className="pinjaman-primary"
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