package com.haikal.gym_app.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class FormatUtils {

    private static final Locale ID = new Locale("id", "ID");

    private FormatUtils() {
    }

    /** Angka untuk tampilan (koma desimal Indonesia, maksimal 1 desimal). */
    public static String angka(double value) {
        NumberFormat nf = NumberFormat.getInstance(ID);
        nf.setMaximumFractionDigits(1);
        nf.setMinimumFractionDigits(0);
        return nf.format(value);
    }

    /** Angka untuk dimasukkan ke kolom input (titik desimal, tanpa pemisah ribuan). */
    public static String angkaInput(double value) {
        DecimalFormat df = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(value);
    }

    /** 1.250 -> "1,3 rb", 2.500.000 -> "2,5 jt". Dipakai untuk kotak statistik yang sempit. */
    public static String kompak(double value) {
        if (value >= 1_000_000) {
            return angka(value / 1_000_000d) + " jt";
        }
        if (value >= 10_000) {
            return angka(value / 1_000d) + " rb";
        }
        NumberFormat nf = NumberFormat.getIntegerInstance(ID);
        return nf.format(Math.round(value));
    }

    /** yyyy-MM-dd -> "29 Nov 2026". Mengembalikan teks asli kalau format tidak dikenali. */
    public static String tanggalPanjang(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "-";
        }
        String value = raw.trim();
        String datePart = value.length() >= 10 ? value.substring(0, 10) : value;
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(datePart);
            if (date != null) {
                return new SimpleDateFormat("dd MMM yyyy", ID).format(date);
            }
        } catch (ParseException ignored) {
            // pakai nilai asli
        }
        return value;
    }
}
