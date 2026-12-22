package com.haikal.gym_app.models;
public class CatatanTubuh {
    private int idCatatan, userId; private String tanggal; private double beratBadan;
    public CatatanTubuh(int idCatatan, int userId, String tanggal, double beratBadan) {
        this.idCatatan = idCatatan; this.userId = userId; this.tanggal = tanggal; this.beratBadan = beratBadan;
    }
    public int getIdCatatan() { return idCatatan; } public int getUserId() { return userId; }
    public String getTanggal() { return tanggal; } public double getBeratBadan() { return beratBadan; }
}