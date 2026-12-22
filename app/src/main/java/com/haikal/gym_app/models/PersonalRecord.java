package com.haikal.gym_app.models;

/** Rekor terbaik user untuk satu latihan (berdasarkan estimasi 1RM). */
public class PersonalRecord {
    private final String namaLatihan;
    private final double bebanKg;
    private final int repetisi;
    private final double estimasi1RM;
    private final String tanggal;

    public PersonalRecord(String namaLatihan, double bebanKg, int repetisi, double estimasi1RM, String tanggal) {
        this.namaLatihan = namaLatihan; this.bebanKg = bebanKg; this.repetisi = repetisi;
        this.estimasi1RM = estimasi1RM; this.tanggal = tanggal;
    }

    public String getNamaLatihan() { return namaLatihan; }
    public double getBebanKg() { return bebanKg; }
    public int getRepetisi() { return repetisi; }
    public double getEstimasi1RM() { return estimasi1RM; }
    public String getTanggal() { return tanggal; }
}
