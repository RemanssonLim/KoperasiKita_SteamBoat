import { useState } from "react";
import {
  Store,
  ShoppingBag,
  Package,
  ShieldCheck,
  ShoppingCart,
  Search,
  Plus,
  Inbox,
  Eye,
  Pencil,
  X
} from "lucide-react";

import { useKoperasi } from "../context/KoperasiContext";
import "./Marketplace.css";

/* FORMAT RUPIAH */

const rupiah = (value) =>
  new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0
  }).format(value);

/* FORM AWAL */

const initialProduk = {
  nama: "",
  lapakId: "",
  harga: "",
  stok: "",
  status: "Aktif"
};

const initialLapak = {
  anggotaId: "",
  nama: "",
  pemilik: "",
  nim: "",
  status: "Aktif"
};

const initialPesanan = {
  pembeliId: "",
  pembeli: "",
  nimPembeli: "",
  produkId: "",
  jumlah: "1"
};

/* KARTU RINGKASAN */

function MarketCard({ title, value, icon: Icon, color }) {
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

/* TABEL */

function MarketTable({ columns, children, empty, message }) {
  return (
    <div className="market-table-scroll">
      <table className="market-table">
        <thead>
          <tr>
            {columns.map((column) => (
              <th key={column}>{column}</th>
            ))}
          </tr>
        </thead>

        <tbody>
          {empty ? (
            <tr>
              <td colSpan={columns.length}>
                <div className="market-empty">
                  <Inbox size={44} strokeWidth={1.5} />
                  <h3>{message}</h3>
                  <p>
                    Data akan muncul di sini setelah tersedia.
                  </p>
                </div>
              </td>
            </tr>
          ) : children}
        </tbody>
      </table>
    </div>
  );
}

/* STATUS */

function Status({ value }) {
  return (
    <span className={`market-status ${value.toLowerCase()}`}>
      {value}
    </span>
  );
}

/* HALAMAN MARKETPLACE */

export default function Marketplace() {

  const [tab, setTab] = useState("Marketplace");
  const [subTab, setSubTab] = useState("Produk");
  const [search, setSearch] = useState("");
  const [filter, setFilter] = useState("Semua");

  /* DATA TERHUBUNG DENGAN CONTEXT */

  const {
    anggota,
    produk,
    setProduk,
    lapak,
    setLapak,
    pesanan,
    setPesanan,
    riwayat,
    setRiwayat,
    tambahRiwayat,
    tambahLog
  } = useKoperasi();

  const [modal, setModal] = useState(null);
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState({});

  /* ANGGOTA AKTIF */

  const anggotaAktif = anggota.filter(
    (item) => item.status === "Aktif"
  );

  /* RINGKASAN MARKETPLACE */

  const pesananProses = pesanan.filter(
    (item) => item.status === "Diproses"
  ).length;

  const pesananSelesai = pesanan.filter(
    (item) => item.status === "Selesai"
  ).length;

  const escrowAktif = pesanan.filter(
    (item) => item.escrow === "Ditahan"
  );

  const totalEscrow = escrowAktif.reduce(
    (total, item) => total + Number(item.total),
    0
  );

  const totalDiteruskan = pesanan
    .filter((item) => item.escrow === "Diteruskan")
    .reduce(
      (total, item) => total + Number(item.total),
      0
    );

  const totalRefund = pesanan
    .filter((item) => item.escrow === "Dikembalikan")
    .reduce(
      (total, item) => total + Number(item.total),
      0
    );

  /* NAVIGASI TAB */

  const changeTab = (value) => {
    setTab(value);
    setSearch("");
    setFilter("Semua");
  };

  const changeSubTab = (value) => {
    setSubTab(value);
    setSearch("");
    setFilter("Semua");
  };

  /* PENCARIAN DAN FILTER */

  const matchesSearch = (...values) =>
    values
      .join(" ")
      .toLowerCase()
      .includes(search.toLowerCase());

  const filteredProduk = produk.filter(
    (item) =>
      matchesSearch(item.nama, item.lapak) &&
      (filter === "Semua" || item.status === filter)
  );

  const filteredLapak = lapak.filter(
    (item) =>
      matchesSearch(
        item.nama,
        item.pemilik,
        item.nim
      ) &&
      (filter === "Semua" || item.status === filter)
  );

  const filteredPesanan = pesanan.filter(
    (item) =>
      matchesSearch(
        item.id,
        item.pembeli,
        item.nimPembeli,
        item.produk
      ) &&
      (
        filter === "Semua" ||
        (
          tab === "Escrow"
            ? item.escrow === filter
            : item.status === filter
        )
      )
  );

  /* CARI PEMILIK LAPAK */

  const cariPemilik = (item) => {
    if (!item) return null;

    return item.anggotaId
      ? anggota.find(
          (data) => data.id === item.anggotaId
        )
      : anggota.find(
          (data) => data.nim === item.nim
        );
  };

  /* CEK LAPAK YANG DAPAT BEROPERASI */

  const lapakDapatBeroperasi = (item) =>
    item?.status === "Aktif" &&
    cariPemilik(item)?.status === "Aktif";

  const lapakAktif = lapak.filter(
    lapakDapatBeroperasi
  );

  /* PRODUK TERSEDIA */

  const produkTersedia = produk.filter(
    (item) =>
      item.status === "Aktif" &&
      Number(item.stok) > 0 &&
      lapakAktif.some(
        (data) => data.id === item.lapakId
      )
  );

  /* TOTAL PESANAN OTOMATIS */

  const produkDipilih = produk.find(
    (item) => item.id === form.produkId
  );

  const jumlahDipilih = Number(form.jumlah || 0);

  const totalPesanan =
    produkDipilih &&
    Number.isSafeInteger(jumlahDipilih) &&
    jumlahDipilih > 0
      ? Number(produkDipilih.harga) * jumlahDipilih
      : 0;

  /* MODAL */

  const closeModal = () => {
    setModal(null);
    setSelected(null);
    setForm({});
  };

  const openTambahProduk = () => {
    if (lapakAktif.length === 0) {
      alert(
        "Tambahkan lapak aktif dengan pemilik " +
        "berstatus anggota aktif terlebih dahulu."
      );
      return;
    }

    setSelected(null);
    setForm({ ...initialProduk });
    setModal("produk");
  };

  const openTambahLapak = () => {
    if (anggotaAktif.length === 0) {
      alert(
        "Belum ada anggota aktif. " +
        "Setujui KYC anggota terlebih dahulu."
      );
      return;
    }

    setSelected(null);
    setForm({ ...initialLapak });
    setModal("lapak");
  };

  const openTambahPesanan = () => {
    if (anggotaAktif.length === 0) {
      alert("Belum ada anggota aktif.");
      return;
    }

    if (produkTersedia.length === 0) {
      alert("Belum ada produk aktif dengan stok tersedia.");
      return;
    }

    setSelected(null);
    setForm({ ...initialPesanan });
    setModal("pesanan");
  };

  const openEdit = (item, type) => {
    setSelected(item);

    if (type === "lapak") {
      const pemilik = cariPemilik(item);

      setForm({
        ...initialLapak,
        ...item,
        anggotaId: pemilik?.id || ""
      });
    } else {
      setForm({ ...item });
    }

    setModal(type);
  };

  const openDetail = (item) => {
    setSelected(item);
    setModal("detail");
  };

  const handleChange = (e) => {
    const { name, value } = e.target;

    setForm((prev) => ({
      ...prev,
      [name]: value
    }));
  };

  /* DROPDOWN PEMILIK LAPAK */

  const handlePemilikChange = (e) => {
    const dataAnggota = anggotaAktif.find(
      (item) => item.id === e.target.value
    );

    setForm((prev) => ({
      ...prev,
      anggotaId: dataAnggota?.id || "",
      pemilik: dataAnggota?.nama || "",
      nim: dataAnggota?.nim || ""
    }));
  };

  /* DROPDOWN PEMBELI */

  const handlePembeliChange = (e) => {
    const dataAnggota = anggotaAktif.find(
      (item) => item.id === e.target.value
    );

    setForm((prev) => ({
      ...prev,
      pembeliId: dataAnggota?.id || "",
      pembeli: dataAnggota?.nama || "",
      nimPembeli: dataAnggota?.nim || ""
    }));
  };

  /* SIMPAN PRODUK DAN AUDIT LOG */

  const saveProduk = (e) => {
    e.preventDefault();

    const harga = Number(form.harga);
    const stok = Number(form.stok);

    const selectedLapak = lapak.find(
      (item) => item.id === form.lapakId
    );

    if (
      !form.nama.trim() ||
      !selectedLapak ||
      !["Aktif", "Nonaktif"].includes(form.status) ||
      (
        form.status === "Aktif" &&
        !lapakDapatBeroperasi(selectedLapak)
      ) ||
      !Number.isSafeInteger(harga) ||
      harga <= 0 ||
      !Number.isSafeInteger(stok) ||
      stok < 0
    ) {
      alert("Pastikan seluruh data produk valid.");
      return;
    }

    const current = selected
      ? produk.find((item) => item.id === selected.id)
      : null;

    if (selected && !current) {
      alert("Data produk tidak ditemukan.");
      return;
    }

    const data = {
      ...form,
      nama: form.nama.trim(),
      lapak: selectedLapak.nama,
      harga,
      stok,
      id: current?.id || crypto.randomUUID()
    };

    setProduk((prev) =>
      current
        ? prev.map((item) =>
            item.id === current.id ? data : item
          )
        : [...prev, data]
    );

    tambahLog({
      modul: "Marketplace",

      aktivitas: current
        ? "Edit Produk"
        : "Tambah Produk",

      keterangan: current
        ? `Memperbarui produk ${current.nama}. ` +
          `Nama terbaru: ${data.nama}. ` +
          `Lapak: ${data.lapak}. ` +
          `Harga sebelumnya: ${rupiah(current.harga)}. ` +
          `Harga terbaru: ${rupiah(data.harga)}. ` +
          `Stok sebelumnya: ${current.stok}. ` +
          `Stok terbaru: ${data.stok}. ` +
          `Status: ${data.status}. ` +
          `Produk ID: ${data.id}.`

        : `Menambahkan produk ${data.nama} ` +
          `pada lapak ${data.lapak}. ` +
          `Harga: ${rupiah(data.harga)}. ` +
          `Stok: ${data.stok}. ` +
          `Status: ${data.status}. ` +
          `Produk ID: ${data.id}.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* SIMPAN LAPAK DAN AUDIT LOG */

  const saveLapak = (e) => {
    e.preventDefault();

    const current = selected
      ? lapak.find((item) => item.id === selected.id)
      : null;

    if (selected && !current) {
      alert("Data lapak tidak ditemukan.");
      return;
    }

    const dataAnggota = anggota.find(
      (item) => item.id === form.anggotaId
    );

    if (
      !form.nama.trim() ||
      !["Aktif", "Nonaktif"].includes(form.status)
    ) {
      alert("Lengkapi seluruh data lapak.");
      return;
    }

    /* VALIDASI PEMILIK AKTIF */

    if (
      (!current || form.status === "Aktif") &&
      (!dataAnggota || dataAnggota.status !== "Aktif")
    ) {
      alert("Pilih pemilik yang berstatus anggota aktif.");
      return;
    }

    const data = {
      id: current?.id || crypto.randomUUID(),

      anggotaId:
        dataAnggota?.id || current?.anggotaId || "",

      nama: form.nama.trim(),

      pemilik:
        dataAnggota?.nama || current?.pemilik || "",

      nim:
        dataAnggota?.nim || current?.nim || "",

      status: form.status
    };

    /* SIMPAN LAPAK */

    setLapak((prev) =>
      current
        ? prev.map((item) =>
            item.id === current.id ? data : item
          )
        : [...prev, data]
    );

    /* SINKRONISASI PRODUK DENGAN LAPAK */

    if (current) {
      setProduk((prev) =>
        prev.map((item) =>
          item.lapakId === current.id
            ? {
                ...item,
                lapak: data.nama,
                status:
                  data.status === "Nonaktif"
                    ? "Nonaktif"
                    : item.status
              }
            : item
        )
      );
    }

    /* AUDIT LOG LAPAK */

    tambahLog({
      modul: "Marketplace",

      aktivitas: current
        ? "Edit Lapak"
        : "Tambah Lapak",

      keterangan: current
        ? `Memperbarui lapak ${current.nama}. ` +
          `Nama terbaru: ${data.nama}. ` +
          `Pemilik: ${data.pemilik}. ` +
          `NIM: ${data.nim}. ` +
          `Status sebelumnya: ${current.status}. ` +
          `Status terbaru: ${data.status}. ` +
          `Lapak ID: ${data.id}.`

        : `Menambahkan lapak baru ${data.nama}. ` +
          `Pemilik: ${data.pemilik}. ` +
          `NIM: ${data.nim}. ` +
          `Status: ${data.status}. ` +
          `Lapak ID: ${data.id}.`,

      status: "Berhasil"
    });

    /* AUDIT LOG PERUBAHAN PEMILIK */

    if (
      current &&
      (
        current.nim !== data.nim ||
        (
          current.anggotaId &&
          current.anggotaId !== data.anggotaId
        )
      )
    ) {
      tambahLog({
        modul: "Marketplace",

        aktivitas: "Perubahan Pemilik Lapak",

        keterangan:
          `Pemilik lapak ${data.nama} berubah ` +
          `dari ${current.pemilik} ` +
          `menjadi ${data.pemilik}. ` +
          `Lapak ID: ${data.id}.`,

        status: "Berhasil"
      });
    }

    /* AUDIT LOG PERUBAHAN STATUS LAPAK */

    if (current && current.status !== data.status) {
      const affectedProduk = produk.filter(
        (item) =>
          item.lapakId === current.id &&
          item.status === "Aktif"
      ).length;

      tambahLog({
        modul: "Marketplace",

        aktivitas:
          data.status === "Aktif"
            ? "Aktifkan Lapak"
            : "Nonaktifkan Lapak",

        keterangan:
          `Status lapak ${data.nama} berubah ` +
          `dari ${current.status} menjadi ${data.status}. ` +
          (
            data.status === "Nonaktif"
              ? `${affectedProduk} produk ikut dinonaktifkan. `
              : "Produk dapat diaktifkan kembali secara manual. "
          ) +
          `Lapak ID: ${data.id}.`,

        status: "Berhasil"
      });
    }

    closeModal();
  };

  /* RIWAYAT PEMBAYARAN MARKETPLACE */

  const catatPembayaran = (order, status) => {
    const keterangan = `Marketplace ID: ${order.id}`;

    const sudahTercatat = riwayat.some(
      (item) => item.keterangan === keterangan
    );

    if (sudahTercatat) {
      setRiwayat((prev) =>
        prev.map((item) =>
          item.keterangan === keterangan
            ? {
                ...item,
                nama: order.pembeli,
                nim: order.nimPembeli || "-",
                jenis: "Pembayaran Produk",
                nominal: Number(order.total),
                status
              }
            : item
        )
      );
    } else {
      tambahRiwayat({
        nama: order.pembeli,
        nim: order.nimPembeli || "-",
        jenis: "Pembayaran Produk",
        nominal: Number(order.total),
        status,
        keterangan
      });
    }
  };

  /* RIWAYAT REFUND MARKETPLACE */

  const catatRefund = (order) => {
    const keterangan =
      `Refund Marketplace ID: ${order.id}`;

    const sudahTercatat = riwayat.some(
      (item) => item.keterangan === keterangan
    );

    if (sudahTercatat) return;

    tambahRiwayat({
      nama: order.pembeli,
      nim: order.nimPembeli || "-",
      jenis: "Refund Marketplace",
      nominal: Number(order.total),
      status: "Berhasil",
      keterangan
    });
  };

  /* SIMULASI PESANAN DAN AUDIT LOG */

  const savePesanan = (e) => {
    e.preventDefault();

    const dataPembeli = anggota.find(
      (item) =>
        item.id === form.pembeliId &&
        item.status === "Aktif"
    );

    if (!dataPembeli) {
      alert("Pilih pembeli yang berstatus anggota aktif.");
      return;
    }

    const itemProduk = produk.find(
      (item) => item.id === form.produkId
    );

    const jumlah = Number(form.jumlah);
    const harga = Number(itemProduk?.harga);

    const dataLapak = lapak.find(
      (item) => item.id === itemProduk?.lapakId
    );

    /* VALIDASI PESANAN */

    if (
      !itemProduk ||
      itemProduk.status !== "Aktif" ||
      !lapakDapatBeroperasi(dataLapak) ||
      !Number.isSafeInteger(jumlah) ||
      jumlah <= 0 ||
      !Number.isSafeInteger(harga) ||
      harga <= 0 ||
      !Number.isSafeInteger(Number(itemProduk.stok)) ||
      jumlah > Number(itemProduk.stok) ||
      !Number.isSafeInteger(harga * jumlah)
    ) {
      tambahLog({
        modul: "Marketplace",
        aktivitas: "Pembuatan Pesanan Gagal",

        keterangan:
          "Pembuatan pesanan demo gagal karena " +
          "data tidak valid, produk atau lapak tidak aktif, " +
          "atau stok tidak mencukupi.",

        status: "Gagal"
      });

      alert(
        "Data pesanan tidak valid atau stok tidak cukup."
      );

      return;
    }

    const stokSebelum = Number(itemProduk.stok);
    const stokSesudah = stokSebelum - jumlah;

    /* BUAT DATA PESANAN */

    const data = {
      id: "KP-" + crypto.randomUUID()
        .slice(0, 8)
        .toUpperCase(),

      pembeliId: dataPembeli.id,
      pembeli: dataPembeli.nama,
      nimPembeli: dataPembeli.nim,

      produkId: itemProduk.id,
      produk: itemProduk.nama,
      lapak: itemProduk.lapak,

      jumlah,
      total: harga * jumlah,
      tanggal: new Date().toLocaleString("id-ID"),

      status: "Diproses",
      escrow: "Ditahan"
    };

    /* SIMPAN PESANAN */

    setPesanan((prev) => [
      data,
      ...prev
    ]);

    /* KURANGI STOK PRODUK */

    setProduk((prev) =>
      prev.map((item) =>
        item.id === itemProduk.id
          ? {
              ...item,
              stok: Number(item.stok) - jumlah
            }
          : item
      )
    );

    /* RIWAYAT TRANSAKSI */

    catatPembayaran(data, "Diproses");

    /* AUDIT LOG PESANAN */

    tambahLog({
      modul: "Marketplace",
      aktivitas: "Buat Pesanan",

      keterangan:
        `Membuat pesanan demo ${data.id} ` +
        `untuk pembeli ${data.pembeli} ` +
        `(NIM: ${data.nimPembeli}). ` +
        `Produk: ${data.produk}. ` +
        `Lapak: ${data.lapak}. ` +
        `Jumlah: ${data.jumlah}. ` +
        `Total: ${rupiah(data.total)}. ` +
        `Stok sebelumnya: ${stokSebelum}. ` +
        `Stok terbaru: ${stokSesudah}.`,

      status: "Berhasil"
    });

    /* AUDIT LOG PENAHANAN DANA */

    tambahLog({
      modul: "Escrow",
      aktivitas: "Penahanan Dana Escrow",

      keterangan:
        `Menahan dana simulasi sebesar ` +
        `${rupiah(data.total)} ` +
        `untuk pesanan ${data.id}. ` +
        `Pembeli: ${data.pembeli}. ` +
        `NIM: ${data.nimPembeli}. ` +
        `Lapak: ${data.lapak}. ` +
        `Status escrow: Ditahan.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* SELESAIKAN PESANAN DEMO */

  const completeOrder = (item) => {
    const current = pesanan.find(
      (data) => data.id === item.id
    );

    if (
      !current ||
      current.status !== "Diproses" ||
      current.escrow !== "Ditahan"
    ) {
      return;
    }

    if (!window.confirm(
      "Selesaikan pesanan demo dan ubah status escrow?"
    )) {
      return;
    }

    setPesanan((prev) =>
      prev.map((data) =>
        data.id === current.id &&
        data.status === "Diproses" &&
        data.escrow === "Ditahan"
          ? {
              ...data,
              status: "Selesai",
              escrow: "Diteruskan"
            }
          : data
      )
    );

    catatPembayaran(current, "Berhasil");

    /* AUDIT LOG PENYELESAIAN PESANAN */

    tambahLog({
      modul: "Marketplace",
      aktivitas: "Selesaikan Pesanan",

      keterangan:
        `Menyelesaikan pesanan demo ${current.id}. ` +
        `Pembeli: ${current.pembeli}. ` +
        `NIM: ${current.nimPembeli || "-"}. ` +
        `Produk: ${current.produk}. ` +
        `Lapak: ${current.lapak}. ` +
        `Total: ${rupiah(current.total)}. ` +
        `Status berubah dari Diproses menjadi Selesai.`,

      status: "Berhasil"
    });

    /* AUDIT LOG PENERUSAN DANA */

    tambahLog({
      modul: "Escrow",
      aktivitas: "Penerusan Dana Escrow",

      keterangan:
        `Meneruskan dana simulasi sebesar ` +
        `${rupiah(current.total)} ` +
        `kepada lapak ${current.lapak}. ` +
        `ID Pesanan: ${current.id}. ` +
        `Status escrow berubah dari Ditahan ` +
        `menjadi Diteruskan.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* PEMBATALAN DAN REFUND DEMO */

  const cancelOrder = (item) => {
    const current = pesanan.find(
      (data) => data.id === item.id
    );

    if (
      !current ||
      current.status !== "Diproses" ||
      current.escrow !== "Ditahan"
    ) {
      return;
    }

    if (!window.confirm(
      "Batalkan pesanan demo dan kembalikan stok?"
    )) {
      return;
    }

    const itemProduk = produk.find(
      (data) => data.id === current.produkId
    );

    if (!itemProduk) {
      tambahLog({
        modul: "Marketplace",
        aktivitas: "Pembatalan Pesanan Gagal",

        keterangan:
          `Pesanan ${current.id} tidak dapat dibatalkan ` +
          `karena data produk tidak ditemukan.`,

        status: "Gagal"
      });

      alert("Data produk tidak ditemukan.");
      return;
    }

    const stokSebelum = Number(itemProduk.stok);

    const stokSesudah =
      stokSebelum + Number(current.jumlah);

    if (
      !Number.isSafeInteger(stokSesudah) ||
      stokSesudah < 0 ||
      !Number.isSafeInteger(Number(current.jumlah)) ||
      Number(current.jumlah) <= 0
    ) {
      alert("Data stok atau jumlah pesanan tidak valid.");
      return;
    }

    /* UPDATE STATUS PESANAN */

    setPesanan((prev) =>
      prev.map((data) =>
        data.id === current.id &&
        data.status === "Diproses" &&
        data.escrow === "Ditahan"
          ? {
              ...data,
              status: "Dibatalkan",
              escrow: "Dikembalikan"
            }
          : data
      )
    );

    /* KEMBALIKAN STOK */

    setProduk((prev) =>
      prev.map((data) =>
        data.id === current.produkId
          ? {
              ...data,
              stok:
                Number(data.stok) +
                Number(current.jumlah)
            }
          : data
      )
    );

    catatPembayaran(current, "Ditolak");
    catatRefund(current);

    /* AUDIT LOG PEMBATALAN */

    tambahLog({
      modul: "Marketplace",
      aktivitas: "Batalkan Pesanan",

      keterangan:
        `Membatalkan pesanan demo ${current.id}. ` +
        `Pembeli: ${current.pembeli}. ` +
        `Produk: ${current.produk}. ` +
        `Jumlah dikembalikan: ${current.jumlah}. ` +
        `Stok sebelumnya: ${stokSebelum}. ` +
        `Stok terbaru: ${stokSesudah}. ` +
        `Status pesanan: Dibatalkan.`,

      status: "Berhasil"
    });

    /* AUDIT LOG REFUND */

    tambahLog({
      modul: "Escrow",
      aktivitas: "Refund Marketplace",

      keterangan:
        `Mengembalikan dana simulasi sebesar ` +
        `${rupiah(current.total)} ` +
        `kepada pembeli ${current.pembeli}. ` +
        `NIM: ${current.nimPembeli || "-"}. ` +
        `ID Pesanan: ${current.id}. ` +
        `Status escrow berubah dari Ditahan ` +
        `menjadi Dikembalikan.`,

      status: "Berhasil"
    });

    closeModal();
  };

  /* STATUS PRODUK DAN AUDIT LOG */

  const toggleProduk = (item) => {
    const current = produk.find(
      (data) => data.id === item.id
    );

    if (!current) return;

    const owner = lapak.find(
      (data) => data.id === current.lapakId
    );

    if (
      current.status === "Nonaktif" &&
      !lapakDapatBeroperasi(owner)
    ) {
      tambahLog({
        modul: "Marketplace",
        aktivitas: "Aktivasi Produk Gagal",

        keterangan:
          `Produk ${current.nama} tidak dapat ` +
          `diaktifkan karena lapak atau pemiliknya ` +
          `tidak aktif. Produk ID: ${current.id}.`,

        status: "Gagal"
      });

      alert(
        "Pastikan lapak dan anggota pemiliknya aktif."
      );

      return;
    }

    const statusBaru =
      current.status === "Aktif"
        ? "Nonaktif"
        : "Aktif";

    setProduk((prev) =>
      prev.map((data) =>
        data.id === current.id
          ? {
              ...data,
              status: statusBaru
            }
          : data
      )
    );

    tambahLog({
      modul: "Marketplace",

      aktivitas:
        statusBaru === "Aktif"
          ? "Aktifkan Produk"
          : "Nonaktifkan Produk",

      keterangan:
        `Status produk ${current.nama} ` +
        `pada lapak ${current.lapak} berubah ` +
        `dari ${current.status} menjadi ${statusBaru}. ` +
        `Produk ID: ${current.id}.`,

      status: "Berhasil"
    });
  };

  /* TAMPILAN WEBSITE */

  return (
    <div className="market-page">

      <div className="dashboard-heading">
        <h1>Marketplace &amp; Escrow</h1>

        <p>
          Kelola produk, lapak, pesanan, dan transaksi
          marketplace koperasi.
        </p>
      </div>

      {/* RINGKASAN */}

      <div className="summary-grid">
        <MarketCard
          title="Total Lapak"
          value={lapak.length}
          icon={Store}
          color="green"
        />

        <MarketCard
          title="Total Produk"
          value={produk.length}
          icon={ShoppingBag}
          color="purple"
        />

        <MarketCard
          title="Pesanan Diproses"
          value={pesananProses}
          icon={Package}
          color="green"
        />

        <MarketCard
          title="Pesanan Selesai"
          value={pesananSelesai}
          icon={ShoppingCart}
          color="purple"
        />
      </div>

      {/* TAB UTAMA */}

      <div className="market-tabs">
        {[
          ["Marketplace", Store],
          ["Produk & Lapak", ShoppingBag],
          ["Pesanan", Package],
          ["Escrow", ShieldCheck]
        ].map(([name, Icon]) => (
          <button
            key={name}
            className={tab === name ? "active" : ""}
            onClick={() => changeTab(name)}
          >
            <Icon size={18} />
            {name}
          </button>
        ))}
      </div>

      {/* TAB MARKETPLACE */}

      {tab === "Marketplace" && (
        <>
          <section className="market-table-card">

            <div className="market-heading">
              <ShoppingBag size={23} />
              <h2>Produk Terbaru</h2>

              <button
                className="market-link"
                onClick={() => {
                  changeTab("Produk & Lapak");
                  changeSubTab("Produk");
                }}
              >
                Lihat Semua →
              </button>
            </div>

            <MarketTable
              columns={[
                "No",
                "Nama Produk",
                "Lapak",
                "Harga",
                "Stok",
                "Status"
              ]}
              empty={produk.length === 0}
              message="Belum ada produk"
            >
              {produk
                .slice(-5)
                .reverse()
                .map((item, i) => (
                  <tr key={item.id}>
                    <td>{i + 1}</td>
                    <td>{item.nama}</td>
                    <td>{item.lapak}</td>
                    <td>{rupiah(item.harga)}</td>
                    <td>{item.stok}</td>
                    <td>
                      <Status value={item.status} />
                    </td>
                  </tr>
                ))}
            </MarketTable>

          </section>

          <section className="market-table-card">

            <div className="market-heading">
              <Package size={23} />
              <h2>Pesanan Terbaru</h2>

              <button
                className="market-link"
                onClick={() => changeTab("Pesanan")}
              >
                Lihat Semua →
              </button>
            </div>

            <MarketTable
              columns={[
                "No",
                "ID Pesanan",
                "Pembeli",
                "Produk",
                "Total",
                "Status"
              ]}
              empty={pesanan.length === 0}
              message="Belum ada pesanan"
            >
              {pesanan.slice(0, 5).map((item, i) => (
                <tr key={item.id}>
                  <td>{i + 1}</td>
                  <td>{item.id}</td>
                  <td>{item.pembeli}</td>
                  <td>{item.produk}</td>
                  <td>{rupiah(item.total)}</td>
                  <td>
                    <Status value={item.status} />
                  </td>
                </tr>
              ))}
            </MarketTable>

          </section>
        </>
      )}

      {/* TAB PRODUK DAN LAPAK */}

      {tab === "Produk & Lapak" && (
        <>
          <div className="market-subtabs">

            <button
              className={
                subTab === "Produk" ? "active" : ""
              }
              onClick={() => changeSubTab("Produk")}
            >
              Produk ({produk.length})
            </button>

            <button
              className={
                subTab === "Lapak" ? "active" : ""
              }
              onClick={() => changeSubTab("Lapak")}
            >
              Lapak ({lapak.length})
            </button>

          </div>

          <div className="market-toolbar">

            <div className="market-search">
              <Search size={19} />

              <input
                placeholder={
                  subTab === "Produk"
                    ? "Cari nama produk..."
                    : "Cari nama lapak atau pemilik..."
                }
                value={search}
                onChange={(e) =>
                  setSearch(e.target.value)
                }
              />
            </div>

            <select
              className="market-filter"
              value={filter}
              onChange={(e) =>
                setFilter(e.target.value)
              }
            >
              <option value="Semua">
                Semua Status
              </option>
              <option>Aktif</option>
              <option>Nonaktif</option>
            </select>

            <button
              className="market-primary"
              onClick={
                subTab === "Produk"
                  ? openTambahProduk
                  : openTambahLapak
              }
            >
              <Plus size={19} />
              Tambah {subTab}
            </button>

          </div>

          <section className="market-table-card">

            <div className="market-heading">
              <Store size={23} />
              <h2>Daftar {subTab}</h2>
            </div>

            {subTab === "Produk" ? (

              <MarketTable
                columns={[
                  "No",
                  "Nama Produk",
                  "Lapak",
                  "Harga",
                  "Stok",
                  "Status",
                  "Aksi"
                ]}
                empty={filteredProduk.length === 0}
                message={
                  produk.length === 0
                    ? "Belum ada produk"
                    : "Produk tidak ditemukan"
                }
              >
                {filteredProduk.map((item, i) => (
                  <tr key={item.id}>

                    <td>{i + 1}</td>
                    <td>{item.nama}</td>
                    <td>{item.lapak}</td>
                    <td>{rupiah(item.harga)}</td>
                    <td>{item.stok}</td>

                    <td>
                      <Status value={item.status} />
                    </td>

                    <td>
                      <div className="market-actions">

                        <button
                          className="market-outline"
                          onClick={() =>
                            openEdit(item, "produk")
                          }
                          aria-label="Edit produk"
                        >
                          <Pencil size={16} />
                        </button>

                        <button
                          className="market-outline"
                          onClick={() =>
                            toggleProduk(item)
                          }
                        >
                          {item.status === "Aktif"
                            ? "Nonaktifkan"
                            : "Aktifkan"}
                        </button>

                      </div>
                    </td>
                  </tr>
                ))}
              </MarketTable>

            ) : (

              <MarketTable
                columns={[
                  "No",
                  "Nama Lapak",
                  "Pemilik",
                  "NIM",
                  "Total Produk",
                  "Status",
                  "Aksi"
                ]}
                empty={filteredLapak.length === 0}
                message={
                  lapak.length === 0
                    ? "Belum ada lapak"
                    : "Lapak tidak ditemukan"
                }
              >
                {filteredLapak.map((item, i) => (
                  <tr key={item.id}>

                    <td>{i + 1}</td>
                    <td>{item.nama}</td>
                    <td>{item.pemilik}</td>
                    <td>{item.nim}</td>

                    <td>
                      {
                        produk.filter(
                          (p) => p.lapakId === item.id
                        ).length
                      }
                    </td>

                    <td>
                      <Status value={item.status} />
                    </td>

                    <td>
                      <button
                        className="market-outline"
                        onClick={() =>
                          openEdit(item, "lapak")
                        }
                      >
                        <Pencil size={16} />
                        Edit
                      </button>
                    </td>

                  </tr>
                ))}
              </MarketTable>

            )}

          </section>
        </>
      )}

      {/* TAB PESANAN DAN ESCROW */}

      {(tab === "Pesanan" || tab === "Escrow") && (
        <>
          {tab === "Escrow" && (
            <div className="market-escrow-grid">

              <MarketCard
                title="Dana Ditahan"
                value={rupiah(totalEscrow)}
                icon={ShieldCheck}
                color="purple"
              />

              <MarketCard
                title="Dana Diteruskan"
                value={rupiah(totalDiteruskan)}
                icon={Store}
                color="green"
              />

              <MarketCard
                title="Dana Dikembalikan"
                value={rupiah(totalRefund)}
                icon={ShoppingCart}
                color="purple"
              />

            </div>
          )}

          <div className="market-toolbar">

            <div className="market-search">
              <Search size={19} />

              <input
                placeholder="Cari pesanan, pembeli, atau NIM..."
                value={search}
                onChange={(e) =>
                  setSearch(e.target.value)
                }
              />
            </div>

            <select
              className="market-filter"
              value={filter}
              onChange={(e) =>
                setFilter(e.target.value)
              }
            >
              <option value="Semua">
                Semua Status
              </option>

              {(
                tab === "Escrow"
                  ? [
                      "Ditahan",
                      "Diteruskan",
                      "Dikembalikan"
                    ]
                  : [
                      "Diproses",
                      "Selesai",
                      "Dibatalkan"
                    ]
              ).map((status) => (
                <option key={status}>
                  {status}
                </option>
              ))}
            </select>

            {tab === "Pesanan" && (
              <button
                className="market-primary"
                onClick={openTambahPesanan}
              >
                <Plus size={19} />
                Simulasi Pesanan
              </button>
            )}

          </div>

          <section className="market-table-card">

            <div className="market-heading">
              {tab === "Escrow"
                ? <ShieldCheck size={23} />
                : <Package size={23} />}

              <h2>
                {tab === "Escrow"
                  ? "Daftar Dana Escrow"
                  : "Daftar Pesanan"}
              </h2>
            </div>

            <MarketTable
              columns={[
                "No",
                "ID Pesanan",
                "Pembeli",
                "Produk",
                "Total",
                "Status",
                "Aksi"
              ]}
              empty={filteredPesanan.length === 0}
              message={
                pesanan.length === 0
                  ? "Belum ada transaksi"
                  : "Data tidak ditemukan"
              }
            >
              {filteredPesanan.map((item, i) => (
                <tr key={item.id}>

                  <td>{i + 1}</td>
                  <td>{item.id}</td>
                  <td>{item.pembeli}</td>
                  <td>{item.produk}</td>
                  <td>{rupiah(item.total)}</td>

                  <td>
                    <Status
                      value={
                        tab === "Escrow"
                          ? item.escrow
                          : item.status
                      }
                    />
                  </td>

                  <td>
                    <button
                      className="market-outline"
                      onClick={() =>
                        openDetail(item)
                      }
                    >
                      <Eye size={17} />
                      Detail
                    </button>
                  </td>

                </tr>
              ))}
            </MarketTable>

          </section>
        </>
      )}

      {/* MODAL PRODUK */}

      {modal === "produk" && (
        <div className="market-overlay">
          <div className="market-modal">

            <div className="market-modal-header">
              <h2>
                {selected
                  ? "Edit Produk"
                  : "Tambah Produk"}
              </h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>
            </div>

            <form
              className="market-form"
              onSubmit={saveProduk}
            >
              <label>Nama Produk</label>

              <input
                name="nama"
                value={form.nama}
                onChange={handleChange}
                required
              />

              <label>Lapak Penjual</label>

              <select
                name="lapakId"
                value={form.lapakId}
                onChange={handleChange}
                required
              >
                <option value="">
                  Pilih lapak
                </option>

                {lapak
                  .filter(
                    (item) =>
                      lapakDapatBeroperasi(item) ||
                      item.id === selected?.lapakId
                  )
                  .map((item) => (
                    <option
                      key={item.id}
                      value={item.id}
                    >
                      {item.nama}
                      {!lapakDapatBeroperasi(item)
                        ? " (Tidak tersedia)"
                        : ""}
                    </option>
                  ))}
              </select>

              <label>Harga (Rp)</label>

              <input
                type="number"
                name="harga"
                min="1"
                step="1"
                value={form.harga}
                onChange={handleChange}
                required
              />

              <label>Stok Produk</label>

              <input
                type="number"
                name="stok"
                min="0"
                step="1"
                value={form.stok}
                onChange={handleChange}
                required
              />

              <label>Status</label>

              <select
                name="status"
                value={form.status}
                onChange={handleChange}
              >
                <option>Aktif</option>
                <option>Nonaktif</option>
              </select>

              <div className="market-modal-footer">
                <button
                  type="button"
                  className="market-cancel"
                  onClick={closeModal}
                >
                  Batal
                </button>

                <button
                  className="market-primary"
                  type="submit"
                >
                  Simpan
                </button>
              </div>

            </form>
          </div>
        </div>
      )}

      {/* MODAL LAPAK */}

      {modal === "lapak" && (
        <div className="market-overlay">
          <div className="market-modal">

            <div className="market-modal-header">
              <h2>
                {selected
                  ? "Edit Lapak"
                  : "Tambah Lapak"}
              </h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>
            </div>

            <form
              className="market-form"
              onSubmit={saveLapak}
            >
              <label>Nama Lapak</label>

              <input
                name="nama"
                value={form.nama}
                onChange={handleChange}
                required
              />

              {/* DROPDOWN PEMILIK */}

              <label>Pilih Pemilik Lapak</label>

              <select
                name="anggotaId"
                value={form.anggotaId || ""}
                onChange={handlePemilikChange}
                required={
                  !selected || form.status === "Aktif"
                }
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

                {selected &&
                  cariPemilik(selected) &&
                  cariPemilik(selected).status !== "Aktif" && (
                    <option value={cariPemilik(selected).id}>
                      {cariPemilik(selected).nama}
                      {" (Nonaktif)"}
                    </option>
                  )}

              </select>

              {/* NAMA PEMILIK OTOMATIS */}

              <label>Nama Pemilik</label>

              <input
                name="pemilik"
                value={form.pemilik || ""}
                placeholder="Nama pemilik otomatis terisi"
                readOnly
              />

              {/* NIM PEMILIK OTOMATIS */}

              <label>NIM Pemilik (Otomatis)</label>

              <input
                name="nim"
                value={form.nim || ""}
                placeholder="NIM otomatis terisi"
                readOnly
              />

              <label>Status Lapak</label>

              <select
                name="status"
                value={form.status}
                onChange={handleChange}
              >
                <option>Aktif</option>
                <option>Nonaktif</option>
              </select>

              <div className="market-modal-footer">
                <button
                  type="button"
                  className="market-cancel"
                  onClick={closeModal}
                >
                  Batal
                </button>

                <button
                  type="submit"
                  className="market-primary"
                >
                  Simpan
                </button>
              </div>

            </form>
          </div>
        </div>
      )}

      {/* MODAL SIMULASI PESANAN */}

      {modal === "pesanan" && (
        <div className="market-overlay">
          <div className="market-modal">

            <div className="market-modal-header">
              <h2>Simulasi Pesanan</h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>
            </div>

            <p className="market-demo-note">
              Gunakan data fiktif. Tidak ada pembayaran
              atau penahanan uang nyata.
            </p>

            <form
              className="market-form"
              onSubmit={savePesanan}
            >

              {/* DROPDOWN PEMBELI */}

              <label>Pilih Pembeli</label>

              <select
                name="pembeliId"
                value={form.pembeliId}
                onChange={handlePembeliChange}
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

              {/* NIM PEMBELI OTOMATIS */}

              <label>NIM Pembeli (Otomatis)</label>

              <input
                name="nimPembeli"
                value={form.nimPembeli}
                placeholder="NIM otomatis terisi"
                readOnly
              />

              <label>Pilih Produk</label>

              <select
                name="produkId"
                value={form.produkId}
                onChange={handleChange}
                required
              >
                <option value="">
                  Pilih produk
                </option>

                {produkTersedia.map((item) => (
                  <option
                    key={item.id}
                    value={item.id}
                  >
                    {item.nama} - {rupiah(item.harga)}
                  </option>
                ))}
              </select>

              {/* STOK TERSEDIA */}

              <label>Stok Tersedia</label>

              <input
                value={produkDipilih?.stok ?? 0}
                readOnly
              />

              <label>Jumlah Pembelian</label>

              <input
                type="number"
                name="jumlah"
                min="1"
                max={produkDipilih?.stok || undefined}
                step="1"
                value={form.jumlah}
                onChange={handleChange}
                required
              />

              {/* TOTAL OTOMATIS */}

              <label>Total Pembayaran Demo</label>

              <input
                value={rupiah(totalPesanan)}
                readOnly
                style={{
                  backgroundColor: "#E5F4EE",
                  color: "#006B53",
                  fontWeight: 600
                }}
              />

              <div className="market-modal-footer">

                <button
                  type="button"
                  className="market-cancel"
                  onClick={closeModal}
                >
                  Batal
                </button>

                <button
                  type="submit"
                  className="market-primary"
                >
                  Buat Pesanan
                </button>

              </div>

            </form>
          </div>
        </div>
      )}

      {/* MODAL DETAIL PESANAN */}

      {modal === "detail" && selected && (
        <div className="market-overlay">
          <div className="market-modal">

            <div className="market-modal-header">
              <h2>Detail Pesanan</h2>

              <button
                onClick={closeModal}
                aria-label="Tutup"
              >
                <X size={23} />
              </button>
            </div>

            <div className="market-detail-icon">
              <Package size={36} />
            </div>

            <h2 className="market-detail-value">
              {rupiah(selected.total)}
            </h2>

            <div className="market-detail-list">
              {[
                ["ID Pesanan", selected.id],
                ["Pembeli", selected.pembeli],
                ["NIM Pembeli", selected.nimPembeli || "-"],
                ["Produk", selected.produk],
                ["Lapak Penjual", selected.lapak],
                ["Jumlah", selected.jumlah],
                ["Tanggal", selected.tanggal],
                ["Status Pesanan", selected.status],
                ["Status Escrow", selected.escrow]
              ].map(([label, value]) => (
                <div key={label}>
                  <span>{label}</span>
                  <strong>{value}</strong>
                </div>
              ))}
            </div>

            <div className="market-modal-footer">

              {selected.status === "Diproses" ? (
                <>
                  <button
                    className="market-danger"
                    onClick={() =>
                      cancelOrder(selected)
                    }
                  >
                    Batalkan
                  </button>

                  <button
                    className="market-success"
                    onClick={() =>
                      completeOrder(selected)
                    }
                  >
                    Selesaikan Pesanan
                  </button>
                </>
              ) : (
                <button
                  className="market-primary"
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