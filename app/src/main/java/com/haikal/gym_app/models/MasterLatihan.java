package com.haikal.gym_app.models;

public class MasterLatihan {
    private int idLatihan;
    private String namaLatihan, kategori, peralatan;
    private double metValue;

    public MasterLatihan(int idLatihan, String namaLatihan, String kategori, double metValue) {
        this(idLatihan, namaLatihan, kategori, metValue, "");
    }

    public MasterLatihan(int idLatihan, String namaLatihan, String kategori, double metValue, String peralatan) {
        this.idLatihan = idLatihan; this.namaLatihan = namaLatihan; this.kategori = kategori;
        this.metValue = metValue; this.peralatan = peralatan != null ? peralatan : "";
    }

    public int getIdLatihan() { return idLatihan; }
    public String getNamaLatihan() { return namaLatihan; }
    public String getKategori() { return kategori; }
    public double getMetValue() { return metValue; }
    public String getPeralatan() { return peralatan; }

    /** Latihan kardio dicatat dengan durasi + jarak, bukan beban + repetisi. */
    public boolean isKardio() { return "Kardio".equals(kategori); }
}
