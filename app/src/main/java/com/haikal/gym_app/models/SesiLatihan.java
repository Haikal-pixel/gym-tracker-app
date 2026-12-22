package com.haikal.gym_app.models;

public class SesiLatihan {
    private int idSesi, userId, durasiTotalMenit, totalKalori;
    private String tanggal, catatan, namaSesi;

    public SesiLatihan(int idSesi, int userId, String tanggal, int durasiTotalMenit, int totalKalori, String catatan) {
        this(idSesi, userId, tanggal, durasiTotalMenit, totalKalori, catatan, "");
    }

    public SesiLatihan(int idSesi, int userId, String tanggal, int durasiTotalMenit, int totalKalori,
                       String catatan, String namaSesi) {
        this.idSesi = idSesi; this.userId = userId; this.tanggal = tanggal;
        this.durasiTotalMenit = durasiTotalMenit; this.totalKalori = totalKalori; this.catatan = catatan;
        this.namaSesi = namaSesi != null ? namaSesi : "";
    }

    public int getIdSesi() { return idSesi; } public int getUserId() { return userId; }
    public String getTanggal() { return tanggal; } public int getDurasiTotalMenit() { return durasiTotalMenit; }
    public int getTotalKalori() { return totalKalori; } public String getCatatan() { return catatan; }
    public String getNamaSesi() { return namaSesi; }
}
