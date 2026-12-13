package com.example.demokoperasikita.ui.cart;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.adapter.CartAdapter;
import com.example.demokoperasikita.model.CartItem;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

import java.util.List;

public class CartFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private CartAdapter adapter;

    private RecyclerView rvCart;
    private LinearLayout layoutEmpty;
    private View cardSummary;
    private View btnClear;
    private TextView tvSubtitle;
    private TextView tvTotal;
    private TextView tvCount;

    private boolean busy = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        repository = KoperasiDemoRepository.getInstance();

        rvCart = view.findViewById(R.id.rvCart);
        layoutEmpty = view.findViewById(R.id.layoutEmptyCart);
        cardSummary = view.findViewById(R.id.cardCartSummary);
        btnClear = view.findViewById(R.id.btnClearCart);
        tvSubtitle = view.findViewById(R.id.tvCartSubtitle);
        tvTotal = view.findViewById(R.id.tvCartTotal);
        tvCount = view.findViewById(R.id.tvCartCount);

        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new CartAdapter(new CartAdapter.OnCartActionListener() {
            @Override
            public void onQtyChange(CartItem item, int jumlah) {
                if (busy) return;

                if (jumlah <= 0) {
                    konfirmasiHapus(item);
                    return;
                }

                if (jumlah > item.getStok()) {
                    Toast.makeText(requireContext(),
                            "Stok hanya " + item.getStok() + ".", Toast.LENGTH_SHORT).show();
                    return;
                }

                busy = true;
                repository.updateCartQty(item.getId(), jumlah, (error, info) -> {
                    busy = false;
                    if (error != null && isAdded()) {
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onRemove(CartItem item) {
                konfirmasiHapus(item);
            }
        });

        rvCart.setAdapter(adapter);

        view.findViewById(R.id.btnCartBelanja).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_marketplace));

        view.findViewById(R.id.btnCheckoutCart).setOnClickListener(v -> pilihPembayaran());

        btnClear.setOnClickListener(v -> konfirmasiKosongkan());

        repository.getCart().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(List<CartItem> items) {
        int jumlah = 0;
        double total = 0;

        if (items != null) {
            for (CartItem item : items) {
                jumlah += item.getJumlah();
                total += item.getSubtotal();
            }
        }

        adapter.setItems(items);

        boolean kosong = items == null || items.isEmpty();

        layoutEmpty.setVisibility(kosong ? View.VISIBLE : View.GONE);
        rvCart.setVisibility(kosong ? View.GONE : View.VISIBLE);
        cardSummary.setVisibility(kosong ? View.GONE : View.VISIBLE);
        btnClear.setVisibility(kosong ? View.GONE : View.VISIBLE);

        tvSubtitle.setText(
                kosong
                        ? "Belanja dari beberapa lapak sekaligus"
                        : items.size() + " produk dari "
                        + hitungLapak(items) + " lapak");

        tvTotal.setText(KoperasiDemoRepository.formatRupiah(total));
        tvCount.setText(jumlah + " item");
    }

    private int hitungLapak(List<CartItem> items) {
        java.util.HashSet<String> lapak = new java.util.HashSet<>();

        for (CartItem item : items) {
            lapak.add(item.getLapakId() == null ? "" : item.getLapakId());
        }

        return Math.max(1, lapak.size());
    }

    private void konfirmasiHapus(CartItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus dari keranjang")
                .setMessage("Hapus " + item.getNama() + " dari keranjang?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) ->
                        repository.removeCartItem(item.getId(), (error, info) -> {
                            if (error != null && isAdded()) {
                                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .show();
    }

    private void konfirmasiKosongkan() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Kosongkan keranjang")
                .setMessage("Hapus semua produk dari keranjang?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Kosongkan", (dialog, which) -> {
                    List<CartItem> items = repository.getCart().getValue();

                    if (items == null || items.isEmpty()) return;

                    for (CartItem item : new java.util.ArrayList<>(items)) {
                        repository.removeCartItem(item.getId(), (error, info) -> {});
                    }
                })
                .show();
    }

    private void pilihPembayaran() {
        if (busy) return;

        List<CartItem> items = repository.getCart().getValue();

        if (items == null || items.isEmpty()) {
            Toast.makeText(requireContext(), "Keranjang masih kosong.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Checkout Semua")
                .setMessage("Bayar seluruh produk dari " + hitungLapak(items)
                        + " lapak dalam satu transaksi?")
                .setPositiveButton("KoperasiPay", (d, w) -> checkout("koperasipay"))
                .setNeutralButton("QRIS", (d, w) -> checkout("qris"))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void checkout(String metode) {
        busy = true;

        repository.checkoutAllCart(metode, (error, info) -> {
            busy = false;

            if (!isAdded()) return;

            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
                return;
            }

            Toast.makeText(requireContext(), info, Toast.LENGTH_LONG).show();

            if (getView() != null) {
                Navigation.findNavController(getView()).navigate(R.id.ordersFragment);
            }
        });
    }
}
