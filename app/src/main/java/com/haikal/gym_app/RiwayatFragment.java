package com.haikal.gym_app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.haikal.gym_app.adapters.RiwayatAdapter;
import com.haikal.gym_app.database.DatabaseHelper;
import com.haikal.gym_app.models.SesiLatihan;

import java.util.ArrayList;
import java.util.List;

public class RiwayatFragment extends Fragment {

    private static final String PREFS_NAME = "gym_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String EXTRA_SESI_ID = "SESI_ID";

    private RecyclerView rvRiwayat;
    private TextView tvKosong;
    private RiwayatAdapter adapter;
    private DatabaseHelper db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_riwayat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());

        rvRiwayat = view.findViewById(R.id.rv_riwayat);
        tvKosong = view.findViewById(R.id.tv_kosong);

        adapter = new RiwayatAdapter(new ArrayList<>(), sesi -> {
            Intent intent = new Intent(requireContext(), RiwayatDetailActivity.class);
            intent.putExtra(EXTRA_SESI_ID, sesi.getIdSesi());
            startActivity(intent);
        });

        rvRiwayat.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRiwayat.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();

        // Refresh saat kembali dari halaman detail atau setelah menambah latihan.
        loadRiwayat();
    }

    private void loadRiwayat() {
        if (db == null || adapter == null) {
            return;
        }

        SharedPreferences prefs = requireContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int userId = prefs.getInt(KEY_USER_ID, -1);

        List<SesiLatihan> data;
        if (userId != -1) {
            data = db.getAllSesiLatihan(userId);
        } else {
            data = new ArrayList<>();
        }

        adapter.setData(data);
        tvKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        if (db != null) {
            db.close();
            db = null;
        }
        rvRiwayat = null;
        tvKosong = null;
        adapter = null;
        super.onDestroyView();
    }
}
