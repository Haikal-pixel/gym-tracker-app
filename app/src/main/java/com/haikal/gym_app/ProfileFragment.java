package com.haikal.gym_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import com.haikal.gym_app.database.DatabaseHelper;
import com.haikal.gym_app.models.PersonalRecord;
import com.haikal.gym_app.models.User;
import com.haikal.gym_app.utils.FormatUtils;
import com.haikal.gym_app.utils.ProfilePhotoHelper;
import com.haikal.gym_app.utils.SharedPrefsHelper;

import java.util.List;

public class ProfileFragment extends Fragment {

    private ShapeableImageView imgProfile;
    private TextView tvNamaProfile, tvEmailProfile, tvBio, tvTujuan, tvLevel;
    private TextView tvStatSesi, tvStatStreak, tvStatVolume;
    private TextView tvTargetMingguan, tvTargetInfo, tvPrKosong;
    private LinearProgressIndicator progressTarget;
    private LinearLayout containerInfo, containerPr;
    private MaterialButton btnEditProfil, btnGantiPassword, btnLogout;

    private DatabaseHelper db;
    private int userId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DatabaseHelper(requireContext());

        imgProfile = view.findViewById(R.id.imgProfile);
        tvNamaProfile = view.findViewById(R.id.tvNamaProfile);
        tvEmailProfile = view.findViewById(R.id.tvEmailProfile);
        tvBio = view.findViewById(R.id.tvBio);
        tvTujuan = view.findViewById(R.id.tvTujuan);
        tvLevel = view.findViewById(R.id.tvLevel);
        tvStatSesi = view.findViewById(R.id.tvStatSesi);
        tvStatStreak = view.findViewById(R.id.tvStatStreak);
        tvStatVolume = view.findViewById(R.id.tvStatVolume);
        tvTargetMingguan = view.findViewById(R.id.tvTargetMingguan);
        tvTargetInfo = view.findViewById(R.id.tvTargetInfo);
        tvPrKosong = view.findViewById(R.id.tvPrKosong);
        progressTarget = view.findViewById(R.id.progressTarget);
        containerInfo = view.findViewById(R.id.containerInfo);
        containerPr = view.findViewById(R.id.containerPr);
        btnEditProfil = view.findViewById(R.id.btnEditProfil);
        btnGantiPassword = view.findViewById(R.id.btnGantiPassword);
        btnLogout = view.findViewById(R.id.btnLogout);

        View.OnClickListener bukaEdit = v ->
                startActivity(new Intent(requireContext(), EditProfileActivity.class));
        btnEditProfil.setOnClickListener(bukaEdit);
        imgProfile.setOnClickListener(bukaEdit);

        btnGantiPassword.setOnClickListener(v -> tampilkanDialogGantiPassword());
        btnLogout.setOnClickListener(v -> tampilkanKonfirmasiLogout());
    }

    @Override
    public void onResume() {
        super.onResume();
        // Data ikut ter-refresh setelah kembali dari EditProfileActivity / latihan baru.
        loadDataUser();
    }

    private void loadDataUser() {
        if (db == null || getContext() == null) {
            return;
        }

        userId = SharedPrefsHelper.getUserId(requireContext());
        User user = userId != -1 ? db.getUserById(userId) : null;

        if (user == null) {
            Toast.makeText(requireContext(),
                    R.string.profile_tidak_ditemukan, Toast.LENGTH_SHORT).show();
            tvNamaProfile.setText("-");
            tvEmailProfile.setText("-");
            return;
        }

        // Header
        ProfilePhotoHelper.tampilkan(imgProfile, user.getFotoPath());
        tvNamaProfile.setText(isiAtau(user.getNama(), "-"));
        tvEmailProfile.setText(isiAtau(user.getEmail(), "-"));
        tampilkanTeks(tvBio, user.getBio());
        tampilkanTeks(tvTujuan, user.getTujuan());
        tampilkanTeks(tvLevel, user.getLevel());

        // Ringkasan statistik
        tvStatSesi.setText(String.valueOf(db.getTotalSesiLatihan(userId)));
        tvStatStreak.setText(String.valueOf(db.getStreakHari(userId)));
        tvStatVolume.setText(FormatUtils.kompak(db.getTotalBeban(userId)));

        tampilkanTarget(user);
        tampilkanInfoTubuh(user);
        tampilkanRekor();
    }

    private void tampilkanTarget(User user) {
        int target = user.getTargetMingguan();
        int selesai = db.getSesiMingguIni(userId);

        if (target <= 0) {
            tvTargetMingguan.setText(getString(R.string.target_belum_diatur));
            tvTargetInfo.setText(getString(R.string.target_atur_info));
            progressTarget.setVisibility(View.GONE);
            return;
        }

        progressTarget.setVisibility(View.VISIBLE);
        progressTarget.setMax(target);
        progressTarget.setProgress(Math.min(selesai, target));
        tvTargetMingguan.setText(getString(R.string.target_progres_format, selesai, target));

        if (selesai >= target) {
            tvTargetInfo.setText(getString(R.string.target_tercapai));
        } else {
            tvTargetInfo.setText(getString(R.string.target_sisa_format, target - selesai));
        }
    }

    private void tampilkanInfoTubuh(User user) {
        containerInfo.removeAllViews();

        double tinggi = user.getTinggiBadan();
        double berat = db.getBeratTerbaru(userId);
        double beratTarget = user.getBeratTarget();
        int usia = user.getUsia();

        tambahBaris(getString(R.string.info_tinggi),
                tinggi > 0 ? FormatUtils.angka(tinggi) + " cm" : getString(R.string.belum_diisi));
        tambahBaris(getString(R.string.info_berat_sekarang),
                berat > 0 ? FormatUtils.angka(berat) + " kg" : getString(R.string.belum_diisi));

        if (beratTarget > 0) {
            String nilai = FormatUtils.angka(beratTarget) + " kg";
            if (berat > 0) {
                double selisih = beratTarget - berat;
                if (Math.abs(selisih) >= 0.1) {
                    nilai += selisih > 0
                            ? " (+" + FormatUtils.angka(selisih) + ")"
                            : " (-" + FormatUtils.angka(Math.abs(selisih)) + ")";
                }
            }
            tambahBaris(getString(R.string.info_berat_target), nilai);
        }

        if (tinggi > 0 && berat > 0) {
            double meter = tinggi / 100.0;
            double bmi = berat / (meter * meter);
            tambahBaris(getString(R.string.info_bmi),
                    FormatUtils.angka(bmi) + " (" + kategoriBmi(bmi) + ")");
        }

        if (usia >= 0) {
            tambahBaris(getString(R.string.info_usia), getString(R.string.usia_format, usia));
        }
        if (user.getJenisKelamin() != null && !user.getJenisKelamin().trim().isEmpty()) {
            tambahBaris(getString(R.string.info_jenis_kelamin), user.getJenisKelamin());
        }
        if (user.getLokasiGym() != null && !user.getLokasiGym().trim().isEmpty()) {
            tambahBaris(getString(R.string.info_lokasi_gym), user.getLokasiGym());
        }

        // Garis pemisah tidak perlu di baris terakhir.
        int jumlah = containerInfo.getChildCount();
        if (jumlah > 0) {
            View divider = containerInfo.getChildAt(jumlah - 1).findViewById(R.id.divider);
            if (divider != null) {
                divider.setVisibility(View.GONE);
            }
        }
    }

    private void tambahBaris(String label, String nilai) {
        View row = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_info_row, containerInfo, false);
        ((TextView) row.findViewById(R.id.tvLabel)).setText(label);
        ((TextView) row.findViewById(R.id.tvValue)).setText(nilai);
        containerInfo.addView(row);
    }

    private void tampilkanRekor() {
        containerPr.removeAllViews();
        List<PersonalRecord> rekor = db.getPersonalRecords(userId, 5);

        tvPrKosong.setVisibility(rekor.isEmpty() ? View.VISIBLE : View.GONE);

        for (PersonalRecord pr : rekor) {
            View row = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_pr, containerPr, false);
            ((TextView) row.findViewById(R.id.tvPrNama)).setText(pr.getNamaLatihan());
            ((TextView) row.findViewById(R.id.tvPrDetail)).setText(getString(
                    R.string.pr_detail_format,
                    FormatUtils.angka(pr.getBebanKg()),
                    pr.getRepetisi(),
                    FormatUtils.angka(pr.getEstimasi1RM())));
            containerPr.addView(row);
        }
    }

    private String kategoriBmi(double bmi) {
        if (bmi < 18.5) {
            return getString(R.string.bmi_kurus);
        }
        if (bmi < 25) {
            return getString(R.string.bmi_normal);
        }
        if (bmi < 30) {
            return getString(R.string.bmi_berlebih);
        }
        return getString(R.string.bmi_obesitas);
    }

    private static String isiAtau(String value, String fallback) {
        return value != null && !value.trim().isEmpty() ? value : fallback;
    }

    private static void tampilkanTeks(TextView view, String value) {
        if (value == null || value.trim().isEmpty()) {
            view.setVisibility(View.GONE);
        } else {
            view.setText(value);
            view.setVisibility(View.VISIBLE);
        }
    }

    // ------------------------------------------------------------------
    // Ganti password
    // ------------------------------------------------------------------

    private void tampilkanDialogGantiPassword() {
        if (userId == -1) {
            Toast.makeText(requireContext(),
                    R.string.error_user_tidak_ditemukan, Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_ganti_password, null, false);

        TextInputLayout tilLama = view.findViewById(R.id.tilPassLama);
        TextInputLayout tilBaru = view.findViewById(R.id.tilPassBaru);
        TextInputLayout tilKonfirmasi = view.findViewById(R.id.tilPassKonfirmasi);
        EditText etLama = view.findViewById(R.id.etPassLama);
        EditText etBaru = view.findViewById(R.id.etPassBaru);
        EditText etKonfirmasi = view.findViewById(R.id.etPassKonfirmasi);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.ganti_password)
                .setView(view)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.simpan, null)
                .create();
        dialog.show();

        // Listener dipasang setelah show() supaya dialog tidak tertutup saat validasi gagal.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            tilLama.setError(null);
            tilBaru.setError(null);
            tilKonfirmasi.setError(null);

            String lama = etLama.getText().toString();
            String baru = etBaru.getText().toString();
            String konfirmasi = etKonfirmasi.getText().toString();

            if (lama.isEmpty()) {
                tilLama.setError(getString(R.string.error_password_lama_kosong));
                return;
            }
            if (baru.length() < 6) {
                tilBaru.setError(getString(R.string.error_password_pendek));
                return;
            }
            if (!baru.equals(konfirmasi)) {
                tilKonfirmasi.setError(getString(R.string.error_password_tidak_sama));
                return;
            }

            if (!db.gantiPassword(userId, lama, baru)) {
                tilLama.setError(getString(R.string.error_password_lama_salah));
                return;
            }

            Toast.makeText(requireContext(), R.string.password_berhasil_diganti,
                    Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }

    // ------------------------------------------------------------------
    // Logout
    // ------------------------------------------------------------------

    private void tampilkanKonfirmasiLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_konfirmasi)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.ya, (dialog, which) -> logout())
                .show();
    }

    /**
     * Hapus sesi login lalu kembali ke halaman Login tanpa menyisakan back stack.
     */
    private void logout() {
        SharedPrefsHelper.get(requireContext()).edit()
                .remove(SharedPrefsHelper.KEY_USER_ID)
                .remove(SharedPrefsHelper.KEY_NAMA_USER)
                .apply();

        startActivity(new Intent(requireContext(), LoginActivity.class));

        requireActivity().finishAffinity();
    }

    @Override
    public void onDestroyView() {
        if (db != null) {
            db.close();
            db = null;
        }

        imgProfile = null;
        tvNamaProfile = null;
        tvEmailProfile = null;
        tvBio = null;
        tvTujuan = null;
        tvLevel = null;
        tvStatSesi = null;
        tvStatStreak = null;
        tvStatVolume = null;
        tvTargetMingguan = null;
        tvTargetInfo = null;
        tvPrKosong = null;
        progressTarget = null;
        containerInfo = null;
        containerPr = null;
        btnEditProfil = null;
        btnGantiPassword = null;
        btnLogout = null;

        super.onDestroyView();
    }
}
