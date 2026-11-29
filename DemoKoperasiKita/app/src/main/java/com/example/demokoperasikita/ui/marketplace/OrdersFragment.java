package com.example.demokoperasikita.ui.marketplace;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.adapter.OrdersAdapter;
import com.example.demokoperasikita.model.User;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

public class OrdersFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private OrdersAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_orders, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        RecyclerView rvOrders = view.findViewById(R.id.rvOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));

        User currentUser = repository.getCurrentUser().getValue();
        String currentUserId = (currentUser != null) ? currentUser.getId() : "";

        adapter = new OrdersAdapter(currentUserId, order -> {
            repository.completeOrder(order.getId());
            Toast.makeText(requireContext(), "Pesanan Dikonfirmasi Selesai! Dana Escrow berhasil dicairkan ke Penjual.", Toast.LENGTH_LONG).show();
        });

        rvOrders.setAdapter(adapter);

        repository.getOrders().observe(getViewLifecycleOwner(), orders -> {
            adapter.setOrders(orders);
        });
    }
}
