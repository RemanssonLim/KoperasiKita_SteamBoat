    package com.example.demokoperasikita.ui.wallet;

    import android.os.Bundle;
    import android.view.LayoutInflater;
    import android.view.View;
    import android.view.ViewGroup;
    import android.widget.EditText;
    import android.widget.Toast;

    import androidx.annotation.NonNull;
    import androidx.annotation.Nullable;
    import androidx.fragment.app.Fragment;
    import androidx.navigation.Navigation;

    import com.example.demokoperasikita.R;
    import com.example.demokoperasikita.repository.KoperasiDemoRepository;

    public class WithdrawFragment extends Fragment {

        private KoperasiDemoRepository repository;
        private EditText etWithdrawAmount, etBankName, etAccountNumber;

        @Nullable
        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            return inflater.inflate(R.layout.fragment_withdraw, container, false);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            repository = KoperasiDemoRepository.getInstance();

            etWithdrawAmount = view.findViewById(R.id.etWithdrawAmount);
            etBankName = view.findViewById(R.id.etBankName);
            etAccountNumber = view.findViewById(R.id.etAccountNumber);

            view.findViewById(R.id.btnSubmitWithdraw).setOnClickListener(v -> handleSubmitWithdraw());
        }

        private void handleSubmitWithdraw() {
            String amountStr = etWithdrawAmount.getText().toString().trim();
            String bank = etBankName.getText().toString().trim();
            String acc = etAccountNumber.getText().toString().trim();

            if (amountStr.isEmpty() || bank.isEmpty() || acc.isEmpty()) {
                Toast.makeText(requireContext(), "Harap lengkapi semua kolom penarikan.", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(requireContext(), "Nominal penarikan harus lebih dari 0.", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = repository.submitWithdraw(amount, bank, acc);
            if (success) {
                Toast.makeText(requireContext(), "Pengajuan Penarikan dikirim! Menunggu persetujuan Admin.", Toast.LENGTH_LONG).show();
                Navigation.findNavController(requireView()).navigateUp();
            } else {
                Toast.makeText(requireContext(), "Saldo Aktif Anda tidak mencukupi untuk penarikan ini.", Toast.LENGTH_SHORT).show();
            }
        }
    }
