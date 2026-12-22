package com.haikal.gym_app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.haikal.gym_app.database.DatabaseHelper;
import com.haikal.gym_app.models.SesiLatihan;
import com.haikal.gym_app.models.User;
import com.haikal.gym_app.utils.SharedPrefsHelper;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    // SharedPreferences
    private static final String PREFS_NAME = "gym_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAMA_USER = "nama_user";

    private TextView tvGreeting, tvTotalKcal, tvDurasi, tvKalori, tvBeban;
    private PieChart pieChart;

    private DatabaseHelper db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());

        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvTotalKcal = view.findViewById(R.id.tvTotalKcal);
        tvDurasi = view.findViewById(R.id.tvDurasi);
        tvKalori = view.findViewById(R.id.tvKalori);
        tvBeban = view.findViewById(R.id.tvBeban);
        pieChart = view.findViewById(R.id.pieChart);

        view.findViewById(R.id.ivNotification).setOnClickListener(v -> tampilkanPengingat());

        loadUserGreeting();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Data ikut ter-refresh setelah kembali dari MulaiLatihanActivity.
        if (db != null) {
            loadDashboardData();
        }
    }

    private void loadUserGreeting() {
        SharedPreferences prefs = requireContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        String nama = prefs.getString(KEY_NAMA_USER, "User");
        if (nama == null || nama.trim().isEmpty()) {
            nama = "User";
        }

        tvGreeting.setText(getString(R.string.greeting_format, nama));
    }

    /** Pengingat singkat: target mingguan dan streak latihan. */
    private void tampilkanPengingat() {
        if (db == null) {
            return;
        }
        int userId = SharedPrefsHelper.getUserId(requireContext());
        User user = userId != -1 ? db.getUserById(userId) : null;
        if (user == null) {
            return;
        }

        int streak = db.getStreakHari(userId);
        String pesan;
        if (user.getTargetMingguan() > 0) {
            pesan = getString(R.string.pengingat_target_format,
                    db.getSesiMingguIni(userId), user.getTargetMingguan(), streak);
        } else {
            pesan = getString(R.string.pengingat_tanpa_target_format, streak);
        }
        Toast.makeText(requireContext(), pesan, Toast.LENGTH_LONG).show();
    }

    private void loadDashboardData() {
        int userId = SharedPrefsHelper.getUserId(requireContext());

        int totalDurasi = 0;
        int totalKalori = 0;
        double totalBeban = 0;
        float[] distribusi = new float[3];

        if (userId != -1) {
            List<SesiLatihan> semuaSesi = db.getAllSesiLatihan(userId);

            for (SesiLatihan sesi : semuaSesi) {
                if (!isToday(sesi.getTanggal())) {
                    continue;
                }

                totalDurasi += sesi.getDurasiTotalMenit();
                totalKalori += sesi.getTotalKalori();
                totalBeban += db.getTotalBebanBySesi(sesi.getIdSesi());
            }
            distribusi = db.getDistribusiKaloriHariIni(userId);
        }

        tvDurasi.setText(totalDurasi + " min");
        tvKalori.setText(totalKalori + " kkal");

        DecimalFormat bebanFormat = new DecimalFormat("0.#");
        tvBeban.setText(bebanFormat.format(totalBeban) + " kg");

        setupPieChart(totalKalori, distribusi);
    }

    private void setupPieChart(int kaloriHariIni, float[] distribusi) {
        tvTotalKcal.setText(String.valueOf(kaloriHariIni));

        float jumlah = distribusi[0] + distribusi[1] + distribusi[2];
        if (kaloriHariIni > 0 && jumlah <= 0) {
            distribusi[1] = kaloriHariIni; // sesi tanpa rincian dianggap latihan beban
        }

        int[] warna = {
                ContextCompat.getColor(requireContext(), R.color.coral),
                ContextCompat.getColor(requireContext(), R.color.coral_light),
                ContextCompat.getColor(requireContext(), R.color.coral_pale)
        };
        String[] label = {"Cardio", "Strength", "Running"};

        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            if (distribusi[i] > 0) {
                entries.add(new PieEntry(distribusi[i], label[i]));
                colors.add(warna[i]);
            }
        }
        if (entries.isEmpty()) {
            // Belum ada latihan hari ini: tampilkan cincin kosong.
            entries.add(new PieEntry(1f, ""));
            colors.add(ContextCompat.getColor(requireContext(), R.color.coral_soft));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(entries.size() > 1 ? 4f : 0f);
        dataSet.setSelectionShift(0f);
        dataSet.setDrawValues(false);

        PieData data = new PieData(dataSet);

        pieChart.setUsePercentValues(false);
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setEnabled(false);
        pieChart.setDrawEntryLabels(false);
        pieChart.setDrawCenterText(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(ContextCompat.getColor(requireContext(), R.color.white));
        pieChart.setHoleRadius(72f);
        pieChart.setTransparentCircleRadius(78f);
        pieChart.setTransparentCircleColor(Color.WHITE);
        pieChart.setTransparentCircleAlpha(0);
        pieChart.setRotationEnabled(false);
        pieChart.setHighlightPerTapEnabled(false);
        pieChart.setTouchEnabled(false);
        pieChart.setExtraOffsets(0f, 0f, 0f, 0f);
        pieChart.setData(data);
        pieChart.invalidate();
        pieChart.animateY(900, Easing.EaseOutQuad);
    }

    private boolean isToday(String tanggal) {
        if (tanggal == null) {
            return false;
        }

        String value = tanggal.trim();
        if (value.isEmpty()) {
            return false;
        }

        String todayIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        if (value.startsWith(todayIso)) {
            return true;
        }

        String[] patterns = {"dd/MM/yyyy", "dd-MM-yyyy", "yyyy/MM/dd", "d MMM yyyy"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat parser = new SimpleDateFormat(pattern, Locale.US);
                parser.setLenient(false);

                Date parsed = parser.parse(value);
                if (parsed == null) {
                    continue;
                }

                Calendar today = Calendar.getInstance();
                Calendar target = Calendar.getInstance();
                target.setTime(parsed);

                if (today.get(Calendar.YEAR) == target.get(Calendar.YEAR)
                        && today.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)) {
                    return true;
                }
            } catch (ParseException ignored) {

            }
        }

        return false;
    }

    @Override
    public void onDestroyView() {
        if (db != null) {
            db.close();
            db = null;
        }
        super.onDestroyView();
    }
}
