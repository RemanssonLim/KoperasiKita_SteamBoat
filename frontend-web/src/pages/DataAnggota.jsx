import { useState } from "react";
import {
  Users,
  ShieldCheck,
  Search,
  Plus,
  Eye,
  Pencil,
  Inbox,
  X,
  CheckCircle,
  XCircle
} from "lucide-react";

import { useKoperasi } from "../context/KoperasiContext";

import "./DataAnggota.css";

const initialForm = {
  nama: "",
  nim: "",
  email: "",
  prodi: "",
  telepon: "",
  status: "Menunggu"
};

export default function DataAnggota() {

  const [tab, setTab] = useState("anggota");

  /* DATA TERHUBUNG DENGAN CONTEXT */

  const {
    anggota,
    setAnggota,
    tambahLog
  } = useKoperasi();

  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("Semua");

  const [modal, setModal] = useState(null);
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState(initialForm);

  /* PENCARIAN DAN FILTER */

  const filteredAnggota = anggota.filter((item) => {

    const keyword = search.toLowerCase();

    const matchesSearch =
      item.nama.toLowerCase().includes(keyword) ||
      item.nim.toLowerCase().includes(keyword) ||
      item.email.toLowerCase().includes(keyword);

    const matchesStatus =
      filter === "Semua" || item.status === filter;

    return matchesSearch && matchesStatus;
  });

  const pendingKYC = anggota.filter(
    (item) => item.status === "Menunggu"
  );

  /* TAMBAH ANGGOTA */

  const openTambah = () => {
    setForm({ ...initialForm });
    setSelected(null);
    setModal("tambah");
  };

  /* EDIT ANGGOTA */

  const openEdit = (item) => {
    setSelected(item);
    setForm({ ...item });
    setModal("edit");
  };

  /* DETAIL ANGGOTA */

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

  /* PERUBAHAN INPUT */

  const handleChange = (e) => {

    const { name, value } = e.target;

    setForm((prev) => ({
      ...prev,
      [name]: value
    }));

  };

  /* SIMPAN DATA DAN AUDIT LOG OTOMATIS */

  const handleSave = (e) => {
    e.preventDefault();

    /* VALIDASI FORM */

    if (
      !form.nama.trim() ||
      !form.nim.trim() ||
      !form.email.trim() ||
      !form.prodi.trim() ||
      !form.telepon.trim()
    ) {
      alert("Lengkapi seluruh data anggota.");
      return;
    }

    /* CEGAH DATA ANGGOTA GANDA */

    const duplicate = anggota.some(
      (item) =>
        item.id !== selected?.id &&
        (
          item.nim === form.nim.trim() ||
          item.email.toLowerCase() ===
            form.email.trim().toLowerCase()
        )
    );

    if (duplicate) {
      alert("NIM atau email sudah terdaftar.");
      return;
    }

    const cleanForm = {
      ...form,
      nama: form.nama.trim(),
      nim: form.nim.trim(),
      email: form.email.trim(),
      prodi: form.prodi.trim(),
      telepon: form.telepon.trim()
    };

    if (modal === "edit") {

      /* AMBIL DATA ANGGOTA TERBARU */

      const current = anggota.find(
        (item) => item.id === selected?.id
      );

      if (!current) {
        alert("Data anggota tidak ditemukan.");
        return;
      }

      /* UPDATE DATA ANGGOTA */

      setAnggota((prev) =>
        prev.map((item) =>
          item.id === current.id
            ? { ...item, ...cleanForm }
            : item
        )
      );

      /* AUDIT LOG EDIT ANGGOTA */

      tambahLog({
        modul: "Data Anggota",
        aktivitas: "Edit Data Anggota",
        keterangan:
          `Memperbarui data anggota ${cleanForm.nama}. ` +
          `NIM: ${cleanForm.nim}.`,
        status: "Berhasil"
      });

      /* AUDIT LOG PERUBAHAN STATUS */

      if (current.status !== cleanForm.status) {

        tambahLog({
          modul: "Data Anggota",
          aktivitas: "Perubahan Status Anggota",
          keterangan:
            `Status anggota ${cleanForm.nama} berubah ` +
            `dari ${current.status} menjadi ${cleanForm.status}.`,
          status: "Berhasil"
        });

      }

    } else {

      /* DATA ANGGOTA BARU */

      const data = {
        ...cleanForm,
        id: crypto.randomUUID(),
        tanggal: new Date().toLocaleDateString(
          "id-ID",
          {
            day: "numeric",
            month: "short",
            year: "numeric"
          }
        ),
        status: "Menunggu"
      };

      /* SIMPAN ANGGOTA */

      setAnggota((prev) => [
        ...prev,
        data
      ]);

      /* AUDIT LOG TAMBAH ANGGOTA */

      tambahLog({
        modul: "Data Anggota",
        aktivitas: "Tambah Anggota",
        keterangan:
          `Menambahkan anggota baru ${data.nama}. ` +
          `NIM: ${data.nim}.`,
        status: "Berhasil"
      });

    }

    closeModal();
  };

  /* SIMULASI VERIFIKASI KYC */

  const handleKYC = (id, status) => {

    /* VALIDASI DATA ANGGOTA */

    const current = anggota.find(
      (item) => item.id === id
    );

    if (!current || current.status !== "Menunggu") {
      return;
    }

    if (
      status !== "Aktif" &&
      status !== "Ditolak"
    ) {
      return;
    }

    /* UPDATE STATUS ANGGOTA */

    setAnggota((prev) =>
      prev.map((item) =>
        item.id === id &&
        item.status === "Menunggu"
          ? { ...item, status }
          : item
      )
    );

    /* AUDIT LOG VERIFIKASI KYC */

    tambahLog({
      modul: "Verifikasi KYC",

      aktivitas:
        status === "Aktif"
          ? "Persetujuan KYC"
          : "Penolakan KYC",

      keterangan:
        status === "Aktif"
          ? `Verifikasi KYC anggota ${current.nama} ` +
            `dengan NIM ${current.nim} disetujui.`
          : `Verifikasi KYC anggota ${current.nama} ` +
            `dengan NIM ${current.nim} ditolak.`,

      status: "Berhasil"
    });

  };

  return (
    <div className="anggota-page">

      {/* JUDUL HALAMAN */}

      <div className="dashboard-heading">

        <h1>Data Anggota & Verifikasi KYC</h1>

        <p>
          Kelola data anggota dan verifikasi
          identitas anggota koperasi.
        </p>

      </div>

      {/* TAB NAVIGASI */}

      <div className="anggota-tabs">

        <button
          className={tab === "anggota" ? "active" : ""}
          onClick={() => {
            setTab("anggota");
            setFilter("Semua");
            setSearch("");
          }}
        >
          <Users size={19} />
          Data Anggota
        </button>

        <button
          className={tab === "kyc" ? "active" : ""}
          onClick={() => {
            setTab("kyc");
            setSearch("");
          }}
        >
          <ShieldCheck size={19} />
          Verifikasi KYC

          <span className="kyc-count">
            {pendingKYC.length}
          </span>

        </button>

      </div>

      {/* HALAMAN DATA ANGGOTA */}

      {tab === "anggota" && (

        <>

          <div className="anggota-toolbar">

            <div className="anggota-search">

              <Search size={19} />

              <input
                type="text"
                placeholder="Cari nama, NIM, atau email..."
                value={search}
                onChange={(e) =>
                  setSearch(e.target.value)
                }
              />

            </div>

            <select
              className="anggota-filter"
              value={filter}
              onChange={(e) =>
                setFilter(e.target.value)
              }
            >

              <option value="Semua">
                Semua Status
              </option>

              <option value="Aktif">
                Aktif
              </option>

              <option value="Menunggu">
                Menunggu
              </option>

              <option value="Ditolak">
                Ditolak
              </option>

              <option value="Nonaktif">
                Nonaktif
              </option>

            </select>

            <button
              className="anggota-primary"
              onClick={openTambah}
            >
              <Plus size={19} />
              Tambah Anggota
            </button>

          </div>

          <section className="anggota-table-card">

            <div className="anggota-table-scroll">

              <table className="anggota-table">

                <thead>
                  <tr>
                    <th>No</th>
                    <th>Nama Anggota</th>
                    <th>NIM</th>
                    <th>Program Studi</th>
                    <th>Status</th>
                    <th>Tanggal Daftar</th>
                    <th>Aksi</th>
                  </tr>
                </thead>

                <tbody>

                  {filteredAnggota.length === 0 ? (

                    <tr>

                      <td colSpan={7}>

                        <div className="anggota-empty">

                          <Inbox size={44} />

                          <h3>
                            {anggota.length === 0
                              ? "Belum ada anggota"
                              : "Data tidak ditemukan"}
                          </h3>

                          <p>
                            {anggota.length === 0
                              ? "Data anggota akan muncul setelah ditambahkan."
                              : "Coba gunakan kata kunci atau filter lainnya."}
                          </p>

                        </div>

                      </td>

                    </tr>

                  ) : (

                    filteredAnggota.map((item, index) => (

                      <tr key={item.id}>

                        <td>{index + 1}</td>
                        <td>{item.nama}</td>
                        <td>{item.nim}</td>
                        <td>{item.prodi}</td>

                        <td>

                          <span
                            className={`anggota-status ${
                              item.status.toLowerCase()
                            }`}
                          >
                            {item.status}
                          </span>

                        </td>

                        <td>{item.tanggal}</td>

                        <td>

                          <div className="anggota-actions">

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
                              title="Edit anggota"
                              aria-label="Edit anggota"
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

            <div className="anggota-table-footer">
              Menampilkan {filteredAnggota.length} dari{" "}
              {anggota.length} anggota
            </div>

          </section>

        </>

      )}

      {/* HALAMAN VERIFIKASI KYC */}

      {tab === "kyc" && (

        <>

          <div className="kyc-summary">

            <div className="kyc-card pending">

              <ShieldCheck size={26} />

              <div>

                <p>Menunggu Verifikasi</p>

                <strong>
                  {pendingKYC.length}
                </strong>

              </div>

            </div>

            <div className="kyc-card approved">

              <CheckCircle size={26} />

              <div>

                <p>Disetujui</p>

                <strong>
                  {
                    anggota.filter(
                      (item) => item.status === "Aktif"
                    ).length
                  }
                </strong>

              </div>

            </div>

            <div className="kyc-card rejected">

              <XCircle size={26} />

              <div>

                <p>Ditolak</p>

                <strong>
                  {
                    anggota.filter(
                      (item) => item.status === "Ditolak"
                    ).length
                  }
                </strong>

              </div>

            </div>

          </div>

          <section className="anggota-table-card">

            <h2 className="kyc-title">
              Daftar Menunggu Verifikasi
            </h2>

            <div className="anggota-table-scroll">

              <table className="anggota-table">

                <thead>
                  <tr>
                    <th>No</th>
                    <th>Nama Anggota</th>
                    <th>NIM</th>
                    <th>Tanggal Pengajuan</th>
                    <th>Status</th>
                    <th>Aksi</th>
                  </tr>
                </thead>

                <tbody>

                  {pendingKYC.length === 0 ? (

                    <tr>

                      <td colSpan={6}>

                        <div className="anggota-empty">

                          <Inbox size={44} />

                          <h3>
                            Belum ada pengajuan verifikasi
                          </h3>

                          <p>
                            Pengajuan verifikasi anggota
                            akan muncul di sini.
                          </p>

                        </div>

                      </td>

                    </tr>

                  ) : (

                    pendingKYC.map((item, index) => (

                      <tr key={item.id}>

                        <td>{index + 1}</td>
                        <td>{item.nama}</td>
                        <td>{item.nim}</td>
                        <td>{item.tanggal}</td>

                        <td>

                          <span className="anggota-status menunggu">
                            Menunggu
                          </span>

                        </td>

                        <td>

                          <div className="kyc-actions">

                            <button
                              className="kyc-review"
                              onClick={() =>
                                openDetail(item)
                              }
                            >
                              Tinjau
                            </button>

                            <button
                              className="kyc-approve"
                              onClick={() =>
                                handleKYC(item.id, "Aktif")
                              }
                            >
                              Setujui
                            </button>

                            <button
                              className="kyc-reject"
                              onClick={() =>
                                handleKYC(item.id, "Ditolak")
                              }
                            >
                              Tolak
                            </button>

                          </div>

                        </td>

                      </tr>

                    ))

                  )}

                </tbody>

              </table>

            </div>

          </section>

        </>

      )}

      {/* MODAL TAMBAH DAN EDIT */}

      {(modal === "tambah" || modal === "edit") && (

        <div className="anggota-modal-overlay">

          <div className="anggota-modal">

            <div className="anggota-modal-header">

              <h2>
                {modal === "tambah"
                  ? "Tambah Anggota"
                  : "Edit Data Anggota"}
              </h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>

            </div>

            <form
              className="anggota-form"
              onSubmit={handleSave}
            >

              <label>Nama Lengkap</label>

              <input
                name="nama"
                value={form.nama}
                onChange={handleChange}
                placeholder="Masukkan nama lengkap"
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

              <label>Email</label>

              <input
                name="email"
                type="email"
                value={form.email}
                onChange={handleChange}
                placeholder="Masukkan email"
                required
              />

              <label>Program Studi</label>

              <input
                name="prodi"
                value={form.prodi}
                onChange={handleChange}
                placeholder="Masukkan program studi"
                required
              />

              <label>Nomor HP</label>

              <input
                name="telepon"
                type="tel"
                value={form.telepon}
                onChange={handleChange}
                placeholder="Masukkan nomor HP"
                required
              />

              {modal === "edit" && (

                <>

                  <label>Status Anggota</label>

                  <select
                    name="status"
                    value={form.status}
                    onChange={handleChange}
                  >
                    <option>Aktif</option>
                    <option>Menunggu</option>
                    <option>Ditolak</option>
                    <option>Nonaktif</option>
                  </select>

                </>

              )}

              <div className="anggota-modal-footer">

                <button
                  type="button"
                  className="anggota-cancel"
                  onClick={closeModal}
                >
                  Batal
                </button>

                <button
                  type="submit"
                  className="anggota-primary"
                >
                  Simpan
                </button>

              </div>

            </form>

          </div>

        </div>

      )}

      {/* MODAL DETAIL ANGGOTA */}

      {modal === "detail" && selected && (

        <div className="anggota-modal-overlay">

          <div className="anggota-modal">

            <div className="anggota-modal-header">

              <h2>Detail Anggota</h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>

            </div>

            <div className="anggota-detail-avatar">
              <Users size={38} />
            </div>

            <h3 className="anggota-detail-name">
              {selected.nama}
            </h3>

            <div className="anggota-detail-list">

              {[
                ["NIM", selected.nim],
                ["Email", selected.email],
                ["Program Studi", selected.prodi],
                ["Nomor HP", selected.telepon],
                ["Tanggal Daftar", selected.tanggal],
                ["Status", selected.status]
              ].map(([label, value]) => (

                <div key={label}>

                  <span>{label}</span>

                  <strong>{value}</strong>

                </div>

              ))}

            </div>

            <button
              className="anggota-primary detail-close"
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