package com.haikal.gym_app;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputLayout;
import com.haikal.gym_app.database.DatabaseHelper;
import com.haikal.gym_app.models.User;
import com.haikal.gym_app.utils.FormatUtils;
import com.haikal.gym_app.utils.ProfilePhotoHelper;
import com.haikal.gym_app.utils.SharedPrefsHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EditProfileActivity extends AppCompatActivity {

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private static final List<String> OPSI_GENDER = Arrays.asList(
            "Laki-laki", "Perempuan", "Tidak ingin menyebutkan");
    private static final List<String> OPSI_TUJUAN = Arrays.asList(
            "Menambah Massa Otot", "Menurunkan Berat Badan", "Menjaga Kebugaran",
            "Meningkatkan Kekuatan", "Meningkatkan Stamina");
    private static final List<String> OPSI_LEVEL = Arrays.asList(
            "Pemula", "Menengah", "Mahir");
    private static final List<String> OPSI_TARGET = Arrays.asList(
            "1 kali / minggu", "2 kali / minggu", "3 kali / minggu", "4 kali / minggu",
            "5 kali / minggu", "6 kali / minggu", "7 kali / minggu");

    private ShapeableImageView imgProfile;
    private MaterialButton btnUbahFoto, btnHapusFoto;

    private TextInputLayout tilNama, tilEmail, tilBio, tilTanggalLahir, tilTinggi, tilBeratAwal, tilBeratTarget;
    private EditText etNama, etEmail, etBio, etTanggalLahir, etTinggi, etBeratAwal, etBeratTarget, etLokasiGym;
    private AutoCompleteTextView actGender, actTujuan, actLevel, actTarget;

    private DatabaseHelper db;
    private User user;

    // Foto: path foto yang sedang tampil, dan apakah foto itu baru dipilih (belum disimpan).
    private String fotoPathSaatIni;
    private String fotoBaruBelumTersimpan;
    private boolean sudahTersimpan = false;

    private final ActivityResultLauncher<String> pilihFoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onFotoDipilih);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db = new DatabaseHelper(this);

        int userId = SharedPrefsHelper.getUserId(this);
        user = userId != -1 ? db.getUserById(userId) : null;
        if (user == null) {
            Toast.makeText(this, R.string.profile_tidak_ditemukan, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        setupDropdowns();
        isiForm();
        setupListeners();
    }

    private void bindViews() {
        imgProfile = findViewById(R.id.imgProfile);
        btnUbahFoto = findViewById(R.id.btnUbahFoto);
        btnHapusFoto = findViewById(R.id.btnHapusFoto);

        tilNama = findViewById(R.id.tilNama);
        tilEmail = findViewById(R.id.tilEmail);
        tilBio = findViewById(R.id.tilBio);
        tilTanggalLahir = findViewById(R.id.tilTanggalLahir);
        tilTinggi = findViewById(R.id.tilTinggi);
        tilBeratAwal = findViewById(R.id.tilBeratAwal);
        tilBeratTarget = findViewById(R.id.tilBeratTarget);

        etNama = findViewById(R.id.etNama);
        etEmail = findViewById(R.id.etEmail);
        etBio = findViewById(R.id.etBio);
        etTanggalLahir = findViewById(R.id.etTanggalLahir);
        etTinggi = findViewById(R.id.etTinggi);
        etBeratAwal = findViewById(R.id.etBeratAwal);
        etBeratTarget = findViewById(R.id.etBeratTarget);
        etLokasiGym = findViewById(R.id.etLokasiGym);

        actGender = findViewById(R.id.actGender);
        actTujuan = findViewById(R.id.actTujuan);
        actLevel = findViewById(R.id.actLevel);
        actTarget = findViewById(R.id.actTarget);
    }

    private void setupDropdowns() {
        pasangDropdown(actGender, OPSI_GENDER);
        pasangDropdown(actTujuan, OPSI_TUJUAN);
        pasangDropdown(actLevel, OPSI_LEVEL);
        pasangDropdown(actTarget, OPSI_TARGET);
    }

    private void pasangDropdown(AutoCompleteTextView view, List<String> opsi) {
        view.setAdapter(new ArrayAdapter<>(this, R.layout.item_spinner_dropdown, opsi));
    }

    /** Isi form dengan data user saat ini. */
    private void isiForm() {
        fotoPathSaatIni = user.getFotoPath();
        ProfilePhotoHelper.tampilkan(imgProfile, fotoPathSaatIni);
        updateTombolFoto();

        etNama.setText(user.getNama());
        etEmail.setText(user.getEmail());
        etBio.setText(user.getBio());
        etTanggalLahir.setText(user.getTanggalLahir());
        etLokasiGym.setText(user.getLokasiGym());

        if (user.getTinggiBadan() > 0) {
            etTinggi.setText(FormatUtils.angkaInput(user.getTinggiBadan()));
        }
        if (user.getBeratBadanAwal() > 0) {
            etBeratAwal.setText(FormatUtils.angkaInput(user.getBeratBadanAwal()));
        }
        if (user.getBeratTarget() > 0) {
            etBeratTarget.setText(FormatUtils.angkaInput(user.getBeratTarget()));
        }

        // false = jangan memfilter daftar dropdown berdasarkan teks yang diisi.
        setDropdown(actGender, user.getJenisKelamin());
        setDropdown(actTujuan, user.getTujuan());
        setDropdown(actLevel, user.getLevel());
        if (user.getTargetMingguan() >= 1 && user.getTargetMingguan() <= OPSI_TARGET.size()) {
            setDropdown(actTarget, OPSI_TARGET.get(user.getTargetMingguan() - 1));
        }
    }

    private void setDropdown(AutoCompleteTextView view, String value) {
        if (value != null && !value.isEmpty()) {
            view.setText(value, false);
        }
    }

    private void setupListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        findViewById(R.id.btnSimpanProfil).setOnClickListener(v -> simpanProfil());

        View.OnClickListener ubahFoto = v -> pilihFoto.launch("image/*");
        btnUbahFoto.setOnClickListener(ubahFoto);
        imgProfile.setOnClickListener(ubahFoto);

        btnHapusFoto.setOnClickListener(v -> {
            if (fotoBaruBelumTersimpan != null) {
                ProfilePhotoHelper.hapusFile(fotoBaruBelumTersimpan);
                fotoBaruBelumTersimpan = null;
            }
            fotoPathSaatIni = null;
            ProfilePhotoHelper.tampilkan(imgProfile, null);
            updateTombolFoto();
        });

        View.OnClickListener tanggalClick = v -> tampilkanDatePicker();
        etTanggalLahir.setOnClickListener(tanggalClick);
        tilTanggalLahir.setOnClickListener(tanggalClick);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (adaPerubahan()) {
                    new MaterialAlertDialogBuilder(EditProfileActivity.this)
                            .setTitle(R.string.buang_perubahan_judul)
                            .setMessage(R.string.buang_perubahan_pesan)
                            .setNegativeButton(R.string.lanjut_edit, null)
                            .setPositiveButton(R.string.buang, (d, w) -> finish())
                            .show();
                } else {
                    finish();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // Foto
    // ------------------------------------------------------------------

    private void onFotoDipilih(Uri uri) {
        if (uri == null) {
            return; // user membatalkan
        }

        String path = ProfilePhotoHelper.simpanFoto(this, uri, user.getId());
        if (path == null) {
            Toast.makeText(this, R.string.error_foto_gagal, Toast.LENGTH_SHORT).show();
            return;
        }

        // Foto pilihan sebelumnya yang belum disimpan tidak diperlukan lagi.
        if (fotoBaruBelumTersimpan != null) {
            ProfilePhotoHelper.hapusFile(fotoBaruBelumTersimpan);
        }
        fotoBaruBelumTersimpan = path;
        fotoPathSaatIni = path;

        ProfilePhotoHelper.tampilkan(imgProfile, path);
        updateTombolFoto();
    }

    private void updateTombolFoto() {
        boolean adaFoto = fotoPathSaatIni != null && !fotoPathSaatIni.isEmpty();
        btnHapusFoto.setVisibility(adaFoto ? View.VISIBLE : View.GONE);
        btnUbahFoto.setText(adaFoto ? R.string.ganti_foto : R.string.tambah_foto);
    }

    // ------------------------------------------------------------------
    // Tanggal lahir
    // ------------------------------------------------------------------

    private void tampilkanDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, -20); // titik awal yang masuk akal kalau belum diisi

        String current = etTanggalLahir.getText().toString().trim();
        try {
            Date parsed = new SimpleDateFormat(DATE_PATTERN, Locale.US).parse(current);
            if (parsed != null) {
                calendar.setTime(parsed);
            }
        } catch (ParseException ignored) {
            // pakai titik awal default
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    etTanggalLahir.setText(
                            new SimpleDateFormat(DATE_PATTERN, Locale.US).format(selected.getTime()));
                    tilTanggalLahir.setError(null);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Simpan
    // ------------------------------------------------------------------

    private void simpanProfil() {
        tilNama.setError(null);
        tilEmail.setError(null);
        tilBio.setError(null);
        tilTinggi.setError(null);
        tilBeratAwal.setError(null);
        tilBeratTarget.setError(null);

        String nama = etNama.getText().toString().trim();
        if (nama.isEmpty()) {
            tilNama.setError(getString(R.string.error_nama_kosong));
            etNama.requestFocus();
            return;
        }

        String email = etEmail.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email_invalid));
            etEmail.requestFocus();
            return;
        }
        if (db.isEmailTaken(email, user.getId())) {
            tilEmail.setError(getString(R.string.error_email_dipakai));
            etEmail.requestFocus();
            return;
        }

        double tinggi = bacaAngka(etTinggi, tilTinggi, 100, 250, R.string.error_tinggi_invalid);
        if (tinggi < 0) {
            return;
        }
        double beratAwal = bacaAngka(etBeratAwal, tilBeratAwal, 20, 500, R.string.error_berat_invalid);
        if (beratAwal < 0) {
            return;
        }
        double beratTarget = bacaAngka(etBeratTarget, tilBeratTarget, 20, 500, R.string.error_berat_invalid);
        if (beratTarget < 0) {
            return;
        }

        user.setNama(nama);
        user.setEmail(email);
        user.setBio(etBio.getText().toString().trim());
        user.setTanggalLahir(etTanggalLahir.getText().toString().trim());
        user.setLokasiGym(etLokasiGym.getText().toString().trim());
        user.setTinggiBadan(tinggi);
        user.setBeratBadanAwal(beratAwal);
        user.setBeratTarget(beratTarget);
        user.setJenisKelamin(actGender.getText().toString().trim());
        user.setTujuan(actTujuan.getText().toString().trim());
        user.setLevel(actLevel.getText().toString().trim());
        user.setTargetMingguan(OPSI_TARGET.indexOf(actTarget.getText().toString().trim()) + 1);

        // Foto: hapus file lama kalau diganti / dihapus.
        String fotoLama = user.getFotoPath();
        if (fotoLama != null && !fotoLama.equals(fotoPathSaatIni)) {
            ProfilePhotoHelper.hapusFile(fotoLama);
        }
        user.setFotoPath(fotoPathSaatIni);

        if (!db.updateProfil(user)) {
            Toast.makeText(this, R.string.error_simpan_profil, Toast.LENGTH_SHORT).show();
            return;
        }

        sudahTersimpan = true;
        SharedPrefsHelper.setNamaUser(this, nama);
        Toast.makeText(this, R.string.profil_tersimpan, Toast.LENGTH_SHORT).show();
        finish();
    }

    /**
     * Baca angka dari kolom opsional. Kolom kosong dianggap 0 (belum diisi).
     * Mengembalikan -1 (dan menampilkan error) kalau nilainya di luar rentang.
     */
    private double bacaAngka(EditText et, TextInputLayout til, double min, double max, int pesanError) {
        String text = et.getText().toString().trim();
        if (text.isEmpty()) {
            return 0;
        }
        try {
            double value = Double.parseDouble(text.replace(',', '.'));
            if (value >= min && value <= max) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // jatuh ke pesan error di bawah
        }
        til.setError(getString(pesanError));
        et.requestFocus();
        return -1;
    }

    /** True kalau ada isian yang berbeda dari data tersimpan (untuk konfirmasi saat keluar). */
    private boolean adaPerubahan() {
        if (fotoBaruBelumTersimpan != null) {
            return true;
        }
        String fotoLama = user.getFotoPath() != null ? user.getFotoPath() : "";
        String fotoKini = fotoPathSaatIni != null ? fotoPathSaatIni : "";
        if (!fotoLama.equals(fotoKini)) {
            return true;
        }

        return !sama(etNama, user.getNama())
                || !sama(etEmail, user.getEmail())
                || !sama(etBio, user.getBio())
                || !sama(etTanggalLahir, user.getTanggalLahir())
                || !sama(etLokasiGym, user.getLokasiGym())
                || !sama(actGender, user.getJenisKelamin())
                || !sama(actTujuan, user.getTujuan())
                || !sama(actLevel, user.getLevel())
                || !sama(etTinggi, user.getTinggiBadan() > 0 ? FormatUtils.angkaInput(user.getTinggiBadan()) : "")
                || !sama(etBeratAwal, user.getBeratBadanAwal() > 0 ? FormatUtils.angkaInput(user.getBeratBadanAwal()) : "")
                || !sama(etBeratTarget, user.getBeratTarget() > 0 ? FormatUtils.angkaInput(user.getBeratTarget()) : "")
                || !sama(actTarget, user.getTargetMingguan() >= 1 && user.getTargetMingguan() <= OPSI_TARGET.size()
                ? OPSI_TARGET.get(user.getTargetMingguan() - 1) : "");
    }

    private boolean sama(EditText et, String tersimpan) {
        String sekarang = et.getText().toString().trim();
        String lama = tersimpan != null ? tersimpan.trim() : "";
        return sekarang.equals(lama);
    }

    @Override
    protected void onDestroy() {
        // Foto yang dipilih tapi tidak jadi disimpan dibersihkan supaya tidak menumpuk.
        if (!sudahTersimpan && fotoBaruBelumTersimpan != null) {
            ProfilePhotoHelper.hapusFile(fotoBaruBelumTersimpan);
        }
        if (db != null) {
            db.close();
            db = null;
        }
        super.onDestroy();
    }
}
