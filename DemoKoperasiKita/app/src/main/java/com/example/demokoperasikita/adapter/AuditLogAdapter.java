package com.example.demokoperasikita.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demokoperasikita.R;
import com.example.demokoperasikita.model.AuditLog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AuditLogAdapter extends
        RecyclerView.Adapter<AuditLogAdapter.ViewHolder> {

    private final List<AuditLog> logs =
            new ArrayList<>();

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat(
                    "dd MMM yyyy - HH:mm:ss",
                    Locale.forLanguageTag("id-ID")
            );

    // =====================================
    // UPDATE DATA
    // =====================================

    public void setLogs(List<AuditLog> newLogs) {

        logs.clear();

        if (newLogs != null) {

            for (AuditLog log : newLogs) {

                if (log != null) {

                    logs.add(log);
                }
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_audit_log,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    // =====================================
    // BIND DATA
    // =====================================

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        AuditLog log = logs.get(position);

        holder.tvLogAction.setText(
                formatAction(log.getAction())
        );

        holder.tvLogActor.setText(
                "Pelaku: " + safeText(
                        log.getActor(),
                        "Tidak diketahui"
                )
        );

        holder.tvLogDetail.setText(
                safeText(
                        log.getDetail(),
                        "Tidak ada detail aktivitas."
                )
        );

        holder.tvLogTime.setText(
                dateFormat.format(
                        new Date(log.getTimestamp())
                )
        );

        String category =
                getActorCategory(log.getActor());

        // STYLE BERDASARKAN PELAKU

        if ("ADMIN".equals(category)) {

            holder.tvLogCategory.setText("Admin");

            holder.tvLogCategory.setBackgroundResource(
                    R.drawable.bg_badge_yellow
            );

            holder.tvLogCategory.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_pending
                    )
            );

            holder.ivAuditIcon.setImageResource(
                    android.R.drawable.ic_menu_manage
            );

        } else if ("SYSTEM".equals(category)) {

            holder.tvLogCategory.setText("Sistem");

            holder.tvLogCategory.setBackgroundResource(
                    R.drawable.bg_kk_info
            );

            holder.tvLogCategory.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_teal
                    )
            );

            holder.ivAuditIcon.setImageResource(
                    R.drawable.ic_koperasikita_logo
            );

        } else {

            holder.tvLogCategory.setText("Lainnya");

            holder.tvLogCategory.setBackgroundResource(
                    R.drawable.bg_kk_info
            );

            holder.tvLogCategory.setTextColor(
                    ContextCompat.getColor(
                            holder.itemView.getContext(),
                            R.color.kk_teal
                    )
            );

            holder.ivAuditIcon.setImageResource(
                    R.drawable.ic_profile
            );
        }
    }

    // =====================================
    // KATEGORI PELAKU
    // =====================================

    public static String getActorCategory(
            String actor
    ) {

        if (actor == null) {

            return "OTHER";
        }

        String normalized = actor.trim()
                .toUpperCase(Locale.ROOT);

        String[] tokens =
                normalized.split("[^A-Z0-9]+");

        for (String token : tokens) {

            if ("ADMIN".equals(token)) {

                return "ADMIN";
            }
        }

        for (String token : tokens) {

            if ("SYSTEM".equals(token)
                    || "SISTEM".equals(token)
                    || "CRON".equals(token)
                    || "AUTO".equals(token)) {

                return "SYSTEM";
            }
        }

        return "OTHER";
    }

    // =====================================
    // FORMAT NAMA AKTIVITAS
    // =====================================

    public static String formatAction(
            String action
    ) {

        if (action == null
                || action.trim().isEmpty()) {

            return "Aktivitas Sistem";
        }

        String readable = action.trim()
                .replace("_", " ")
                .toLowerCase(Locale.ROOT);

        String[] words =
                readable.split("\\s+");

        StringBuilder result =
                new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) continue;

            if (result.length() > 0) {

                result.append(" ");
            }

            if ("kyc".equals(word)
                    || "otp".equals(word)
                    || "nik".equals(word)
                    || "nim".equals(word)) {

                result.append(
                        word.toUpperCase(Locale.ROOT)
                );

            } else {

                result.append(
                        Character.toUpperCase(
                                word.charAt(0)
                        )
                );

                result.append(
                        word.substring(1)
                );
            }
        }

        return result.toString();
    }

    private String safeText(
            String value,
            String fallback
    ) {

        return value == null
                || value.trim().isEmpty()

                ? fallback
                : value;
    }

    @Override
    public int getItemCount() {

        return logs.size();
    }

    // =====================================
    // VIEW HOLDER
    // =====================================

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvLogAction;
        TextView tvLogActor;
        TextView tvLogDetail;
        TextView tvLogTime;
        TextView tvLogCategory;

        ImageView ivAuditIcon;

        public ViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            tvLogAction = itemView.findViewById(
                    R.id.tvLogAction
            );

            tvLogActor = itemView.findViewById(
                    R.id.tvLogActor
            );

            tvLogDetail = itemView.findViewById(
                    R.id.tvLogDetail
            );

            tvLogTime = itemView.findViewById(
                    R.id.tvLogTime
            );

            tvLogCategory = itemView.findViewById(
                    R.id.tvLogCategory
            );

            ivAuditIcon = itemView.findViewById(
                    R.id.ivAuditIcon
            );
        }
    }
}