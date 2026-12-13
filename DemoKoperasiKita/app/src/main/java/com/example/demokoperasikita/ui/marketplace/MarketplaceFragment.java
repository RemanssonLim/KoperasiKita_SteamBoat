package com.example.demokoperasikita.ui.marketplace;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.adapter.MarketplaceAdapter;
import com.example.demokoperasikita.model.MarketplaceItem;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class MarketplaceFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private MarketplaceAdapter adapter;
    private List<MarketplaceItem> allItems = new ArrayList<>();
    private String selectedCategory = "Semua";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_marketplace, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        RecyclerView rvMarketplace = view.findViewById(R.id.rvMarketplace);
        rvMarketplace.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new MarketplaceAdapter(this::handleItemClicked);
        rvMarketplace.setAdapter(adapter);

        ChipGroup chipGroup = view.findViewById(R.id.chipGroupCategory);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipProduk)) selectedCategory = "Produk & Makanan Harian";
            else if (checkedIds.contains(R.id.chipJasa)) selectedCategory = "Jasa & Skill";
            else if (checkedIds.contains(R.id.chipPreloved)) selectedCategory = "Barang Bekas (Preloved)";
            else if (checkedIds.contains(R.id.chipRental)) selectedCategory = "Sewa Alat (P2P Rental)";
            else selectedCategory = "Semua";

            filterAndRenderItems();
        });

        view.findViewById(R.id.btnMyOrders).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.ordersFragment)
        );

        view.findViewById(R.id.fabAddItem).setOnClickListener(v -> {
            User currentUser = repository.getCurrentUser().getValue();
            if (currentUser == null || !currentUser.isVerified()) {
                showKycRequiredDialog();
            } else {
                Navigation.findNavController(view).navigate(R.id.addItemFragment);
            }
        });

        repository.getMarketplaceItems().observe(getViewLifecycleOwner(), items -> {
            allItems = (items != null) ? items : new ArrayList<>();
            filterAndRenderItems();
        });
    }

    private void filterAndRenderItems() {
        if ("Semua".equals(selectedCategory)) {
            adapter.setItems(allItems);
        } else {
            List<MarketplaceItem> filtered = new ArrayList<>();
            for (MarketplaceItem item : allItems) {
                if (selectedCategory.equalsIgnoreCase(item.getCategory())) {
                    filtered.add(item);
                }
            }
            adapter.setItems(filtered);
        }
    }

    private void handleItemClicked(MarketplaceItem item) {
        User currentUser = repository.getCurrentUser().getValue();
        if (currentUser == null || !currentUser.isVerified()) {
            showKycRequiredDialog();
            return;
        }

        if (item.getRentalUnit() != null && !item.getRentalUnit().isEmpty()) {
            showRentalDurationDialog(item);
        } else {
            showCheckoutConfirmDialog(item, 1);
        }
    }

    private void showRentalDurationDialog(MarketplaceItem item) {
        final EditText inputDuration = new EditText(requireContext());
        inputDuration.setHint("Masukkan durasi (" + item.getRentalUnit().toLowerCase() + ")");
        inputDuration.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputDuration.setPadding(40, 30, 40, 30);

        new AlertDialog.Builder(requireContext())
                .setTitle("Sewa Alat P2P: " + item.getTitle())
                .setMessage("Masukkan jumlah durasi sewa (" + item.getRentalUnit() + ") seharga " + KoperasiDemoRepository.formatRupiah(item.getPrice()) + "/" + item.getRentalUnit().toLowerCase() + ":")
                .setView(inputDuration)
                .setPositiveButton("Lanjut Pembayaran", (dialog, which) -> {
                    String val = inputDuration.getText().toString().trim();
                    int duration = val.isEmpty() ? 1 : Integer.parseInt(val);
                    showCheckoutConfirmDialog(item, duration);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showCheckoutConfirmDialog(MarketplaceItem item, int rentalDuration) {
        int qty = (rentalDuration > 0) ? rentalDuration : 1;
        double totalPrice = item.getPrice() * qty;

        String msg = "Rincian Transaksi Marketplace:\n" +
                "• Item: " + item.getTitle() + "\n" +
                "• Penjual: " + item.getSellerName() + "\n" +
                "• Total Bayar: " + KoperasiDemoRepository.formatRupiah(totalPrice) + "\n" +
                "• Komisi Koperasi: 0%\n\n" +
                "Dana pembayaran ditahan di escrow KoperasiKita dan diteruskan ke penjual setelah kamu menekan \"Diterima\".";

        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Checkout")
                .setMessage(msg)
                .setPositiveButton("KoperasiPay", (dialog, which) ->
                        checkout(item, rentalDuration, "koperasipay"))
                .setNeutralButton("QRIS", (dialog, which) ->
                        checkout(item, rentalDuration, "qris"))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void checkout(MarketplaceItem item, int quantity, String metode) {
        repository.buyMarketplaceItem(item, quantity, metode, (error, info) -> {
            if (!isAdded()) return;

            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
                return;
            }

            Toast.makeText(requireContext(), info, Toast.LENGTH_LONG).show();
            Navigation.findNavController(requireView()).navigate(R.id.ordersFragment);
        });
    }

    private void showKycRequiredDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Aktivasi KYC Diperlukan")
                .setMessage("Fitur Marketplace (Beli, Sewa, & Buka Lapak) hanya dapat digunakan oleh anggota yang telah terverifikasi KYC. Silakan selesaikan verifikasi dokumen terlebih dahulu.")
                .setPositiveButton("Lengkapi KYC", (dialog, which) -> {
                    Navigation.findNavController(requireView()).navigate(R.id.kycVerificationFragment);
                })
                .setNegativeButton("Nanti", null)
                .show();
    }
}
