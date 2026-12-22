package com.haikal.gym_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.haikal.gym_app.adapters.DetailLatihanAdapter;
import com.haikal.gym_app.database.DatabaseHelper;
import com.haikal.gym_app.models.DetailLatihan;
import com.haikal.gym_app.models.MasterLatihan;
import com.haikal.gym_app.models.SesiLatihan;
import com.haikal.gym_app.utils.FormatUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RiwayatDetailActivity extends AppCompatActivity {

    private static final String EXTRA_SESI_ID = "SESI_ID";

    private DatabaseHelper db;
    private int sesiId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat_detail);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        db = new DatabaseHelper(this);

        sesiId = getIntent().getIntExtra(EXTRA_SESI_ID, -1);
        if (sesiId == -1) {
            Toast.makeText(this, R.string.sesi_tidak_ditemukan, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        SesiLatihan sesi = db.getSesiById(sesiId);
        if (sesi == null) {
            Toast.makeText(this, R.string.sesi_tidak_ditemukan, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvNamaSesi = findViewById(R.id.tvNamaSesiDetail);
        TextView tvTanggalDetail = findViewById(R.id.tvTanggalDetail);
        TextView tvTotalKalori = findViewById(R.id.tvTotalKalori);
        TextView tvDurasi = findViewById(R.id.tvDurasiDetail);
        TextView tvVolume = findViewById(R.id.tvVolumeDetail);
        TextView tvSet = findViewById(R.id.tvSetDetail);
        TextView tvCatatan = findViewById(R.id.tvCatatanDetail);
        RecyclerView rvDetail = findViewById(R.id.rv_detail);
        TextView tvKosongDetail = findViewById(R.id.tvKosongDetail);

        String nama = sesi.getNamaSesi();
        tvNamaSesi.setText(nama != null && !nama.trim().isEmpty() ? nama : getString(R.string.sesi_default_nama));
        tvTanggalDetail.setText(FormatUtils.tanggalPanjang(sesi.getTanggal()));
        tvTotalKalori.setText(getString(R.string.format_kalori, sesi.getTotalKalori()));
        tvDurasi.setText(getString(R.string.format_menit, sesi.getDurasiTotalMenit()));
        tvVolume.setText(getString(R.string.format_volume, FormatUtils.angka(db.getTotalBebanBySesi(sesiId))));
        tvSet.setText(String.valueOf(db.getTotalSetBySesi(sesiId)));

        String catatan = sesi.getCatatan();
        if (catatan == null || catatan.trim().isEmpty()) {
            tvCatatan.setVisibility(View.GONE);
        } else {
            tvCatatan.setText(catatan);
        }

        List<DetailLatihan> detailList = db.getDetailBySesiId(sesiId);

        Map<Integer, MasterLatihan> masterMap = new HashMap<>();
        for (MasterLatihan master : db.getAllMasterLatihan()) {
            masterMap.put(master.getIdLatihan(), master);
        }

        rvDetail.setLayoutManager(new LinearLayoutManager(this));
        rvDetail.setAdapter(new DetailLatihanAdapter(detailList, masterMap));
        tvKosongDetail.setVisibility(detailList.isEmpty() ? View.VISIBLE : View.GONE);

        findViewById(R.id.btnHapus).setOnClickListener(v -> konfirmasiHapus());
        findViewById(R.id.btnUlangi).setOnClickListener(v -> {
            Intent intent = new Intent(this, MulaiLatihanActivity.class);
            intent.putExtra(MulaiLatihanActivity.EXTRA_ULANG_SESI_ID, sesiId);
            startActivity(intent);
            finish();
        });
    }

    private void konfirmasiHapus() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.hapus_sesi_judul)
                .setMessage(R.string.hapus_sesi_pesan)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.hapus, (d, w) -> {
                    db.deleteSesi(sesiId);
                    Toast.makeText(this, R.string.sesi_dihapus, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        if (db != null) {
            db.close();
            db = null;
        }
        super.onDestroy();
    }
}
