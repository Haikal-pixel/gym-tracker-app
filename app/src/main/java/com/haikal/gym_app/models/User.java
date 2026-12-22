package com.haikal.gym_app.models;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class User {
    private int id;
    private String nama, email, password;
    private double tinggiBadan, beratBadanAwal;

    // Data profil tambahan (opsional)
    private String fotoPath;
    private String bio;
    private String tanggalLahir;   // yyyy-MM-dd
    private String jenisKelamin;
    private double beratTarget;
    private String tujuan;
    private String level;
    private int targetMingguan;    // target sesi latihan per minggu, 0 = belum diatur
    private String lokasiGym;

    public User(int id, String nama, String email, String password, double tinggiBadan, double beratBadanAwal) {
        this.id = id; this.nama = nama; this.email = email; this.password = password;
        this.tinggiBadan = tinggiBadan; this.beratBadanAwal = beratBadanAwal;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public double getTinggiBadan() { return tinggiBadan; }
    public double getBeratBadanAwal() { return beratBadanAwal; }

    public String getFotoPath() { return fotoPath; }
    public String getBio() { return bio; }
    public String getTanggalLahir() { return tanggalLahir; }
    public String getJenisKelamin() { return jenisKelamin; }
    public double getBeratTarget() { return beratTarget; }
    public String getTujuan() { return tujuan; }
    public String getLevel() { return level; }
    public int getTargetMingguan() { return targetMingguan; }
    public String getLokasiGym() { return lokasiGym; }

    public void setNama(String nama) { this.nama = nama; }
    public void setEmail(String email) { this.email = email; }
    public void setTinggiBadan(double tinggiBadan) { this.tinggiBadan = tinggiBadan; }
    public void setBeratBadanAwal(double beratBadanAwal) { this.beratBadanAwal = beratBadanAwal; }
    public void setFotoPath(String fotoPath) { this.fotoPath = fotoPath; }
    public void setBio(String bio) { this.bio = bio; }
    public void setTanggalLahir(String tanggalLahir) { this.tanggalLahir = tanggalLahir; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }
    public void setBeratTarget(double beratTarget) { this.beratTarget = beratTarget; }
    public void setTujuan(String tujuan) { this.tujuan = tujuan; }
    public void setLevel(String level) { this.level = level; }
    public void setTargetMingguan(int targetMingguan) { this.targetMingguan = targetMingguan; }
    public void setLokasiGym(String lokasiGym) { this.lokasiGym = lokasiGym; }

    /** Usia dalam tahun, atau -1 kalau tanggal lahir belum diisi / tidak valid. */
    public int getUsia() {
        if (tanggalLahir == null || tanggalLahir.trim().isEmpty()) {
            return -1;
        }
        try {
            Date lahir = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggalLahir.trim());
            if (lahir == null) {
                return -1;
            }
            Calendar dob = Calendar.getInstance();
            dob.setTime(lahir);
            Calendar now = Calendar.getInstance();
            int usia = now.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
            if (now.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
                usia--;
            }
            return usia >= 0 ? usia : -1;
        } catch (ParseException e) {
            return -1;
        }
    }
}
