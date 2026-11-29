package com.example.demokoperasikita.ui.marketplace;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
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

public class AddItemFragment extends Fragment {

    private KoperasiDemoRepository repository;
    private EditText etItemTitle, etItemDesc, etItemPrice;
    private RadioGroup rgCategory;
    private CheckBox cbIsFestival;
    private MaterialButton btnPickProductImage, btnSubmitAddItem;

    private Uri productImageUri;

    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    productImageUri = uri;
                    btnPickProductImage.setText("✓ Foto Produk Dipilih");
                    btnPickProductImage.setStrokeColorResource(R.color.status_green);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_item, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = KoperasiDemoRepository.getInstance();

        etItemTitle = view.findViewById(R.id.etItemTitle);
        etItemDesc = view.findViewById(R.id.etItemDesc);
        etItemPrice = view.findViewById(R.id.etItemPrice);
        rgCategory = view.findViewById(R.id.rgCategory);
        cbIsFestival = view.findViewById(R.id.cbIsFestival);
        btnPickProductImage = view.findViewById(R.id.btnPickProductImage);
        btnSubmitAddItem = view.findViewById(R.id.btnSubmitAddItem);

        btnPickProductImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnSubmitAddItem.setOnClickListener(v -> handleSubmit());
    }

    private void handleSubmit() {
        String title = etItemTitle.getText().toString().trim();
        String desc = etItemDesc.getText().toString().trim();
        String priceStr = etItemPrice.getText().toString().trim();

        if (title.isEmpty() || desc.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(requireContext(), "Harap isi judul, deskripsi, dan harga.", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);
        String category = "Produk & Makanan Harian";
        String rentalUnit = "";

        int checkedId = rgCategory.getCheckedRadioButtonId();
        if (checkedId == R.id.rbCatJasa) {
            category = "Jasa & Skill";
        } else if (checkedId == R.id.rbCatPreloved) {
            category = "Barang Bekas (Preloved)";
        } else if (checkedId == R.id.rbCatRental) {
            category = "Sewa Alat (P2P Rental)";
            rentalUnit = "HARI";
        }

        boolean isFestival = cbIsFestival.isChecked();
        String imgUri = (productImageUri != null) ? productImageUri.toString() : null;

        repository.addMarketplaceItem(title, desc, price, category, isFestival, rentalUnit, imgUri);

        Toast.makeText(requireContext(), "Lapak berhasil ditayangkan di Marketplace!", Toast.LENGTH_SHORT).show();
        Navigation.findNavController(requireView()).navigateUp();
    }
}
