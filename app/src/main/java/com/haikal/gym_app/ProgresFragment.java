package com.haikal.gym_app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.haikal.gym_app.database.DatabaseHelper;
import com.haikal.gym_app.models.CatatanTubuh;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgresFragment extends Fragment {

    private static final String PREFS_NAME = "gym_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String CORAL_HEX = "#FF6B6B";

    // Label sumbu X untuk grafik kalori mingguan.
    private static final String[] LABEL_HARI =
            {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    private TextView tvTotalSesi, tvTotalKalori, tvTotalBeban;
    private BarChart barChartKalori;
    private LineChart lineChartBerat;
    private TextInputLayout etBeratBaru;
    private MaterialButton btnSimpanBerat;

    private DatabaseHelper db;
    private int userId = -1;

    private final DecimalFormat bebanFormat = new DecimalFormat("0.#");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_progres, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());

        tvTotalSesi = view.findViewById(R.id.tvTotalSesi);
        tvTotalKalori = view.findViewById(R.id.tvTotalKalori);
        tvTotalBeban = view.findViewById(R.id.tvTotalBeban);
        barChartKalori = view.findViewById(R.id.barChartKalori);
        lineChartBerat = view.findViewById(R.id.lineChartBerat);
        etBeratBaru = view.findViewById(R.id.etBeratBaru);
        btnSimpanBerat = view.findViewById(R.id.btnSimpanBerat);

        btnSimpanBerat.setOnClickListener(v -> simpanBerat());

        loadData();
    }

    /**
     * Muat ringkasan angka dan refresh kedua grafik.
     */
    private void loadData() {
        if (db == null) {
            return;
        }

        SharedPreferences prefs = requireContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        int totalSesi = 0;
        int totalKalori = 0;
        double totalBeban = 0;

        if (userId != -1) {
            totalSesi = db.getTotalSesiLatihan(userId);
            totalKalori = db.getTotalKalori(userId);
            totalBeban = db.getTotalBeban(userId);
        }

        tvTotalSesi.setText(String.valueOf(totalSesi));
        tvTotalKalori.setText(String.valueOf(totalKalori));
        tvTotalBeban.setText(bebanFormat.format(totalBeban));

        setupBarChart();
        setupLineChart();
    }

    /**
     * Grafik batang kalori 7 hari terakhir.
     */
    private void setupBarChart() {
        List<Integer> kaloriMingguan = db.getKaloriMingguan(userId);

        ArrayList<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < kaloriMingguan.size(); i++) {
            entries.add(new BarEntry(i, kaloriMingguan.get(i)));
        }

        BarDataSet barDataSet = new BarDataSet(entries, "Kalori");
        barDataSet.setColor(Color.parseColor(CORAL_HEX));
        barDataSet.setValueTextSize(10f);
        barDataSet.setValueTextColor(
                ContextCompat.getColor(requireContext(), R.color.text_muted));

        BarData barData = new BarData(barDataSet);
        barData.setBarWidth(0.55f);

        barChartKalori.setData(barData);
        barChartKalori.setDrawGridBackground(false);
        barChartKalori.getDescription().setEnabled(false);
        barChartKalori.getAxisRight().setEnabled(false);
        barChartKalori.getLegend().setEnabled(false);
        barChartKalori.setTouchEnabled(false);
        barChartKalori.setScaleEnabled(false);
        barChartKalori.setFitBars(true);
        barChartKalori.setExtraOffsets(8f, 12f, 8f, 8f);

        XAxis xAxis = barChartKalori.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, false);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(LABEL_HARI));
        xAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
        xAxis.setTextSize(10f);

        YAxis leftAxis = barChartKalori.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawAxisLine(false);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(ContextCompat.getColor(requireContext(), R.color.divider));
        leftAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
        leftAxis.setTextSize(10f);

        barChartKalori.invalidate();
        barChartKalori.animateY(800);
    }

    /**
     * Grafik garis progres berat badan.
     */
    private void setupLineChart() {
        List<CatatanTubuh> catatanList = db.getAllCatatanTubuh(userId);

        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < catatanList.size(); i++) {
            CatatanTubuh catatan = catatanList.get(i);
            entries.add(new Entry(i, (float) catatan.getBeratBadan()));
            labels.add(formatTanggalChart(catatan.getTanggal()));
        }

        lineChartBerat.setNoDataText(getString(R.string.belum_ada_data_berat));
        lineChartBerat.setNoDataTextColor(
                ContextCompat.getColor(requireContext(), R.color.text_muted));
        lineChartBerat.getDescription().setEnabled(false);
        lineChartBerat.getAxisRight().setEnabled(false);
        lineChartBerat.getLegend().setEnabled(false);
        lineChartBerat.setDrawGridBackground(false);
        lineChartBerat.setTouchEnabled(false);
        lineChartBerat.setScaleEnabled(false);
        lineChartBerat.setExtraOffsets(8f, 12f, 8f, 12f);

        XAxis xAxis = lineChartBerat.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
        xAxis.setTextSize(10f);

        YAxis leftAxis = lineChartBerat.getAxisLeft();
        leftAxis.setDrawAxisLine(false);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(ContextCompat.getColor(requireContext(), R.color.divider));
        leftAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
        leftAxis.setTextSize(10f);

        if (entries.isEmpty()) {
            lineChartBerat.clear();
            return;
        }

        xAxis.setLabelCount(Math.max(1, Math.min(labels.size(), 6)), false);

        LineDataSet lineDataSet = new LineDataSet(entries, "Berat Badan");
        lineDataSet.setColor(Color.parseColor(CORAL_HEX));
        lineDataSet.setLineWidth(3f);
        lineDataSet.setCircleRadius(4f);
        lineDataSet.setCircleColor(Color.parseColor(CORAL_HEX));
        lineDataSet.setCircleHoleColor(Color.WHITE);
        lineDataSet.setValueTextSize(10f);
        lineDataSet.setValueTextColor(
                ContextCompat.getColor(requireContext(), R.color.text_muted));
        lineDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        lineDataSet.setDrawFilled(true);
        lineDataSet.setFillColor(
                ContextCompat.getColor(requireContext(), R.color.coral_soft));
        lineDataSet.setFillAlpha(180);

        lineChartBerat.setData(new LineData(lineDataSet));
        lineChartBerat.invalidate();
        lineChartBerat.animateX(800);
    }

    /**
     * Validasi input, simpan catatan berat, lalu refresh seluruh data.
     */
    private void simpanBerat() {
        if (userId == -1) {
            Toast.makeText(requireContext(),
                    R.string.error_user_tidak_ditemukan, Toast.LENGTH_SHORT).show();
            return;
        }

        etBeratBaru.setError(null);

        EditText input = etBeratBaru.getEditText();
        String text = input != null ? input.getText().toString().trim() : "";

        if (text.isEmpty()) {
            etBeratBaru.setError(getString(R.string.error_berat_kosong));
            return;
        }

        double berat;
        try {
            berat = Double.parseDouble(text.replace(',', '.'));
        } catch (NumberFormatException e) {
            etBeratBaru.setError(getString(R.string.error_berat_invalid));
            return;
        }

        if (berat <= 0 || berat > 500) {
            etBeratBaru.setError(getString(R.string.error_berat_invalid));
            return;
        }

        String tanggal = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(new Date());

        CatatanTubuh catatan = new CatatanTubuh(0, userId, tanggal, berat);
        long result = db.insertCatatanTubuh(catatan);

        if (result == -1) {
            Toast.makeText(requireContext(),
                    R.string.error_simpan_berat, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(requireContext(),
                R.string.berat_tersimpan, Toast.LENGTH_SHORT).show();

        if (input != null) {
            input.setText("");
        }

        loadData();
    }

    /**
     * Format tanggal grafik: yyyy-MM-dd -> dd/MM.
     */
    private String formatTanggalChart(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "-";
        }

        String value = raw.trim();
        String datePart = value.length() >= 10 ? value.substring(0, 10) : value;

        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(datePart);
            if (date != null) {
                return new SimpleDateFormat("dd/MM", Locale.US).format(date);
            }
        } catch (ParseException ignored) {
            // Tampilkan nilai asli kalau format tanggal tidak dikenali.
        }

        return value;
    }

    @Override
    public void onDestroyView() {
        if (db != null) {
            db.close();
            db = null;
        }

        tvTotalSesi = null;
        tvTotalKalori = null;
        tvTotalBeban = null;
        barChartKalori = null;
        lineChartBerat = null;
        etBeratBaru = null;
        btnSimpanBerat = null;

        super.onDestroyView();
    }
}
