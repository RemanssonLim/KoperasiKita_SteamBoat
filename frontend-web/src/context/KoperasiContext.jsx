import {
  createContext,
  useContext,
  useState,
  useEffect
} from "react";

/* CONTEXT UTAMA */

const KoperasiContext = createContext(null);

/* PREFIX PENYIMPANAN */

const STORAGE_PREFIX = "koperasikita_demo_";

/* DATA AWAL PROFIL ADMIN */

const initialProfile = {
  nama: "Admin Koperasi",
  email: "admin@koperasikita.id",
  telepon: "",
  role: "Ketua Koperasi",
  status: "Aktif"
};

/* DATA AWAL PENGATURAN SISTEM */

const initialSystem = {
  namaKoperasi: "KoperasiKita",
  institusi: "",
  email: "",
  telepon: "",
  alamat: "",
  simpananPokok: "",
  simpananWajib: ""
};

/* CUSTOM HOOK LOCAL STORAGE */

function useLocalStorage(key, initialValue) {

  const storageKey = STORAGE_PREFIX + key;

  const [value, setValue] = useState(() => {

    try {

      const savedData = localStorage.getItem(storageKey);

      if (savedData === null) {
        return initialValue;
      }

      const parsedData = JSON.parse(savedData);

      if (Array.isArray(initialValue)) {
        return Array.isArray(parsedData)
          ? parsedData
          : initialValue;
      }

      if (
        initialValue !== null &&
        typeof initialValue === "object"
      ) {
        return parsedData &&
          typeof parsedData === "object" &&
          !Array.isArray(parsedData)
          ? { ...initialValue, ...parsedData }
          : initialValue;
      }

      return parsedData;

    } catch (error) {

      console.error(
        "Gagal membaca localStorage:",
        storageKey,
        error
      );

      return initialValue;

    }

  });

  useEffect(() => {

    try {

      localStorage.setItem(
        storageKey,
        JSON.stringify(value)
      );

    } catch (error) {

      console.error(
        "Gagal menyimpan localStorage:",
        storageKey,
        error
      );

    }

  }, [storageKey, value]);

  return [value, setValue];
}

/* PROVIDER DATA */

export function KoperasiProvider({ children }) {

  /* DATA ANGGOTA */

  const [anggota, setAnggota] =
    useLocalStorage("anggota", []);

  /* DATA SIMPANAN */

  const [simpanan, setSimpanan] =
    useLocalStorage("simpanan", []);

  /* DATA KOPERASIPAY */

  const [transaksiPay, setTransaksiPay] =
    useLocalStorage("transaksiPay", []);

  /* DATA PINJAMAN */

  const [pinjaman, setPinjaman] =
    useLocalStorage("pinjaman", []);

  /* DATA MARKETPLACE */

  const [produk, setProduk] =
    useLocalStorage("produk", []);

  const [lapak, setLapak] =
    useLocalStorage("lapak", []);

  const [pesanan, setPesanan] =
    useLocalStorage("pesanan", []);

  /* RIWAYAT TRANSAKSI */

  const [riwayat, setRiwayat] =
    useLocalStorage("riwayat", []);

  /* AUDIT LOG */

  const [logs, setLogs] =
    useLocalStorage("logs", []);

  /* PROFIL ADMIN */

  const [profile, setProfile] =
    useLocalStorage("profile", initialProfile);

  /* MANAJEMEN ADMIN */

  const [adminTambahan, setAdminTambahan] =
    useLocalStorage("admins", []);

  /* SINKRONISASI ADMIN UTAMA DENGAN PROFIL */

  const adminUtama = {
    ...profile,
    id: "admin-001"
  };

  const admins = [
    adminUtama,

    ...adminTambahan.filter(
      (item) => item.id !== "admin-001"
    )
  ];

  /* UPDATE DAFTAR ADMIN */

  const setAdmins = (nextValue) => {

    setAdminTambahan((prev) => {

      const daftarAdmin = [
        {
          ...profile,
          id: "admin-001"
        },

        ...prev.filter(
          (item) => item.id !== "admin-001"
        )
      ];

      const updatedAdmins =
        typeof nextValue === "function"
          ? nextValue(daftarAdmin)
          : nextValue;

      if (!Array.isArray(updatedAdmins)) {
        return prev;
      }

      return updatedAdmins.filter(
        (item) =>
          item &&
          item.id &&
          item.id !== "admin-001"
      );

    });

  };

  /* PENGATURAN SISTEM */

  const [system, setSystem] =
    useLocalStorage("system", initialSystem);

  /* TOTAL ANGGOTA */

  const totalAnggota = anggota.length;

  const anggotaAktif = anggota.filter(
    (item) => item.status === "Aktif"
  ).length;

  const pendingKYC = anggota.filter(
    (item) => item.status === "Menunggu"
  ).length;

  /* TOTAL SIMPANAN */

  const totalSimpanan = simpanan.reduce(
    (total, item) =>
      total + Number(item.nominal || 0),
    0
  );

  /* TOTAL KOPERASIPAY */

  const totalTopUp = transaksiPay
    .filter(
      (item) =>
        item.jenis === "Top Up" &&
        item.status === "Berhasil"
    )
    .reduce(
      (total, item) =>
        total + Number(item.nominal || 0),
      0
    );

  const totalTarik = transaksiPay
    .filter(
      (item) =>
        item.jenis === "Tarik Saldo" &&
        item.status === "Berhasil"
    )
    .reduce(
      (total, item) =>
        total + Number(item.nominal || 0),
      0
    );

  const saldoKoperasiPay =
    totalTopUp - totalTarik;

  const pendingPay = transaksiPay.filter(
    (item) => item.status === "Menunggu"
  ).length;

  /* TOTAL PINJAMAN */

  const pinjamanAktif = pinjaman.filter(
    (item) => item.status === "Aktif"
  ).length;

  const pendingPinjaman = pinjaman.filter(
    (item) => item.status === "Menunggu"
  ).length;

  /* TOTAL MARKETPLACE */

  const totalProduk = produk.length;

  const totalLapak = lapak.length;

  const totalEscrow = pesanan
    .filter(
      (item) => item.escrow === "Ditahan"
    )
    .reduce(
      (total, item) =>
        total + Number(item.total || 0),
      0
    );

  /* TOTAL ADMIN */

  const totalAdmin = admins.length;

  const totalAdminAktif = admins.filter(
    (item) => item.status === "Aktif"
  ).length;

  const totalAdminNonaktif = admins.filter(
    (item) => item.status === "Nonaktif"
  ).length;

  /* TOTAL MENUNGGU PERSETUJUAN */

  const totalPending =
    pendingKYC +
    pendingPay +
    pendingPinjaman;

  /* TAMBAH AUDIT LOG */

  const tambahLog = ({
    modul,
    aktivitas,
    keterangan = "",
    status = "Berhasil"
  }) => {

    const data = {

      id: "LOG-" + crypto.randomUUID()
        .slice(0, 8)
        .toUpperCase(),

      admin: profile.nama,
      role: profile.role,

      waktu: new Date().toISOString(),

      modul,
      aktivitas,
      keterangan,
      status
    };

    setLogs((prev) => [
      data,
      ...prev
    ]);

  };

  /* TAMBAH RIWAYAT TRANSAKSI */

  const tambahRiwayat = ({
    nama,
    nim,
    jenis,
    nominal,
    tanggal,
    status = "Berhasil",
    keterangan = ""
  }) => {

    const now = new Date();

    const localDate = [
      now.getFullYear(),
      String(now.getMonth() + 1).padStart(2, "0"),
      String(now.getDate()).padStart(2, "0")
    ].join("-");

    const data = {

      id: "TRX-" + crypto.randomUUID()
        .slice(0, 8)
        .toUpperCase(),

      nama,
      nim,
      jenis,

      nominal: Number(nominal),

      tanggal: tanggal || localDate,

      status,
      keterangan
    };

    setRiwayat((prev) => [
      data,
      ...prev
    ]);

  };

  /* DATA YANG BISA DIAKSES SEMUA HALAMAN */

  const value = {

    /* DATA ANGGOTA */

    anggota,
    setAnggota,

    /* DATA SIMPANAN */

    simpanan,
    setSimpanan,

    /* DATA KOPERASIPAY */

    transaksiPay,
    setTransaksiPay,

    /* DATA PINJAMAN */

    pinjaman,
    setPinjaman,

    /* DATA MARKETPLACE */

    produk,
    setProduk,

    lapak,
    setLapak,

    pesanan,
    setPesanan,

    /* RIWAYAT TRANSAKSI */

    riwayat,
    setRiwayat,

    /* AUDIT LOG */

    logs,
    setLogs,

    /* PROFIL ADMIN */

    profile,
    setProfile,

    /* MANAJEMEN ADMIN */

    admins,
    setAdmins,

    /* PENGATURAN SISTEM */

    system,
    setSystem,

    /* RINGKASAN ANGGOTA */

    totalAnggota,
    anggotaAktif,
    pendingKYC,

    /* RINGKASAN SIMPANAN */

    totalSimpanan,

    /* RINGKASAN KOPERASIPAY */

    totalTopUp,
    totalTarik,
    saldoKoperasiPay,
    pendingPay,

    /* RINGKASAN PINJAMAN */

    pinjamanAktif,
    pendingPinjaman,

    /* RINGKASAN MARKETPLACE */

    totalProduk,
    totalLapak,
    totalEscrow,

    /* RINGKASAN ADMIN */

    totalAdmin,
    totalAdminAktif,
    totalAdminNonaktif,

    /* TOTAL PERSETUJUAN */

    totalPending,

    /* FUNGSI OTOMATIS */

    tambahLog,
    tambahRiwayat
  };

  return (
    <KoperasiContext.Provider value={value}>
      {children}
    </KoperasiContext.Provider>
  );
}

/* HOOK UNTUK MENGAKSES CONTEXT */

export function useKoperasi() {

  const context = useContext(KoperasiContext);

  if (!context) {
    throw new Error(
      "useKoperasi harus digunakan dalam KoperasiProvider"
    );
  }

  return context;
}