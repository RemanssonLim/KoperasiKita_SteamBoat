package com.example.demokoperasikita.ui.wallet;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;
import com.google.android.material.button.MaterialButton;

public class TopUpFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private EditText etTopUpAmount;
    private MaterialButton btnPickTopUpProof, btnSubmitTopUp;

    private Uri topUpProofUri;

    private final ActivityResultLauncher<String> pickProofLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    topUpProofUri = uri;
                    btnPickTopUpProof.setText("✓ Bukti Transfer Dipilih");
                    btnPickTopUpProof.setStrokeColorResource(R.color.status_green);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_top_up, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        etTopUpAmount = view.findViewById(R.id.etTopUpAmount);
        btnPickTopUpProof = view.findViewById(R.id.btnPickTopUpProof);
        btnSubmitTopUp = view.findViewById(R.id.btnSubmitTopUp);

        btnPickTopUpProof.setOnClickListener(v -> pickProofLauncher.launch("image/*"));
        btnSubmitTopUp.setOnClickListener(v -> handleSubmitTopUp());
    }

    private void handleSubmitTopUp() {
        String amountStr = etTopUpAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), "Harap masukkan nominal Top-Up.", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        if (amount < 10000) {
            Toast.makeText(requireContext(), "Nominal minimal Top-Up adalah Rp 10.000.", Toast.LENGTH_SHORT).show();
            return;
        }

        String proof = (topUpProofUri != null) ? topUpProofUri.toString() : "proof_topup_demo.jpg";
        repository.submitTopUp(amount, proof);

        Toast.makeText(requireContext(), "Pengajuan Top-Up dikirim! Gunakan Panel Control Demo untuk menyetujui.", Toast.LENGTH_LONG).show();
        Navigation.findNavController(requireView()).navigateUp();
    }
}
