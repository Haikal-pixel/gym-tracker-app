package com.haikal.gym_app.utils;

import java.util.List;

/**
 * Estimasi kalori berbasis MET: kkal = MET x berat badan (kg) x durasi (jam).
 * Kardio dihitung dari durasi tiap latihan; sisa waktu sesi dibagi ke latihan beban
 * sesuai jumlah set-nya.
 */
public final class CalorieCalculator {

    public static class Item {
        final double met;
        final boolean kardio;
        final int jumlahSet;
        final int menitKardio;

        public Item(double met, boolean kardio, int jumlahSet, int menitKardio) {
            this.met = met;
            this.kardio = kardio;
            this.jumlahSet = jumlahSet;
            this.menitKardio = menitKardio;
        }
    }

    private CalorieCalculator() {
    }

    public static int hitung(double beratKg, int durasiTotalMenit, List<Item> items) {
        if (durasiTotalMenit <= 0) {
            return 0;
        }
        double bb = beratKg > 0 ? beratKg : 70;

        double kalori = 0;
        int menitKardioTotal = 0;
        double metXSet = 0;
        int totalSet = 0;

        for (Item item : items) {
            if (item.kardio) {
                kalori += item.met * bb * (item.menitKardio / 60.0);
                menitKardioTotal += item.menitKardio;
            } else {
                metXSet += item.met * item.jumlahSet;
                totalSet += item.jumlahSet;
            }
        }

        int sisaMenit = Math.max(0, durasiTotalMenit - menitKardioTotal);
        if (totalSet > 0 && sisaMenit > 0) {
            double rataMet = metXSet / totalSet;
            kalori += rataMet * bb * (sisaMenit / 60.0);
        }

        return (int) Math.max(1, Math.round(kalori));
    }
}
