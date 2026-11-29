package com.example.demokoperasikita.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.example.demokoperasikita.ui.auth.LoginActivity;
import com.example.demokoperasikita.ui.demo.DemoSimulatorBottomSheet;

public class ProfileFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private TextView tvProfileName, tvProfileEmail, tvProfileBadge, tvProfileDetails;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileBadge = view.findViewById(R.id.tvProfileBadge);
        tvProfileDetails = view.findViewById(R.id.tvProfileDetails);

        view.findViewById(R.id.btnProfileKyc).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.kycVerificationFragment)
        );

        view.findViewById(R.id.btnProfileAuditLog).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.auditLogFragment)
        );

        view.findViewById(R.id.btnProfileAdminDemo).setOnClickListener(v -> {
            DemoSimulatorBottomSheet sheet = new DemoSimulatorBottomSheet();
            sheet.show(getParentFragmentManager(), "DemoSimulatorBottomSheet");
        });

        view.findViewById(R.id.btnProfileLogout).setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });

        observeUser();
    }

    private void observeUser() {
        repository.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user == null) return;

            tvProfileName.setText(user.getNama());
            tvProfileEmail.setText(user.getEmail());

            String badgeText = user.getKategori().toUpperCase() + " • " + user.getStatusVerifikasi();
            tvProfileBadge.setText(badgeText);

            if (user.isVerified()) {
                tvProfileBadge.setBackgroundResource(R.drawable.bg_badge_green);
                tvProfileBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_green));
            } else {
                tvProfileBadge.setBackgroundResource(R.drawable.bg_badge_yellow);
                tvProfileBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_yellow));
            }

            String details = "• NIK: " + (user.getNik() != null ? user.getNik() : "Belum diisi") + "\n"
                    + "• NIM: " + (user.getNim() != null && !user.getNim().isEmpty() ? user.getNim() : "-") + "\n"
                    + "• Umur Akun Terverifikasi: " + user.getAccountAgeDays() + " Hari\n"
                    + "• Pinjaman Lunas: Tier 1 (" + user.getPinjamanLunasTier1Count() + "x) | Tier 2 (" + user.getPinjamanLunasTier2Count() + "x)";
            tvProfileDetails.setText(details);
        });
    }
}
