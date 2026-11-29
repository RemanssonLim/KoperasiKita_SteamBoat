package com.example.demokoperasikita.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.adapter.AuditLogAdapter;
import com.example.demokoperasikita.repository.KoperasiDemoRepository;

public class AuditLogFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_audit_log, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvAuditLogs = view.findViewById(R.id.rvAuditLogs);
        rvAuditLogs.setLayoutManager(new LinearLayoutManager(requireContext()));

        AuditLogAdapter adapter = new AuditLogAdapter();
        rvAuditLogs.setAdapter(adapter);

        KoperasiDemoRepository.getInstance().getAuditLogs().observe(getViewLifecycleOwner(), adapter::setLogs);
    }
}
