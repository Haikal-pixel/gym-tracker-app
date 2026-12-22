package com.haikal.gym_app;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.haikal.gym_app.database.DatabaseHelper;
import com.haikal.gym_app.models.DetailLatihan;
import com.haikal.gym_app.models.MasterLatihan;
import com.haikal.gym_app.models.SesiLatihan;
import com.haikal.gym_app.utils.CalorieCalculator;
import com.haikal.gym_app.utils.ExerciseCatalog;
import com.haikal.gym_app.utils.FormatUtils;
import com.haikal.gym_app.utils.SharedPrefsHelper;
import com.haikal.gym_app.utils.WorkoutTemplates;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class MulaiLatihanActivity extends AppCompatActivity {

    /** Isi form dengan latihan dari sesi lama ("Ulangi latihan ini"). */
    public static final String EXTRA_ULANG_SESI_ID = "ULANG_SESI_ID";

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private TextInputLayout tilTanggal, tilDurasi;
    private EditText etNamaSesi, etTanggal, etDurasi, etCatatan;
    private LinearLayout containerLatihan;
    private TextView tvEmptyLatihan, tvRestTimer;
    private MaterialButton btnTimer, btnSimpan;
    private Chronometer chronoSesi;

    private DatabaseHelper db;
    private int userId = -1;
    private boolean isSaving = false;
    private double beratBadan = 70; // dipakai untuk estimasi kalori

    private List<MasterLatihan> masterList = new ArrayList<>();
    private final List<LatihanForm> forms = new ArrayList<>();

    // Timer sesi
    private boolean timerJalan = false;
    private long timerElapsedMs = 0;

    // Timer istirahat
    private CountDownTimer restTimer;

    /** Satu kartu latihan di form beserta set-setnya. */
    private static class LatihanForm {
        final MasterLatihan master;
        final boolean kardio;
        View card;
        LinearLayout containerSet;
        List<DetailLatihan> terakhir = new ArrayList<>();

        LatihanForm(MasterLatihan master) {
            this.master = master;
            this.kardio = master.isKardio();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mulai_latihan);

        // Layar tidak mati selama sesi latihan berlangsung.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        db = new DatabaseHelper(this);
        userId = SharedPrefsHelper.getUserId(this);

        bindViews();
        masterList = db.getAllMasterLatihan();

        if (userId != -1) {
            double terbaru = db.getBeratTerbaru(userId);
            if (terbaru > 0) {
                beratBadan = terbaru;
            }
        }

        setDefaultDate();
        setupListeners();
        setupBackHandler();

        int ulangId = getIntent().getIntExtra(EXTRA_ULANG_SESI_ID, -1);
        if (ulangId != -1) {
            muatDariSesi(ulangId);
        }
        updateEmptyState();
    }

    private void bindViews() {
        tilTanggal = findViewById(R.id.tilTanggal);
        tilDurasi = findViewById(R.id.tilDurasi);

        etNamaSesi = findViewById(R.id.etNamaSesi);
        etTanggal = findViewById(R.id.etTanggal);
        etDurasi = findViewById(R.id.etDurasi);
        etCatatan = findViewById(R.id.etCatatan);

        chronoSesi = findViewById(R.id.chronoSesi);
        btnTimer = findViewById(R.id.btnTimer);

        containerLatihan = findViewById(R.id.container_latihan);
        tvEmptyLatihan = findViewById(R.id.tvEmptyLatihan);
        tvRestTimer = findViewById(R.id.tvRestTimer);
        btnSimpan = findViewById(R.id.btnSimpan);
    }

    private void setDefaultDate() {
        String today = new SimpleDateFormat(DATE_PATTERN, Locale.US).format(new Date());
        etTanggal.setText(today);
    }

    private void setupListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        View.OnClickListener dateClickListener = v -> showDatePicker();
        etTanggal.setOnClickListener(dateClickListener);
        tilTanggal.setOnClickListener(dateClickListener);

        btnTimer.setOnClickListener(v -> toggleTimer());

        findViewById(R.id.btnTemplate).setOnClickListener(v -> tampilkanDialogTemplate());
        findViewById(R.id.btnTambahLatihan).setOnClickListener(v -> tampilkanDialogPilihLatihan());

        findViewById(R.id.btnRest30).setOnClickListener(v -> mulaiRest(30));
        findViewById(R.id.btnRest60).setOnClickListener(v -> mulaiRest(60));
        findViewById(R.id.btnRest90).setOnClickListener(v -> mulaiRest(90));
        findViewById(R.id.btnRest120).setOnClickListener(v -> mulaiRest(120));
        findViewById(R.id.btnRestStop).setOnClickListener(v -> hentikanRest(true));

        btnSimpan.setOnClickListener(v -> simpanLatihan());
    }

    /** Konfirmasi sebelum keluar kalau ada latihan yang sudah diisi. */
    private void setupBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (forms.isEmpty() || isSaving) {
                    finish();
                    return;
                }
                new MaterialAlertDialogBuilder(MulaiLatihanActivity.this)
                        .setTitle(R.string.buang_latihan_judul)
                        .setMessage(R.string.buang_latihan_pesan)
                        .setNegativeButton(R.string.lanjut_latihan, null)
                        .setPositiveButton(R.string.buang, (d, w) -> finish())
                        .show();
            }
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        // Buka picker pada tanggal yang sedang terisi.
        String current = etTanggal.getText().toString().trim();
        try {
            Date parsed = new SimpleDateFormat(DATE_PATTERN, Locale.US).parse(current);
            if (parsed != null) {
                calendar.setTime(parsed);
            }
        } catch (ParseException ignored) {
            // Kalau tanggal tidak valid, pakai tanggal hari ini.
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(Calendar.YEAR, year);
                    selected.set(Calendar.MONTH, month);
                    selected.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    String formatted = new SimpleDateFormat(DATE_PATTERN, Locale.US)
                            .format(selected.getTime());
                    etTanggal.setText(formatted);
                    tilTanggal.setError(null);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    // ------------------------------------------------------------------
    // Timer sesi & timer istirahat
    // ------------------------------------------------------------------

    private void toggleTimer() {
        if (!timerJalan) {
            chronoSesi.setBase(SystemClock.elapsedRealtime() - timerElapsedMs);
            chronoSesi.start();
            timerJalan = true;
            btnTimer.setText(R.string.timer_stop);
        } else {
            hentikanTimer(true);
        }
    }

    /** Hentikan stopwatch sesi; kalau isiDurasi true, durasi diisi otomatis dari waktu berjalan. */
    private void hentikanTimer(boolean isiDurasi) {
        if (!timerJalan) {
            return;
        }
        chronoSesi.stop();
        timerElapsedMs = SystemClock.elapsedRealtime() - chronoSesi.getBase();
        timerJalan = false;
        btnTimer.setText(R.string.timer_lanjut);

        if (isiDurasi) {
            int menit = (int) Math.max(1, Math.round(timerElapsedMs / 60000.0));
            etDurasi.setText(String.valueOf(menit));
            tilDurasi.setError(null);
        }
    }

    private void mulaiRest(int detik) {
        hentikanRest(false);
        restTimer = new CountDownTimer(detik * 1000L, 250) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvRestTimer.setText(formatWaktu((millisUntilFinished + 999) / 1000));
            }

            @Override
            public void onFinish() {
                restTimer = null;
                tvRestTimer.setText(R.string.rest_selesai);
                Toast.makeText(MulaiLatihanActivity.this,
                        R.string.rest_selesai_toast, Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    private void hentikanRest(boolean resetTeks) {
        if (restTimer != null) {
            restTimer.cancel();
            restTimer = null;
        }
        if (resetTeks) {
            tvRestTimer.setText(R.string.rest_default);
        }
    }

    private String formatWaktu(long detik) {
        return String.format(Locale.US, "%02d:%02d", detik / 60, detik % 60);
    }

    // ------------------------------------------------------------------
    // Template & pilih latihan
    // ------------------------------------------------------------------

    private Map<String, MasterLatihan> mapMasterByNama() {
        Map<String, MasterLatihan> map = new HashMap<>();
        for (MasterLatihan m : masterList) {
            map.put(m.getNamaLatihan(), m);
        }
        return map;
    }

    private Map<Integer, MasterLatihan> mapMasterById() {
        Map<Integer, MasterLatihan> map = new HashMap<>();
        for (MasterLatihan m : masterList) {
            map.put(m.getIdLatihan(), m);
        }
        return map;
    }

    private void tampilkanDialogTemplate() {
        if (masterList.isEmpty()) {
            Toast.makeText(this, R.string.error_master_kosong, Toast.LENGTH_SHORT).show();
            return;
        }

        final List<WorkoutTemplates.Template> templates = WorkoutTemplates.getAll();
        String[] judul = new String[templates.size()];
        for (int i = 0; i < templates.size(); i++) {
            WorkoutTemplates.Template t = templates.get(i);
            judul[i] = t.nama + " — " + t.deskripsi;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pilih_template)
                .setItems(judul, (dialog, which) -> terapkanTemplate(templates.get(which)))
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    private void terapkanTemplate(WorkoutTemplates.Template template) {
        Map<String, MasterLatihan> byNama = mapMasterByNama();

        for (WorkoutTemplates.Item item : template.items) {
            MasterLatihan master = byNama.get(item.namaLatihan);
            if (master == null) {
                continue; // latihan tidak ada di master, lewati
            }

            LatihanForm form = tambahLatihan(master);
            for (int i = 0; i < item.jumlahSet; i++) {
                if (form.kardio) {
                    tambahSet(form, DetailLatihan.TIPE_NORMAL, String.valueOf(item.reps), "");
                } else {
                    tambahSet(form, DetailLatihan.TIPE_NORMAL, "", String.valueOf(item.reps));
                }
            }
        }

        if (etNamaSesi.getText().toString().trim().isEmpty()) {
            etNamaSesi.setText(template.nama);
        }
        updateEmptyState();
    }

    private void tampilkanDialogPilihLatihan() {
        if (masterList.isEmpty()) {
            Toast.makeText(this, R.string.error_master_kosong, Toast.LENGTH_SHORT).show();
            return;
        }

        View view = getLayoutInflater().inflate(R.layout.dialog_pilih_latihan, null);
        EditText etCari = view.findViewById(R.id.etCari);
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupKategori);
        ListView listView = view.findViewById(R.id.listLatihan);
        TextView tvKosong = view.findViewById(R.id.tvPilihKosong);
        MaterialButton btnBaru = view.findViewById(R.id.btnLatihanBaru);

        final List<MasterLatihan> tampil = new ArrayList<>();
        final PilihLatihanAdapter adapter = new PilihLatihanAdapter(tampil);
        listView.setAdapter(adapter);

        // [0] = kategori terpilih (null = semua)
        final String[] kategoriAktif = {null};

        final Runnable refresh = () -> {
            String query = etCari.getText().toString().trim().toLowerCase(Locale.getDefault());
            tampil.clear();
            for (MasterLatihan m : masterList) {
                if (kategoriAktif[0] != null && !kategoriAktif[0].equals(m.getKategori())) {
                    continue;
                }
                if (!query.isEmpty()
                        && !m.getNamaLatihan().toLowerCase(Locale.getDefault()).contains(query)) {
                    continue;
                }
                tampil.add(m);
            }
            adapter.notifyDataSetChanged();
            tvKosong.setVisibility(tampil.isEmpty() ? View.VISIBLE : View.GONE);
        };

        // Chip kategori: "Semua" + kelompok otot.
        List<String> labelKategori = new ArrayList<>();
        labelKategori.add(null);
        labelKategori.addAll(ExerciseCatalog.KATEGORI);
        Chip chipPertama = null;
        for (String kategori : labelKategori) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip_filter, chipGroup, false);
            chip.setId(View.generateViewId());
            chip.setText(kategori != null ? kategori : getString(R.string.kategori_semua));
            chip.setTag(kategori != null ? kategori : "");
            chipGroup.addView(chip);
            if (chipPertama == null) {
                chipPertama = chip;
            }
        }
        if (chipPertama != null) {
            chipPertama.setChecked(true);
        }
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                kategoriAktif[0] = null;
            } else {
                Object tag = group.findViewById(checkedIds.get(0)).getTag();
                String value = tag != null ? tag.toString() : "";
                kategoriAktif[0] = value.isEmpty() ? null : value;
            }
            refresh.run();
        });

        etCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                refresh.run();
            }
        });

        refresh.run();

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.pilih_latihan)
                .setView(view)
                .setNegativeButton(R.string.batal, null)
                .create();

        listView.setOnItemClickListener((parent, itemView, position, id) -> {
            if (position < 0 || position >= tampil.size()) {
                return;
            }
            LatihanForm form = tambahLatihan(tampil.get(position));
            tambahSet(form, null, null, null);
            updateEmptyState();
            dialog.dismiss();
        });

        btnBaru.setOnClickListener(v -> tampilkanDialogLatihanBaru(master -> {
            LatihanForm form = tambahLatihan(master);
            tambahSet(form, null, null, null);
            updateEmptyState();
            dialog.dismiss();
        }));

        dialog.show();
    }

    /** Adapter sederhana untuk daftar latihan di dialog pemilih. */
    private class PilihLatihanAdapter extends ArrayAdapter<MasterLatihan> {

        PilihLatihanAdapter(List<MasterLatihan> data) {
            super(MulaiLatihanActivity.this, 0, data);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View row = convertView != null
                    ? convertView
                    : getLayoutInflater().inflate(R.layout.item_pilih_latihan, parent, false);

            MasterLatihan m = getItem(position);
            TextView tvNama = row.findViewById(R.id.tvNamaPilih);
            TextView tvSub = row.findViewById(R.id.tvSubPilih);

            if (m != null) {
                tvNama.setText(m.getNamaLatihan());
                String alat = m.getPeralatan();
                tvSub.setText(alat.isEmpty() ? m.getKategori() : m.getKategori() + " • " + alat);
            }
            return row;
        }
    }

    private void tampilkanDialogLatihanBaru(Consumer<MasterLatihan> onSaved) {
        View view = getLayoutInflater().inflate(R.layout.dialog_latihan_baru, null);
        TextInputLayout tilNama = view.findViewById(R.id.tilNamaLatihanBaru);
        EditText etNama = view.findViewById(R.id.etNamaLatihanBaru);
        AutoCompleteTextView actKategori = view.findViewById(R.id.actKategoriBaru);
        AutoCompleteTextView actAlat = view.findViewById(R.id.actPeralatanBaru);

        actKategori.setAdapter(new ArrayAdapter<>(this, R.layout.item_spinner_dropdown, ExerciseCatalog.KATEGORI));
        actAlat.setAdapter(new ArrayAdapter<>(this, R.layout.item_spinner_dropdown, ExerciseCatalog.PERALATAN));
        actKategori.setText(ExerciseCatalog.KATEGORI.get(0), false);
        actAlat.setText(ExerciseCatalog.PERALATAN.get(0), false);

        final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.latihan_baru)
                .setView(view)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.simpan, null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            tilNama.setError(null);

            String nama = etNama.getText().toString().trim();
            if (nama.isEmpty()) {
                tilNama.setError(getString(R.string.error_nama_latihan_kosong));
                return;
            }

            String kategori = actKategori.getText().toString().trim();
            String alat = actAlat.getText().toString().trim();
            double met = "Kardio".equals(kategori) ? 6.0 : 4.0; // perkiraan umum

            long id = db.insertMasterLatihan(nama, kategori, alat, met);
            if (id == -1) {
                tilNama.setError(getString(R.string.error_latihan_sudah_ada));
                return;
            }

            MasterLatihan master = new MasterLatihan((int) id, nama, kategori, met, alat);
            masterList.add(master);
            dialog.dismiss();
            onSaved.accept(master);
        });
    }

    // ------------------------------------------------------------------
    // Kartu latihan & baris set
    // ------------------------------------------------------------------

    private LatihanForm tambahLatihan(MasterLatihan master) {
        final LatihanForm form = new LatihanForm(master);

        final View card = getLayoutInflater().inflate(R.layout.item_form_latihan, containerLatihan, false);
        form.card = card;
        form.containerSet = card.findViewById(R.id.containerSet);

        TextView tvNama = card.findViewById(R.id.tvNamaLatihan);
        TextView tvInfo = card.findViewById(R.id.tvInfoLatihan);
        TextView tvTerakhir = card.findViewById(R.id.tvTerakhir);
        TextView tvKolom2 = card.findViewById(R.id.tvKolom2);
        TextView tvKolom3 = card.findViewById(R.id.tvKolom3);

        tvNama.setText(master.getNamaLatihan());
        String alat = master.getPeralatan();
        tvInfo.setText(alat.isEmpty() ? master.getKategori() : master.getKategori() + " • " + alat);

        tvKolom2.setText(form.kardio ? R.string.kolom_menit : R.string.kolom_kg);
        tvKolom3.setText(form.kardio ? R.string.kolom_km : R.string.kolom_rep);

        // Performa terakhir untuk latihan ini, jadi patokan progres.
        if (userId != -1) {
            form.terakhir = db.getRiwayatTerakhir(userId, master.getIdLatihan());
        }
        if (form.terakhir.isEmpty()) {
            tvTerakhir.setVisibility(View.GONE);
        } else {
            tvTerakhir.setVisibility(View.VISIBLE);
            tvTerakhir.setText(getString(R.string.terakhir_format, ringkasTerakhir(form)));
        }

        card.findViewById(R.id.btnHapusLatihan).setOnClickListener(v -> {
            containerLatihan.removeView(card);
            forms.remove(form);
            updateEmptyState();
        });
        card.findViewById(R.id.btnTambahSet).setOnClickListener(v -> tambahSet(form, null, null, null));

        containerLatihan.addView(card);
        forms.add(form);
        updateEmptyState();
        return form;
    }

    private String ringkasTerakhir(LatihanForm form) {
        StringBuilder sb = new StringBuilder();
        int batas = Math.min(form.terakhir.size(), 4);
        for (int i = 0; i < batas; i++) {
            DetailLatihan d = form.terakhir.get(i);
            if (i > 0) {
                sb.append(", ");
            }
            if (form.kardio) {
                sb.append(d.getDurasiMenit()).append(" mnt");
            } else {
                sb.append(FormatUtils.angka(d.getBebanKg())).append("×").append(d.getRepetisi());
            }
        }
        if (form.terakhir.size() > batas) {
            sb.append(" …");
        }
        return sb.toString();
    }

    /**
     * Tambah satu baris set.
     * nilai1 = kg (beban) atau menit (kardio); nilai2 = repetisi (beban) atau km (kardio).
     * Nilai null berarti "salin dari set sebelumnya" kalau ada.
     */
    private void tambahSet(LatihanForm form, String tipe, String nilai1, String nilai2) {
        final LinearLayout wadah = form.containerSet;
        final int indeks = wadah.getChildCount();
        final View row = getLayoutInflater().inflate(
                form.kardio ? R.layout.item_form_set_kardio : R.layout.item_form_set, wadah, false);

        final EditText e1 = row.findViewById(R.id.etNilai1);
        final EditText e2 = row.findViewById(R.id.etNilai2);
        TextView tvNo = row.findViewById(R.id.tvSetNo);

        row.setTag(tipe != null ? tipe : DetailLatihan.TIPE_NORMAL);

        if (nilai1 == null && nilai2 == null && indeks > 0) {
            View prev = wadah.getChildAt(indeks - 1);
            e1.setText(((EditText) prev.findViewById(R.id.etNilai1)).getText());
            e2.setText(((EditText) prev.findViewById(R.id.etNilai2)).getText());
        } else {
            if (nilai1 != null && !nilai1.isEmpty()) {
                e1.setText(nilai1);
            }
            if (nilai2 != null && !nilai2.isEmpty()) {
                e2.setText(nilai2);
            }
        }

        // Hint: angka dari set yang sama pada latihan terakhir.
        if (indeks < form.terakhir.size()) {
            DetailLatihan d = form.terakhir.get(indeks);
            if (form.kardio) {
                e1.setHint(String.valueOf(d.getDurasiMenit()));
                e2.setHint(FormatUtils.angkaInput(d.getJarakKm()));
            } else {
                e1.setHint(FormatUtils.angkaInput(d.getBebanKg()));
                e2.setHint(String.valueOf(d.getRepetisi()));
            }
        }

        if (!form.kardio) {
            // Ketuk nomor set untuk ganti jenis: Normal -> Pemanasan -> Dropset -> Failure.
            tvNo.setOnClickListener(v -> {
                row.setTag(tipeBerikutnya((String) row.getTag()));
                nomorUlang(wadah, false);
            });
        }

        row.findViewById(R.id.btnHapusSet).setOnClickListener(v -> {
            wadah.removeView(row);
            nomorUlang(wadah, form.kardio);
        });

        wadah.addView(row);
        nomorUlang(wadah, form.kardio);
    }

    private String tipeBerikutnya(String tipe) {
        if (DetailLatihan.TIPE_NORMAL.equals(tipe)) {
            return DetailLatihan.TIPE_PEMANASAN;
        }
        if (DetailLatihan.TIPE_PEMANASAN.equals(tipe)) {
            return DetailLatihan.TIPE_DROPSET;
        }
        if (DetailLatihan.TIPE_DROPSET.equals(tipe)) {
            return DetailLatihan.TIPE_FAILURE;
        }
        return DetailLatihan.TIPE_NORMAL;
    }

    /** Beri label ulang: angka untuk set normal, W / D / F untuk pemanasan / dropset / failure. */
    private void nomorUlang(LinearLayout wadah, boolean kardio) {
        int nomor = 0;
        for (int i = 0; i < wadah.getChildCount(); i++) {
            View row = wadah.getChildAt(i);
            TextView tvNo = row.findViewById(R.id.tvSetNo);
            String tipe = (String) row.getTag();

            if (!kardio && DetailLatihan.TIPE_PEMANASAN.equals(tipe)) {
                tvNo.setText("W");
                tvNo.setTextColor(Color.parseColor("#F5A623"));
            } else if (!kardio && DetailLatihan.TIPE_DROPSET.equals(tipe)) {
                tvNo.setText("D");
                tvNo.setTextColor(Color.parseColor("#8E6BE8"));
            } else if (!kardio && DetailLatihan.TIPE_FAILURE.equals(tipe)) {
                tvNo.setText("F");
                tvNo.setTextColor(Color.parseColor("#E24C4C"));
            } else {
                nomor++;
                tvNo.setText(String.valueOf(nomor));
                tvNo.setTextColor(Color.parseColor("#333333"));
            }
        }
    }

    private void updateEmptyState() {
        tvEmptyLatihan.setVisibility(forms.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------------
    // Ulangi sesi lama
    // ------------------------------------------------------------------

    private void muatDariSesi(int sesiId) {
        SesiLatihan sesi = db.getSesiById(sesiId);
        if (sesi == null) {
            return;
        }
        if (!sesi.getNamaSesi().isEmpty()) {
            etNamaSesi.setText(sesi.getNamaSesi());
        }

        Map<Integer, MasterLatihan> byId = mapMasterById();
        Map<Integer, LatihanForm> formPerLatihan = new LinkedHashMap<>();
        List<DetailLatihan> details = db.getDetailBySesiId(sesiId);

        // Baris detail sudah berurutan per latihan; pertahankan urutan itu.
        Integer latihanSebelumnya = null;
        LatihanForm formSaatIni = null;
        for (DetailLatihan d : details) {
            MasterLatihan master = byId.get(d.getLatihanId());
            if (master == null) {
                continue;
            }
            if (latihanSebelumnya == null || latihanSebelumnya != d.getLatihanId()) {
                formSaatIni = tambahLatihan(master);
                formPerLatihan.put(d.getLatihanId(), formSaatIni);
                latihanSebelumnya = d.getLatihanId();
            }
            if (formSaatIni == null) {
                continue;
            }

            if (formSaatIni.kardio) {
                tambahSet(formSaatIni, DetailLatihan.TIPE_NORMAL,
                        String.valueOf(d.getDurasiMenit()), FormatUtils.angkaInput(d.getJarakKm()));
            } else {
                tambahSet(formSaatIni, d.getTipeSet(),
                        d.getBebanKg() > 0 ? FormatUtils.angkaInput(d.getBebanKg()) : "",
                        String.valueOf(d.getRepetisi()));
            }
        }
        updateEmptyState();
    }

    // ------------------------------------------------------------------
    // Simpan
    // ------------------------------------------------------------------

    private void simpanLatihan() {
        if (isSaving) {
            return;
        }

        if (userId == -1) {
            Toast.makeText(this, R.string.error_user_tidak_ditemukan, Toast.LENGTH_SHORT).show();
            return;
        }

        tilTanggal.setError(null);
        tilDurasi.setError(null);

        String tanggal = etTanggal.getText().toString().trim();
        if (tanggal.isEmpty()) {
            tilTanggal.setError(getString(R.string.error_tanggal_kosong));
            return;
        }

        // Stopwatch yang masih jalan dihentikan; durasi hanya diisi otomatis kalau masih kosong.
        hentikanTimer(etDurasi.getText().toString().trim().isEmpty());

        String durasiText = etDurasi.getText().toString().trim();
        if (durasiText.isEmpty()) {
            tilDurasi.setError(getString(R.string.error_durasi_kosong));
            return;
        }

        int durasi = parseInteger(durasiText);
        if (durasi <= 0) {
            tilDurasi.setError(getString(R.string.error_durasi_invalid));
            return;
        }

        if (forms.isEmpty()) {
            Toast.makeText(this, R.string.error_latihan_kosong, Toast.LENGTH_SHORT).show();
            return;
        }

        // Validasi semua baris dulu, lalu kumpulkan datanya.
        List<DetailLatihan> details = new ArrayList<>();
        List<CalorieCalculator.Item> itemKalori = new ArrayList<>();
        Map<Integer, Double> bebanMaksPerLatihan = new LinkedHashMap<>();
        Map<Integer, String> namaPerLatihan = new HashMap<>();
        double volume = 0;
        int totalSet = 0;

        for (LatihanForm f : forms) {
            int jumlahBaris = f.containerSet.getChildCount();
            String namaLatihan = f.master.getNamaLatihan();

            if (jumlahBaris == 0) {
                Toast.makeText(this, getString(R.string.error_latihan_tanpa_set, namaLatihan),
                        Toast.LENGTH_SHORT).show();
                f.card.requestFocus();
                return;
            }

            int nomorSet = 0;
            int setBeban = 0;
            int menitKardio = 0;

            for (int i = 0; i < jumlahBaris; i++) {
                View row = f.containerSet.getChildAt(i);
                EditText e1 = row.findViewById(R.id.etNilai1);
                EditText e2 = row.findViewById(R.id.etNilai2);
                String teks1 = e1.getText().toString().trim();
                String teks2 = e2.getText().toString().trim();

                nomorSet++;

                if (f.kardio) {
                    int menit = parseInteger(teks1);
                    if (menit <= 0) {
                        tandaiError(e1, getString(R.string.error_menit_kardio, namaLatihan));
                        return;
                    }

                    double jarak = 0;
                    if (!teks2.isEmpty()) {
                        jarak = parseDecimal(teks2);
                        if (jarak < 0) {
                            tandaiError(e2, getString(R.string.error_jarak_kardio, namaLatihan));
                            return;
                        }
                    }

                    menitKardio += menit;
                    details.add(new DetailLatihan(0, 0, f.master.getIdLatihan(), nomorSet,
                            0, 0, DetailLatihan.TIPE_NORMAL, menit, jarak));
                } else {
                    int repetisi = parseInteger(teks2);
                    if (repetisi <= 0) {
                        tandaiError(e2, getString(R.string.error_repetisi_latihan, nomorSet, namaLatihan));
                        return;
                    }

                    double beban = 0;
                    if (!teks1.isEmpty()) {
                        beban = parseDecimal(teks1);
                        if (beban < 0) {
                            tandaiError(e1, getString(R.string.error_beban_latihan, nomorSet, namaLatihan));
                            return;
                        }
                    }

                    String tipe = (String) row.getTag();
                    boolean pemanasan = DetailLatihan.TIPE_PEMANASAN.equals(tipe);

                    setBeban++;
                    if (!pemanasan) {
                        volume += repetisi * beban;
                        Double maks = bebanMaksPerLatihan.get(f.master.getIdLatihan());
                        if (maks == null || beban > maks) {
                            bebanMaksPerLatihan.put(f.master.getIdLatihan(), beban);
                        }
                        namaPerLatihan.put(f.master.getIdLatihan(), namaLatihan);
                    }

                    details.add(new DetailLatihan(0, 0, f.master.getIdLatihan(), nomorSet,
                            repetisi, beban, tipe, 0, 0));
                }
            }

            totalSet += jumlahBaris;
            itemKalori.add(new CalorieCalculator.Item(
                    f.master.getMetValue(), f.kardio, setBeban, menitKardio));
        }

        // Rekor baru: beban lebih berat dari yang pernah dicatat sebelumnya (bukan latihan pertama kali).
        List<String> rekorBaru = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : bebanMaksPerLatihan.entrySet()) {
            double lama = db.getMaxBebanLatihan(userId, entry.getKey());
            if (lama > 0 && entry.getValue() > lama) {
                rekorBaru.add(namaPerLatihan.get(entry.getKey()) + " " + FormatUtils.angka(entry.getValue()) + " kg");
            }
        }

        int totalKalori = CalorieCalculator.hitung(beratBadan, durasi, itemKalori);
        String catatan = etCatatan.getText().toString().trim();
        String namaSesi = etNamaSesi.getText().toString().trim();

        SesiLatihan sesi = new SesiLatihan(0, userId, tanggal, durasi, totalKalori, catatan, namaSesi);

        isSaving = true;
        btnSimpan.setEnabled(false);

        long sesiId = db.insertSesiLengkap(sesi, details);
        if (sesiId == -1) {
            isSaving = false;
            btnSimpan.setEnabled(true);
            Toast.makeText(this, R.string.error_simpan_sesi, Toast.LENGTH_SHORT).show();
            return;
        }

        hentikanRest(false);
        tampilkanHasil(durasi, totalKalori, volume, totalSet, rekorBaru);
    }

    private void tampilkanHasil(int durasi, int kalori, double volume, int totalSet, List<String> rekorBaru) {
        StringBuilder pesan = new StringBuilder();
        pesan.append(getString(R.string.hasil_durasi, durasi)).append('\n');
        pesan.append(getString(R.string.hasil_set, totalSet)).append('\n');
        pesan.append(getString(R.string.hasil_volume, FormatUtils.angka(volume))).append('\n');
        pesan.append(getString(R.string.hasil_kalori, kalori));

        if (!rekorBaru.isEmpty()) {
            pesan.append("\n\n").append(getString(R.string.hasil_rekor_baru));
            for (String rekor : rekorBaru) {
                pesan.append("\n• ").append(rekor);
            }
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.latihan_tersimpan)
                .setMessage(pesan.toString())
                .setCancelable(false)
                .setPositiveButton(R.string.ok, (d, w) -> finish())
                .show();
    }

    private void tandaiError(EditText editText, String pesan) {
        editText.setError(pesan);
        editText.requestFocus();
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show();
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Mengembalikan -1 kalau bukan angka yang valid. */
    private double parseDecimal(String value) {
        try {
            double d = Double.parseDouble(value.replace(',', '.'));
            return d >= 0 ? d : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    protected void onDestroy() {
        hentikanRest(false);
        if (db != null) {
            db.close();
            db = null;
        }
        super.onDestroy();
    }
}
