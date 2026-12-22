package com.haikal.gym_app.models;

public class DetailLatihan {
    public static final String TIPE_NORMAL = "Normal";
    public static final String TIPE_PEMANASAN = "Pemanasan";
    public static final String TIPE_DROPSET = "Dropset";
    public static final String TIPE_FAILURE = "Failure";

    private int idDetail, sesiId, latihanId, setKe, repetisi;
    private double bebanKg;
    private String tipeSet;
    private int durasiMenit;     // khusus kardio
    private double jarakKm;      // khusus kardio

    public DetailLatihan(int idDetail, int sesiId, int latihanId, int setKe, int repetisi, double bebanKg) {
        this(idDetail, sesiId, latihanId, setKe, repetisi, bebanKg, TIPE_NORMAL, 0, 0);
    }

    public DetailLatihan(int idDetail, int sesiId, int latihanId, int setKe, int repetisi, double bebanKg,
                         String tipeSet, int durasiMenit, double jarakKm) {
        this.idDetail = idDetail; this.sesiId = sesiId; this.latihanId = latihanId;
        this.setKe = setKe; this.repetisi = repetisi; this.bebanKg = bebanKg;
        this.tipeSet = tipeSet != null ? tipeSet : TIPE_NORMAL;
        this.durasiMenit = durasiMenit; this.jarakKm = jarakKm;
    }

    public int getIdDetail() { return idDetail; } public int getSesiId() { return sesiId; }
    public int getLatihanId() { return latihanId; } public int getSetKe() { return setKe; }
    public int getRepetisi() { return repetisi; } public double getBebanKg() { return bebanKg; }
    public String getTipeSet() { return tipeSet; }
    public int getDurasiMenit() { return durasiMenit; }
    public double getJarakKm() { return jarakKm; }
}
