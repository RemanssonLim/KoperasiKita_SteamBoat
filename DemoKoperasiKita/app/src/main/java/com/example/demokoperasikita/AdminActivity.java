package com.example.demokoperasikita;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.demokoperasikita.network.ApiClient;
import com.example.demokoperasikita.network.SessionStore;
import com.example.demokoperasikita.ui.auth.LoginActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminActivity extends AppCompatActivity {

    private LinearLayout root;
    private ApiClient api;

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private TextView text(String isi, int size, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(isi);
        tv.setTextSize(size);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private View card(LinearLayout isi) {
        com.google.android.material.card.MaterialCardView card =
                new com.google.android.material.card.MaterialCardView(this);

        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(dp(18));
        card.setCardElevation(0);
        card.setStrokeColor(getColor(R.color.kk_border));
        card.setStrokeWidth(dp(1));
        card.setUseCompatPadding(false);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(10), 0, 0);
        card.setLayoutParams(params);
        card.addView(isi);

        return card;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        api = ApiClient.getInstance();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(getColor(R.color.kk_background));
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(28));

        scroll.addView(root);
        setContentView(scroll);

        tampilkanHeader();
        muatData();
    }

    private void tampilkanHeader() {
        TextView eyebrow = text("ADMIN KOPERASI", 10, getColor(R.color.kk_teal), true);
        root.addView(eyebrow);

        TextView judul = text("Panel Pengurus", 24, getColor(R.color.kk_text_primary), true);
        judul.setPadding(0, dp(4), 0, 0);
        root.addView(judul);

        TextView sub = text("Kelola anggota, pesanan, dan dana darurat.", 12,
                getColor(R.color.kk_text_secondary), false);
        root.addView(sub);

        com.google.android.material.button.MaterialButton keluar =
                new com.google.android.material.button.MaterialButton(this);
        keluar.setText("Keluar");
        keluar.setTextSize(12);
        keluar.setAllCaps(false);
        keluar.setBackgroundTintList(getColorStateList(R.color.kk_error_bg));
        keluar.setTextColor(getColor(R.color.kk_error));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        lp.topMargin = dp(12);
        keluar.setLayoutParams(lp);
        keluar.setOnClickListener(v -> {
            SessionStore.clear(this);
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
        root.addView(keluar);
    }

    private void muatData() {
        api.get("/api/v2/bootstrap", result -> {
            if (!result.isSuccess()) {
                Toast.makeText(this, result.error(), Toast.LENGTH_LONG).show();
                return;
            }

            try {
                render(result.body);
            } catch (Exception error) {
                Toast.makeText(this, "Gagal memuat data admin.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void render(JSONObject body) {
        while (root.getChildCount() > 4) {
            root.removeViewAt(4);
        }

        JSONArray members = body.optJSONArray("members");
        JSONArray products = body.optJSONArray("products");
        JSONArray orders = body.optJSONArray("orders");
        JSONArray loans = body.optJSONArray("emergencyLoans");

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.setPadding(0, dp(16), 0, 0);

        tambahStat(stats, "Anggota", members == null ? 0 : members.length());
        tambahStat(stats, "Produk", products == null ? 0 : products.length());
        tambahStat(stats, "Pesanan", orders == null ? 0 : orders.length());
        tambahStat(stats, "Dana Darurat", loans == null ? 0 : loans.length());
        root.addView(stats);

        root.addView(judulSeksi("Pesanan Terbaru"));
        LinearLayout listOrder = new LinearLayout(this);
        listOrder.setOrientation(LinearLayout.VERTICAL);
        listOrder.setPadding(dp(16), dp(6), dp(16), dp(14));

        int batas = Math.min(5, orders == null ? 0 : orders.length());

        for (int i = 0; i < batas; i++) {
            JSONObject order = orders.optJSONObject(i);
            if (order == null) continue;

            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.VERTICAL);
            baris.setPadding(0, dp(6), 0, dp(6));
            baris.addView(text(order.optString("kode", "-"), 12,
                    getColor(R.color.kk_text_primary), true));
            baris.addView(text(
                    order.optString("produk", "-") + " · " + order.optString("pembeli", "-"),
                    11, getColor(R.color.kk_text_secondary), false));
            listOrder.addView(baris);
        }

        root.addView(card(listOrder));

        root.addView(judulSeksi("Dana Darurat"));
        LinearLayout listLoan = new LinearLayout(this);
        listLoan.setOrientation(LinearLayout.VERTICAL);
        listLoan.setPadding(dp(16), dp(6), dp(16), dp(14));

        for (int i = 0; i < (loans == null ? 0 : loans.length()); i++) {
            JSONObject loan = loans.optJSONObject(i);
            if (loan == null) continue;

            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.VERTICAL);
            baris.setPadding(0, dp(8), 0, dp(8));

            baris.addView(text(loan.optString("nama", "-"), 12,
                    getColor(R.color.kk_text_primary), true));
            baris.addView(text(
                    loan.optString("code", "-") + " · Rp"
                            + Math.round(loan.optDouble("principal", 0))
                            + " · " + loan.optString("statusLabel", ""),
                    11, getColor(R.color.kk_text_secondary), false));

            String status = loan.optString("status", "");

            if ("pending".equals(status)) {
                baris.addView(tombolAksi("Setujui", () ->
                        ubahStatus(loan.optLong("id", 0), "approved")));
            } else if ("approved".equals(status)) {
                baris.addView(tombolAksi("Cairkan", () ->
                        ubahStatus(loan.optLong("id", 0), "disbursed")));
            }

            listLoan.addView(baris);
        }

        root.addView(card(listLoan));

        root.addView(judulSeksi("Anggota"));
        LinearLayout listMember = new LinearLayout(this);
        listMember.setOrientation(LinearLayout.VERTICAL);
        listMember.setPadding(dp(16), dp(6), dp(16), dp(14));

        for (int i = 0; i < (members == null ? 0 : members.length()); i++) {
            JSONObject member = members.optJSONObject(i);
            if (member == null) continue;

            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.VERTICAL);
            baris.setPadding(0, dp(6), 0, dp(6));
            baris.addView(text(member.optString("nama", "-"), 12,
                    getColor(R.color.kk_text_primary), true));
            baris.addView(text(member.optString("nim", "-") + " · "
                            + member.optString("statusLabel", ""),
                    11, getColor(R.color.kk_text_secondary), false));
            listMember.addView(baris);
        }

        root.addView(card(listMember));
    }

    private void tambahStat(LinearLayout parent, String label, int angka) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setGravity(Gravity.CENTER);
        kotak.setPadding(dp(6), dp(12), dp(6), dp(12));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        kotak.setLayoutParams(lp);
        kotak.setBackgroundColor(getColor(R.color.kk_mint_light));

        kotak.addView(text(String.valueOf(angka), 20,
                getColor(R.color.kk_teal_dark), true));
        kotak.addView(text(label, 9, getColor(R.color.kk_text_secondary), false));

        parent.addView(kotak);
    }

    private TextView judulSeksi(String judul) {
        TextView tv = text(judul, 16, getColor(R.color.kk_text_primary), true);
        tv.setPadding(0, dp(22), 0, 0);
        return tv;
    }

    private View tombolAksi(String label, Runnable aksi) {
        com.google.android.material.button.MaterialButton tombol =
                new com.google.android.material.button.MaterialButton(this);
        tombol.setText(label);
        tombol.setTextSize(11);
        tombol.setAllCaps(false);
        tombol.setBackgroundTintList(getColorStateList(R.color.kk_teal));
        tombol.setTextColor(Color.WHITE);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
        lp.topMargin = dp(6);
        tombol.setLayoutParams(lp);
        tombol.setOnClickListener(v -> aksi.run());
        return tombol;
    }

    private void ubahStatus(long id, String status) {
        try {
            JSONObject body = new JSONObject();
            body.put("status", status);

            api.put("/api/v2/emergency-loans/" + id + "/status", body, result -> {
                if (!result.isSuccess()) {
                    Toast.makeText(this, result.error(), Toast.LENGTH_LONG).show();
                    return;
                }

                Toast.makeText(this, "Status dana darurat diperbarui.", Toast.LENGTH_SHORT).show();
                muatData();
            });
        } catch (Exception ignored) {
        }
    }
}
