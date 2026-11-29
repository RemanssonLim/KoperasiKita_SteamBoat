package com.example.demokoperasikita.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.demokoperasikita.model.AuditLog;
import com.example.demokoperasikita.model.CooperativePool;
import com.example.demokoperasikita.model.Loan;
import com.example.demokoperasikita.model.MarketplaceItem;
import com.example.demokoperasikita.model.Mutation;
import com.example.demokoperasikita.model.Order;
import com.example.demokoperasikita.model.ResignRequest;
import com.example.demokoperasikita.model.TopUpRequest;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.model.WithdrawRequest;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class KoperasiDemoRepository {

    private static KoperasiDemoRepository instance;

    private final List<User> userList = new ArrayList<>();
    private final List<MarketplaceItem> itemList = new ArrayList<>();
    private final List<Order> orderList = new ArrayList<>();
    private final List<Loan> loanList = new ArrayList<>();
    private final List<Mutation> mutationList = new ArrayList<>();
    private final List<AuditLog> auditLogList = new ArrayList<>();
    private final List<TopUpRequest> topUpList = new ArrayList<>();
    private final List<WithdrawRequest> withdrawList = new ArrayList<>();
    private final List<ResignRequest> resignList = new ArrayList<>();

    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final MutableLiveData<List<MarketplaceItem>> marketplaceItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Loan>> loans = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Mutation>> mutations = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<AuditLog>> auditLogs = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<User>> pendingKycUsers = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<TopUpRequest>> pendingTopUps = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<WithdrawRequest>> pendingWithdraws = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<ResignRequest>> pendingResigns = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Loan>> pendingLoans = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<CooperativePool> cooperativePool = new MutableLiveData<>(new CooperativePool());

    public static synchronized KoperasiDemoRepository getInstance() {
        if (instance == null) {
            instance = new KoperasiDemoRepository();
        }
        return instance;
    }

    private KoperasiDemoRepository() {
        seedInitialData();
    }

    private void seedInitialData() {
        // 1. User Preset: Budi (Mahasiswa Verified)
        User budi = new User("usr_budi", "Budi Santoso", "budi.mhs@kampus.ac.id", "123456", "mahasiswa", "TERVERIFIKASI", 150000, 25000, 60000);
        budi.setNik("3171012345670001");
        budi.setNim("2101015001");
        budi.setPinjamanLunasTier1Count(2); // Tier 2 eligible
        long timestamp45DaysAgo = System.currentTimeMillis() - (45L * 24 * 60 * 60 * 1000L);
        budi.setTanggalRegistrasi(timestamp45DaysAgo);
        budi.setTanggalTerverifikasi(timestamp45DaysAgo);
        userList.add(budi);

        // 2. User Preset: Siti (Mahasiswa Belum Verif)
        User siti = new User("usr_siti", "Siti Rahma", "siti.baru@kampus.ac.id", "123456", "mahasiswa", "BELUM_VERIF", 0, 0, 0);
        siti.setTanggalRegistrasi(System.currentTimeMillis());
        userList.add(siti);

        // 3. User Preset: Dr. Hendra (Dosen Verified)
        User hendra = new User("usr_hendra", "Dr. Hendra Wijaya, M.T.", "dr.hendra@kampus.ac.id", "123456", "dosen", "TERVERIFIKASI", 300000, 25000, 0);
        hendra.setNik("3171012345670002");
        hendra.setTanggalRegistrasi(timestamp45DaysAgo);
        hendra.setTanggalTerverifikasi(timestamp45DaysAgo);
        userList.add(hendra);

        // 4. User Preset: Andi (Umum Verified)
        User andi = new User("usr_andi", "Andi Pratama, S.Kom.", "andi.alumni@gmail.com", "123456", "umum", "TERVERIFIKASI", 200000, 25000, 0);
        andi.setNik("3171012345670003");
        andi.setTanggalRegistrasi(timestamp45DaysAgo);
        andi.setTanggalTerverifikasi(timestamp45DaysAgo);
        userList.add(andi);

        // Auto login Budi as default initial user
        currentUser.setValue(budi);

        // Seed Marketplace Items (4 Categories)
        // (1) Produk & Makanan Harian
        itemList.add(new MarketplaceItem("item_1", "usr_hendra", "Dr. Hendra Wijaya", "Rice Bowl Ayam Geprek Sambal Matah",
                "Menu makan siang katering koperasi kampus. Hemat & Lezat!", 18000, "Produk & Makanan Harian", true, "", null));
        itemList.add(new MarketplaceItem("item_2", "usr_budi", "Budi Santoso", "Kopi Susu Gula Aren Kampus (500ml)",
                "Kopi racikan mahasiswa prodi Agribisnis. Fresh brew!", 15000, "Produk & Makanan Harian", false, "", null));

        // (2) Jasa & Skill
        itemList.add(new MarketplaceItem("item_3", "usr_budi", "Budi Santoso", "Jasa Desain Poster & Slide PPT",
                "Desain modern untuk presentasi tugas akhir & seminar.", 35000, "Jasa & Skill", false, "", null));
        itemList.add(new MarketplaceItem("item_4", "usr_andi", "Andi Pratama", "Les Privat Coding Java & Android Studio",
                "Bimbingan 1-on-1 pembuatan aplikasi Android dari nol.", 50000, "Jasa & Skill", false, "JAM", null));

        // (3) Barang Bekas (Preloved)
        itemList.add(new MarketplaceItem("item_5", "usr_budi", "Budi Santoso", "Buku RPL Pressman Ed.8 (Bekas)",
                "Kondisi mulus 90%, tidak ada coretan pulpen.", 45000, "Barang Bekas (Preloved)", false, "", null));
        itemList.add(new MarketplaceItem("item_6", "usr_andi", "Andi Pratama", "Kalkulator Scientific Casio FX-991EX",
                "Original Casio 100%, lengkap dus & buku garansi.", 120000, "Barang Bekas (Preloved)", false, "", null));

        // (4) Sewa Alat (P2P Rental)
        itemList.add(new MarketplaceItem("item_7", "usr_hendra", "Dr. Hendra Wijaya", "Sewa Kamera Mirrorless Sony A6000",
                "Termasuk lensa kit 16-50mm + memori 64GB + tas.", 75000, "Sewa Alat (P2P Rental)", false, "HARI", null));
        itemList.add(new MarketplaceItem("item_8", "usr_andi", "Andi Pratama", "Sewa Projector Epson HD 3000 Lumens",
                "Projector terang cocok untuk nobar atau presentasi prodi.", 25000, "Sewa Alat (P2P Rental)", false, "JAM", null));

        marketplaceItems.setValue(new ArrayList<>(itemList));

        // Initial Seed Mutations for Budi
        mutationList.add(new Mutation(UUID.randomUUID().toString(), "usr_budi", "TOPUP", 200000, "Top-Up awal via Transfer BCA", System.currentTimeMillis() - 86400000L * 5, "BERHASIL"));
        mutationList.add(new Mutation(UUID.randomUUID().toString(), "usr_budi", "AUTO_DEBIT", 11000, "Iuran Bulanan (Rp 10rb Simpanan + Rp 1rb Admin)", System.currentTimeMillis() - 86400000L * 2, "BERHASIL"));
        mutations.setValue(new ArrayList<>(mutationList));

        // Seed Audit Logs
        auditLogList.add(new AuditLog(UUID.randomUUID().toString(), System.currentTimeMillis() - 86400000L * 10, "INITIAL_SEED", "Sistem KoperasiKita diinisialisasi dengan preset data.", "SYSTEM"));
        auditLogList.add(new AuditLog(UUID.randomUUID().toString(), System.currentTimeMillis() - 86400000L * 5, "VERIFIKASI_USER", "User Budi Santoso disetujui verifikasi KTP + KTM.", "ADMIN"));
        auditLogs.setValue(new ArrayList<>(auditLogList));

        // Seed sample pending topup for demo inspection
        topUpList.add(new TopUpRequest(UUID.randomUUID().toString(), "usr_siti", "Siti Rahma", 50000, null, "MENUNGGU", System.currentTimeMillis()));
        pendingTopUps.setValue(new ArrayList<>(topUpList));

        recalculatePool();
        refreshPendingLists();
    }

    public static String formatRupiah(double amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        return format.format(amount).replace(",00", "").replace("Rp", "Rp ");
    }

    private void recalculatePool() {
        double totalJaminan = 0;
        double totalSimpanan = 0;
        double totalPinjamanAktif = 0;
        double pendapatanAdmin = 10000; // Seeded initial admin revenue

        for (User u : userList) {
            totalJaminan += u.getUangJaminan();
            totalSimpanan += u.getSimpananWajib();
        }

        for (Loan l : loanList) {
            if ("AKTIF".equals(l.getStatus())) {
                totalPinjamanAktif += l.getRemainingAmount();
            }
        }

        CooperativePool pool = new CooperativePool(totalJaminan, totalSimpanan, totalPinjamanAktif, pendapatanAdmin);
        cooperativePool.setValue(pool);
    }

    private void refreshPendingLists() {
        List<User> kycList = new ArrayList<>();
        for (User u : userList) {
            if ("MENUNGGU_VERIFIKASI".equals(u.getStatusVerifikasi()) || "MENUNGGU_UPGRADE".equals(u.getStatusVerifikasi())) {
                kycList.add(u);
            }
        }
        pendingKycUsers.setValue(kycList);

        List<TopUpRequest> topUps = new ArrayList<>();
        for (TopUpRequest r : topUpList) {
            if ("MENUNGGU".equals(r.getStatus())) topUps.add(r);
        }
        pendingTopUps.setValue(topUps);

        List<WithdrawRequest> withdraws = new ArrayList<>();
        for (WithdrawRequest r : withdrawList) {
            if ("MENUNGGU".equals(r.getStatus())) withdraws.add(r);
        }
        pendingWithdraws.setValue(withdraws);

        List<ResignRequest> resigns = new ArrayList<>();
        for (ResignRequest r : resignList) {
            if ("MENUNGGU".equals(r.getStatus())) resigns.add(r);
        }
        pendingResigns.setValue(resigns);

        List<Loan> loansPending = new ArrayList<>();
        for (Loan l : loanList) {
            if ("MENUNGGU_PERSETUJUAN".equals(l.getStatus())) loansPending.add(l);
        }
        pendingLoans.setValue(loansPending);
    }

    private void addAuditLog(String action, String detail, String actor) {
        AuditLog log = new AuditLog(UUID.randomUUID().toString(), System.currentTimeMillis(), action, detail, actor);
        auditLogList.add(0, log);
        auditLogs.setValue(new ArrayList<>(auditLogList));
    }

    // ==========================================
    // GETTERS FOR LIVEDATA
    // ==========================================
    public LiveData<User> getCurrentUser() { return currentUser; }
    public LiveData<List<MarketplaceItem>> getMarketplaceItems() { return marketplaceItems; }
    public LiveData<List<Order>> getOrders() { return orders; }
    public LiveData<List<Loan>> getLoans() { return loans; }
    public LiveData<List<Mutation>> getMutations() { return mutations; }
    public LiveData<List<AuditLog>> getAuditLogs() { return auditLogs; }
    public LiveData<List<User>> getPendingKycUsers() { return pendingKycUsers; }
    public LiveData<List<TopUpRequest>> getPendingTopUps() { return pendingTopUps; }
    public LiveData<List<WithdrawRequest>> getPendingWithdraws() { return pendingWithdraws; }
    public LiveData<List<ResignRequest>> getPendingResigns() { return pendingResigns; }
    public LiveData<List<Loan>> getPendingLoans() { return pendingLoans; }
    public LiveData<CooperativePool> getCooperativePool() { return cooperativePool; }

    // ==========================================
    // AUTH & USER OPERATIONS
    // ==========================================
    public boolean login(String email, String password) {
        for (User u : userList) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) {
                currentUser.setValue(u);
                addAuditLog("LOGIN", "User " + u.getNama() + " (" + u.getEmail() + ") berhasil login.", u.getNama());
                return true;
            }
        }
        return false;
    }

    public boolean register(String nama, String email, String password, String kategori) {
        for (User u : userList) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return false; // Email exists
            }
        }
        String id = "usr_" + UUID.randomUUID().toString().substring(0, 8);
        User newUser = new User(id, nama, email, password, kategori, "BELUM_VERIF", 0, 0, 0);
        userList.add(newUser);
        currentUser.setValue(newUser);
        addAuditLog("REGISTER", "Registrasi akun baru (" + kategori + ") atas nama " + nama, nama);
        return true;
    }

    public void updateCategoryBeforeVerif(String newCategory) {
        User u = currentUser.getValue();
        if (u != null && ("BELUM_VERIF".equals(u.getStatusVerifikasi()) || "DITOLAK".equals(u.getStatusVerifikasi()))) {
            u.setKategori(newCategory);
            currentUser.setValue(u);
            addAuditLog("UPDATE_KATEGORI", "Mengubah kategori menjadi " + newCategory, u.getNama());
        }
    }

    public void submitKyc(String nik, String nim, String ktpUri, String ktmUri, String jaminanUri) {
        User u = currentUser.getValue();
        if (u == null) return;

        u.setNik(nik);
        u.setNim(nim);
        u.setFotoKtpUri(ktpUri);
        u.setFotoKtmUri(ktmUri);
        u.setBuktiJaminanUri(jaminanUri);
        u.setStatusVerifikasi("MENUNGGU_VERIFIKASI");

        currentUser.setValue(u);
        refreshPendingLists();
        addAuditLog("SUBMIT_KYC", "Pengajuan verifikasi KYC + Dokumen & Bukti Jaminan Rp 25.000", u.getNama());
    }

    public void requestCategoryUpgrade(String ktmUri) {
        User u = currentUser.getValue();
        if (u == null) return;
        u.setFotoKtmUri(ktmUri);
        u.setStatusVerifikasi("MENUNGGU_UPGRADE");
        currentUser.setValue(u);
        refreshPendingLists();
        addAuditLog("REQUEST_UPGRADE", "Pengajuan upgrade kategori dari " + u.getKategori() + " ke Mahasiswa", u.getNama());
    }

    // ==========================================
    // ADMIN SIMULATOR CONTROLS
    // ==========================================
    public void approveKyc(String userId) {
        for (User u : userList) {
            if (u.getId().equals(userId)) {
                u.setStatusVerifikasi("TERVERIFIKASI");
                u.setUangJaminan(25000); // Set default Rp 25.000 deposit
                u.setTanggalTerverifikasi(System.currentTimeMillis());

                if (currentUser.getValue() != null && currentUser.getValue().getId().equals(userId)) {
                    currentUser.setValue(u);
                }
                addAuditLog("APPROVE_KYC", "Verifikasi KYC & Jaminan Rp 25.000 disetujui Admin untuk " + u.getNama(), "ADMIN");
                recalculatePool();
                refreshPendingLists();
                break;
            }
        }
    }

    public void rejectKyc(String userId, String reason) {
        for (User u : userList) {
            if (u.getId().equals(userId)) {
                u.setStatusVerifikasi("DITOLAK");
                u.setAlasanPenolakan(reason);
                if (currentUser.getValue() != null && currentUser.getValue().getId().equals(userId)) {
                    currentUser.setValue(u);
                }
                addAuditLog("REJECT_KYC", "Verifikasi KYC ditolak untuk " + u.getNama() + ". Alasan: " + reason, "ADMIN");
                refreshPendingLists();
                break;
            }
        }
    }

    public void approveCategoryUpgrade(String userId) {
        for (User u : userList) {
            if (u.getId().equals(userId)) {
                u.setKategori("mahasiswa");
                u.setStatusVerifikasi("TERVERIFIKASI");
                if (currentUser.getValue() != null && currentUser.getValue().getId().equals(userId)) {
                    currentUser.setValue(u);
                }
                addAuditLog("APPROVE_UPGRADE", "Upgrade ke Mahasiswa disetujui untuk " + u.getNama(), "ADMIN");
                refreshPendingLists();
                break;
            }
        }
    }

    // ==========================================
    // WALLET OPERATIONS
    // ==========================================
    public void submitTopUp(double amount, String proofUri) {
        User u = currentUser.getValue();
        if (u == null) return;
        TopUpRequest req = new TopUpRequest(UUID.randomUUID().toString(), u.getId(), u.getNama(), amount, proofUri, "MENUNGGU", System.currentTimeMillis());
        topUpList.add(req);

        Mutation m = new Mutation(UUID.randomUUID().toString(), u.getId(), "TOPUP", amount, "Top-Up Saldo KoperasiPay (Menunggu Konfirmasi)", System.currentTimeMillis(), "MENUNGGU");
        mutationList.add(0, m);
        mutations.setValue(new ArrayList<>(mutationList));

        refreshPendingLists();
        addAuditLog("SUBMIT_TOPUP", "Pengajuan Top-Up " + formatRupiah(amount), u.getNama());
    }

    public void approveTopUp(String requestId) {
        TopUpRequest req = null;
        for (TopUpRequest r : topUpList) {
            if (r.getId().equals(requestId)) {
                req = r;
                break;
            }
        }
        if (req == null) return;
        req.setStatus("DISETUJUI");

        User user = null;
        for (User u : userList) {
            if (u.getId().equals(req.getUserId())) {
                user = u;
                break;
            }
        }

        if (user != null) {
            double amountToCredit = req.getAmount();

            // Auto-deduct arrear if tunggakanIuran > 0 (BR-06)
            if (user.getTunggakanIuran() > 0) {
                double arrear = user.getTunggakanIuran();
                if (amountToCredit >= arrear) {
                    amountToCredit -= arrear;
                    user.setTunggakanIuran(0);
                    user.setSimpananWajib(user.getSimpananWajib() + 10000);
                    CooperativePool pool = cooperativePool.getValue();
                    if (pool != null) pool.setPendapatanAdmin(pool.getPendapatanAdmin() + 1000);

                    mutationList.add(0, new Mutation(UUID.randomUUID().toString(), user.getId(), "AUTO_DEBIT", arrear,
                            "Pelunasan Otomatis Tunggakan Iuran dari Top-Up (" + formatRupiah(arrear) + ")", System.currentTimeMillis(), "BERHASIL"));
                } else {
                    user.setTunggakanIuran(arrear - amountToCredit);
                    amountToCredit = 0;
                    mutationList.add(0, new Mutation(UUID.randomUUID().toString(), user.getId(), "AUTO_DEBIT", req.getAmount(),
                            "Pembayaran Sebagian Tunggakan Iuran (" + formatRupiah(req.getAmount()) + ")", System.currentTimeMillis(), "BERHASIL"));
                }
            }

            user.setSaldoAktif(user.getSaldoAktif() + amountToCredit);
            if (currentUser.getValue() != null && currentUser.getValue().getId().equals(user.getId())) {
                currentUser.setValue(user);
            }

            mutationList.add(0, new Mutation(UUID.randomUUID().toString(), user.getId(), "TOPUP", req.getAmount(),
                    "Top-Up KoperasiPay Disetujui Admin", System.currentTimeMillis(), "BERHASIL"));
            mutations.setValue(new ArrayList<>(mutationList));
        }

        addAuditLog("APPROVE_TOPUP", "Top-Up " + formatRupiah(req.getAmount()) + " disetujui untuk " + req.getUserName(), "ADMIN");
        recalculatePool();
        refreshPendingLists();
    }

    public boolean submitWithdraw(double amount, String bankName, String accountNumber) {
        User u = currentUser.getValue();
        if (u == null) return false;
        if (u.getSaldoAktif() < amount) return false;

        u.setSaldoAktif(u.getSaldoAktif() - amount);
        currentUser.setValue(u);

        WithdrawRequest req = new WithdrawRequest(UUID.randomUUID().toString(), u.getId(), u.getNama(), amount, bankName, accountNumber, "MENUNGGU", System.currentTimeMillis());
        withdrawList.add(req);

        mutationList.add(0, new Mutation(UUID.randomUUID().toString(), u.getId(), "WITHDRAW", amount,
                "Penarikan Saldo ke " + bankName + " (" + accountNumber + ")", System.currentTimeMillis(), "MENUNGGU"));
        mutations.setValue(new ArrayList<>(mutationList));

        refreshPendingLists();
        addAuditLog("SUBMIT_WITHDRAW", "Penarikan Saldo " + formatRupiah(amount) + " ke " + bankName, u.getNama());
        return true;
    }

    public void approveWithdraw(String requestId) {
        for (WithdrawRequest r : withdrawList) {
            if (r.getId().equals(requestId)) {
                r.setStatus("DISETUJUI");
                addAuditLog("APPROVE_WITHDRAW", "Penarikan saldo " + formatRupiah(r.getAmount()) + " disetujui untuk " + r.getUserName(), "ADMIN");
                refreshPendingLists();
                break;
            }
        }
    }

    public String checkResignEligibility() {
        User u = currentUser.getValue();
        if (u == null) return "User tidak ditemukan.";

        // Check active loan
        for (Loan l : loanList) {
            if (l.getUserId().equals(u.getId()) && "AKTIF".equals(l.getStatus())) {
                return "Resign ditolak: Anda masih memiliki Pinjaman Aktif (" + formatRupiah(l.getRemainingAmount()) + ").";
            }
        }

        // Check arrear
        if (u.getTunggakanIuran() > 0) {
            return "Resign ditolak: Anda masih memiliki Tunggakan Iuran Bulanan (" + formatRupiah(u.getTunggakanIuran()) + "). Harap lunasi terlebih dahulu.";
        }

        // Check escrow
        if (u.getSaldoTertahan() > 0) {
            return "Resign ditolak: Anda masih memiliki Saldo Tertahan Escrow (" + formatRupiah(u.getSaldoTertahan()) + ") dari transaksi marketplace.";
        }

        return null; // Eligible!
    }

    public void submitResign() {
        User u = currentUser.getValue();
        if (u == null) return;

        long ageDays = u.getAccountAgeDays();
        int penalty = (ageDays < 30) ? 30 : 0;

        double deposit = u.getUangJaminan();
        double depositRefund = (penalty > 0) ? (deposit * 0.70) : deposit; // 30% penalty
        double simpananRefund = u.getSimpananWajib();
        double totalRefund = depositRefund + simpananRefund + u.getSaldoAktif();

        ResignRequest req = new ResignRequest(UUID.randomUUID().toString(), u.getId(), u.getNama(), penalty,
                depositRefund, simpananRefund, totalRefund, "MENUNGGU", System.currentTimeMillis());
        resignList.add(req);

        refreshPendingLists();
        addAuditLog("SUBMIT_RESIGN", "Pengajuan Keluar Koperasi (Resign) dengan estimasi pencairan " + formatRupiah(totalRefund) + " (Pinalti: " + penalty + "%)", u.getNama());
    }

    public void approveResign(String requestId) {
        ResignRequest req = null;
        for (ResignRequest r : resignList) {
            if (r.getId().equals(requestId)) {
                req = r;
                break;
            }
        }
        if (req == null) return;
        req.setStatus("DISETUJUI");

        for (User u : userList) {
            if (u.getId().equals(req.getUserId())) {
                u.setStatusVerifikasi("BELUM_VERIF");
                u.setSaldoAktif(0);
                u.setUangJaminan(0);
                u.setSimpananWajib(0);
                u.setTunggakanIuran(0);
                if (currentUser.getValue() != null && currentUser.getValue().getId().equals(u.getId())) {
                    currentUser.setValue(u);
                }
                mutationList.add(0, new Mutation(UUID.randomUUID().toString(), u.getId(), "RESIGN_REFUND", req.getTotalRefund(),
                        "Pencairan Dana Resign KoperasiKita (Jaminan + Simpanan Wajib + Saldo)", System.currentTimeMillis(), "BERHASIL"));
                mutations.setValue(new ArrayList<>(mutationList));
                break;
            }
        }

        addAuditLog("APPROVE_RESIGN", "Pengunduran diri disetujui & pengembalian dana " + formatRupiah(req.getTotalRefund()) + " untuk " + req.getUserName(), "ADMIN");
        recalculatePool();
        refreshPendingLists();
    }

    // ==========================================
    // MARKETPLACE & ESCROW OPERATIONS
    // ==========================================
    public void addMarketplaceItem(String title, String description, double price, String category, boolean isFestivalItem, String rentalUnit, String imageUri) {
        User u = currentUser.getValue();
        if (u == null) return;

        MarketplaceItem item = new MarketplaceItem(UUID.randomUUID().toString(), u.getId(), u.getNama(), title, description,
                price, category, isFestivalItem, rentalUnit, imageUri);
        itemList.add(0, item);
        marketplaceItems.setValue(new ArrayList<>(itemList));
        addAuditLog("ADD_PRODUCT", "Menambahkan produk/jasa baru: " + title, u.getNama());
    }

    public String buyMarketplaceItem(MarketplaceItem item, int rentalDuration) {
        User buyer = currentUser.getValue();
        if (buyer == null) return "User tidak ditemukan.";
        if (!buyer.isVerified()) return "Akun Anda belum terverifikasi. Selesaikan verifikasi KYC terlebih dahulu.";

        int qty = (rentalDuration > 0) ? rentalDuration : 1;
        double totalPrice = item.getPrice() * qty;

        if (buyer.getSaldoAktif() < totalPrice) {
            return "Saldo KoperasiPay Anda tidak mencukupi (" + formatRupiah(buyer.getSaldoAktif()) + "). Diperlukan " + formatRupiah(totalPrice) + ". Silakan Top-Up terlebih dahulu.";
        }

        // Deduct buyer active balance
        buyer.setSaldoAktif(buyer.getSaldoAktif() - totalPrice);
        currentUser.setValue(buyer);

        // Add to seller escrow balance
        User seller = null;
        for (User u : userList) {
            if (u.getId().equals(item.getSellerId())) {
                seller = u;
                break;
            }
        }
        if (seller != null) {
            seller.setSaldoTertahan(seller.getSaldoTertahan() + totalPrice);
        }

        // Create Order
        Order order = new Order(UUID.randomUUID().toString(), buyer.getId(), buyer.getNama(), item.getSellerId(),
                item.getSellerName(), item.getId(), item.getTitle(), totalPrice, rentalDuration, item.getRentalUnit(), "DIBAYAR_TERTAHAN", System.currentTimeMillis());
        orderList.add(0, order);
        orders.setValue(new ArrayList<>(orderList));

        // Add mutation log
        mutationList.add(0, new Mutation(UUID.randomUUID().toString(), buyer.getId(), "PAYMENT", totalPrice,
                "Pembelian Marketplace: " + item.getTitle() + " (Escrow Tertahan)", System.currentTimeMillis(), "BERHASIL"));
        mutations.setValue(new ArrayList<>(mutationList));

        addAuditLog("MARKETPLACE_BUY", "Pembelian item " + item.getTitle() + " seharga " + formatRupiah(totalPrice) + " (Escrow)", buyer.getNama());
        return null; // Success!
    }

    public void completeOrder(String orderId) {
        Order order = null;
        for (Order o : orderList) {
            if (o.getId().equals(orderId)) {
                order = o;
                break;
            }
        }
        if (order == null || !"DIBAYAR_TERTAHAN".equals(order.getStatus())) return;

        order.setStatus("SELESAI");
        orders.setValue(new ArrayList<>(orderList));

        // Move funds from seller's saldoTertahan to saldoAktif
        for (User seller : userList) {
            if (seller.getId().equals(order.getSellerId())) {
                double amount = order.getTotalPrice();
                seller.setSaldoTertahan(Math.max(0, seller.getSaldoTertahan() - amount));
                seller.setSaldoAktif(seller.getSaldoAktif() + amount);

                mutationList.add(0, new Mutation(UUID.randomUUID().toString(), seller.getId(), "ESCROW_RELEASE", amount,
                        "Pencairan Dana Escrow Penjualan: " + order.getItemTitle(), System.currentTimeMillis(), "BERHASIL"));
                mutations.setValue(new ArrayList<>(mutationList));

                if (currentUser.getValue() != null && currentUser.getValue().getId().equals(seller.getId())) {
                    currentUser.setValue(seller);
                }
                break;
            }
        }

        addAuditLog("ORDER_COMPLETE", "Pesanan " + order.getItemTitle() + " dikonfirmasi selesai oleh Pembeli " + order.getBuyerName() + ". Dana Escrow dicairkan ke Penjual.", order.getBuyerName());
    }

    // ==========================================
    // LOANS & COMPLIANCE OPERATIONS
    // ==========================================
    public String calculatePlafondLimit(User user) {
        if (user == null || !user.isMahasiswa()) return "Rp 0";
        double baseCap = 100000;
        if (user.getPinjamanLunasTier1Count() >= 2 && user.getSimpananWajib() >= 50000) {
            baseCap = 300000;
        }
        if (user.getPinjamanLunasTier2Count() >= 3 && user.getSimpananWajib() >= 100000) {
            baseCap = 500000;
        }
        double multiplierCap = 2.0 * (user.getUangJaminan() + user.getSimpananWajib());
        double limit = Math.min(baseCap, multiplierCap);
        return formatRupiah(limit);
    }

    public String applyLoan(int tier, double amount, int tenorMonths) {
        User u = currentUser.getValue();
        if (u == null) return "User tidak ditemukan.";
        if (!u.isMahasiswa()) return "Menu Pinjaman khusus untuk anggota Mahasiswa terverifikasi.";
        if (!u.isVerified()) return "Akun Anda belum terverifikasi.";
        if (u.getTunggakanIuran() > 0) return "Anda memiliki tunggakan iuran bulanan. Lunasi tunggakan iuran terlebih dahulu.";

        // Check if user already has an active loan
        for (Loan l : loanList) {
            if (l.getUserId().equals(u.getId()) && ("AKTIF".equals(l.getStatus()) || "MENUNGGU_PERSETUJUAN".equals(l.getStatus()))) {
                return "Anda masih memiliki pengajuan/pinjaman aktif yang belum lunas.";
            }
        }

        // Validate Tier Qualification
        if (tier == 2) {
            if (u.getPinjamanLunasTier1Count() < 2 || u.getSimpananWajib() < 50000) {
                return "Syarat Tier 2: Harus lunas minimal 2x Tier 1 tepat waktu dan Simpanan Wajib min. Rp 50.000.";
            }
        } else if (tier == 3) {
            if (u.getPinjamanLunasTier2Count() < 3 || u.getSimpananWajib() < 100000) {
                return "Syarat Tier 3: Harus lunas minimal 3x Tier 2 tepat waktu dan Simpanan Wajib min. Rp 100.000.";
            }
        }

        // Check Personal Plafond Limit: MIN(plafonTier, 2 * (uangJaminan + simpananWajib))
        double maxTierCap = (tier == 1) ? 100000 : (tier == 2) ? 300000 : 500000;
        double personalLimit = Math.min(maxTierCap, 2.0 * (u.getUangJaminan() + u.getSimpananWajib()));
        if (amount > personalLimit) {
            return "Jumlah pinjaman (" + formatRupiah(amount) + ") melebihi Plafon Maksimal Personal Anda (" + formatRupiah(personalLimit) + ").";
        }

        // Check Cooperative Kas Pool Limit (75%)
        CooperativePool pool = cooperativePool.getValue();
        if (pool != null) {
            double totalAfterLoan = pool.getTotalPinjamanAktif() + amount;
            if (totalAfterLoan > pool.getPoolLimit75()) {
                return "Pengajuan ditolak oleh Pengaman Kas Koperasi: Likuiditas Kas Koperasi telah mencapai batas aman (Pool Limit 75%). Silakan coba nominal lebih kecil.";
            }
        }

        double rate = (tier == 3) ? 0.0125 : 0.015;
        Loan loan = new Loan(UUID.randomUUID().toString(), u.getId(), u.getNama(), tier, amount, tenorMonths, rate, "MENUNGGU_PERSETUJUAN");
        loanList.add(0, loan);
        loans.setValue(new ArrayList<>(loanList));

        refreshPendingLists();
        addAuditLog("APPLY_LOAN", "Pengajuan Pinjaman Tier " + tier + " sebesar " + formatRupiah(amount) + " (Tenor " + tenorMonths + " bulan)", u.getNama());
        return null; // Success!
    }

    public void approveLoan(String loanId) {
        Loan loan = null;
        for (Loan l : loanList) {
            if (l.getId().equals(loanId)) {
                loan = l;
                break;
            }
        }
        if (loan == null) return;
        loan.setStatus("AKTIF");
        loan.setStartDate(System.currentTimeMillis());
        loan.setDueDate(System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000L * loan.getTenorMonths()));
        loan.setGracePeriodEndDate(loan.getDueDate() + (3L * 24 * 60 * 60 * 1000L));

        // Disburse principal to user's saldoAktif
        for (User u : userList) {
            if (u.getId().equals(loan.getUserId())) {
                u.setSaldoAktif(u.getSaldoAktif() + loan.getAmount());
                if (currentUser.getValue() != null && currentUser.getValue().getId().equals(u.getId())) {
                    currentUser.setValue(u);
                }
                mutationList.add(0, new Mutation(UUID.randomUUID().toString(), u.getId(), "LOAN_DISBURSE", loan.getAmount(),
                        "Pencairan Dana Pinjaman Koperasi (Tier " + loan.getTier() + ")", System.currentTimeMillis(), "BERHASIL"));
                mutations.setValue(new ArrayList<>(mutationList));
                break;
            }
        }

        loans.setValue(new ArrayList<>(loanList));
        recalculatePool();
        refreshPendingLists();
        addAuditLog("APPROVE_LOAN", "Pinjaman " + formatRupiah(loan.getAmount()) + " disetujui Kepala Koperasi untuk " + loan.getUserName(), "KEPALA_KOPERASI");
    }

    public boolean payLoanInstallment(Loan loan, double amount) {
        User u = currentUser.getValue();
        if (u == null) return false;

        double totalDue = amount + loan.getAccumulatedFine();
        if (u.getSaldoAktif() < totalDue) return false;

        u.setSaldoAktif(u.getSaldoAktif() - totalDue);
        currentUser.setValue(u);

        double newPaid = loan.getPaidAmount() + amount;
        double newRemaining = Math.max(0, loan.getTotalRepayment() - newPaid);
        loan.setPaidAmount(newPaid);
        loan.setRemainingAmount(newRemaining);

        mutationList.add(0, new Mutation(UUID.randomUUID().toString(), u.getId(), "LOAN_PAYMENT", totalDue,
                "Pembayaran Angsuran Pinjaman Tier " + loan.getTier() + " (+ Denda " + formatRupiah(loan.getAccumulatedFine()) + ")", System.currentTimeMillis(), "BERHASIL"));
        mutations.setValue(new ArrayList<>(mutationList));

        if (newRemaining <= 0) {
            loan.setStatus("LUNAS");
            if (loan.getDaysOverdue() == 0) {
                if (loan.getTier() == 1) {
                    u.setPinjamanLunasTier1Count(u.getPinjamanLunasTier1Count() + 1);
                } else if (loan.getTier() == 2) {
                    u.setPinjamanLunasTier2Count(u.getPinjamanLunasTier2Count() + 1);
                }
            }
        }

        loans.setValue(new ArrayList<>(loanList));
        recalculatePool();
        addAuditLog("PAY_LOAN", "Pembayaran angsuran pinjaman " + formatRupiah(totalDue) + " oleh " + u.getNama(), u.getNama());
        return true;
    }

    public void simulateOverdueLoan(String loanId, int days) {
        for (Loan l : loanList) {
            if (l.getId().equals(loanId) && "AKTIF".equals(l.getStatus())) {
                int totalOverdue = l.getDaysOverdue() + days;
                l.setDaysOverdue(totalOverdue);

                double dailyFine = l.getDailyFineRate();
                double calculatedFine = dailyFine * totalOverdue;
                double cappedFine = Math.min(calculatedFine, l.getMaxFineCapAmount());
                l.setAccumulatedFine(cappedFine);

                loans.setValue(new ArrayList<>(loanList));
                addAuditLog("SIMULATE_OVERDUE", "Simulasi lewati jatuh tempo +" + days + " hari untuk pinjaman " + l.getUserName() + ". Total Denda: " + formatRupiah(cappedFine) + " (Max Cap: " + formatRupiah(l.getMaxFineCapAmount()) + ")", "ADMIN_SIMULATOR");
                break;
            }
        }
    }

    // ==========================================
    // CRON & SIMULATION CONTROLS
    // ==========================================
    public void runAutoDebitCron() {
        int countSuccess = 0;
        int countArrears = 0;

        for (User u : userList) {
            if (u.isMahasiswa() && u.isVerified()) {
                if (u.getSaldoAktif() >= 11000) {
                    u.setSaldoAktif(u.getSaldoAktif() - 11000);
                    u.setSimpananWajib(u.getSimpananWajib() + 10000);
                    countSuccess++;

                    mutationList.add(0, new Mutation(UUID.randomUUID().toString(), u.getId(), "AUTO_DEBIT", 11000,
                            "Auto-Debit Iuran Bulanan (Rp 10rb Simpanan + Rp 1rb Admin)", System.currentTimeMillis(), "BERHASIL"));
                } else {
                    u.setTunggakanIuran(u.getTunggakanIuran() + 11000);
                    countArrears++;

                    mutationList.add(0, new Mutation(UUID.randomUUID().toString(), u.getId(), "AUTO_DEBIT", 11000,
                            "Auto-Debit Gagal (Saldo Kurang) -> Tunggakan Iuran bertambah Rp 11.000", System.currentTimeMillis(), "MENUNGGU"));
                }
                if (currentUser.getValue() != null && currentUser.getValue().getId().equals(u.getId())) {
                    currentUser.setValue(u);
                }
            }
        }

        CooperativePool pool = cooperativePool.getValue();
        if (pool != null) {
            pool.setPendapatanAdmin(pool.getPendapatanAdmin() + (countSuccess * 1000));
        }

        mutations.setValue(new ArrayList<>(mutationList));
        recalculatePool();
        addAuditLog("CRON_AUTO_DEBIT", "Eksekusi Auto-Debit Iuran Bulanan: " + countSuccess + " sukses dipotong, " + countArrears + " masuk tunggakan.", "CRON_SYSTEM");
    }

    public void advanceAccountAge(int days) {
        User u = currentUser.getValue();
        if (u != null) {
            long newVerifiedDate = u.getTanggalTerverifikasi() - (days * 86400000L);
            u.setTanggalTerverifikasi(newVerifiedDate);
            currentUser.setValue(u);
            addAuditLog("ADVANCE_TIME", "Memajukan umur akun " + u.getNama() + " sebesar +" + days + " hari. (Umur akun sekarang: " + u.getAccountAgeDays() + " hari)", "ADMIN_SIMULATOR");
        }
    }
}
