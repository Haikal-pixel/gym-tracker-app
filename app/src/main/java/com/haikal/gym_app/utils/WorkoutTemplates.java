package com.haikal.gym_app.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Program latihan siap pakai. Nama latihan harus sama persis dengan nama di {@link ExerciseCatalog}.
 * Untuk latihan kardio, nilai "reps" dipakai sebagai durasi default (menit).
 */
public final class WorkoutTemplates {

    public static class Item {
        public final String namaLatihan;
        public final int jumlahSet;
        public final int reps;

        Item(String namaLatihan, int jumlahSet, int reps) {
            this.namaLatihan = namaLatihan;
            this.jumlahSet = jumlahSet;
            this.reps = reps;
        }
    }

    public static class Template {
        public final String nama;
        public final String deskripsi;
        public final List<Item> items = new ArrayList<>();

        Template(String nama, String deskripsi) {
            this.nama = nama;
            this.deskripsi = deskripsi;
        }

        /** Tambah satu latihan ke template (fluent). */
        Template add(String namaLatihan, int jumlahSet, int reps) {
            items.add(new Item(namaLatihan, jumlahSet, reps));
            return this;
        }
    }

    private static final List<Template> ALL = new ArrayList<>();

    static {
        ALL.add(new Template("Push Day", "Dada, bahu, dan trisep")
                .add("Bench Press", 4, 8)
                .add("Incline Dumbbell Press", 3, 10)
                .add("Overhead Press", 3, 8)
                .add("Lateral Raise", 3, 12)
                .add("Tricep Pushdown", 3, 12)
                .add("Skull Crusher", 3, 10));

        ALL.add(new Template("Pull Day", "Punggung dan bisep")
                .add("Deadlift", 3, 5)
                .add("Lat Pulldown", 3, 10)
                .add("Barbell Row", 3, 8)
                .add("Seated Cable Row", 3, 10)
                .add("Face Pull", 3, 15)
                .add("Barbell Curl", 3, 10)
                .add("Hammer Curl", 3, 12));

        ALL.add(new Template("Leg Day", "Paha, bokong, dan betis")
                .add("Squat", 4, 8)
                .add("Leg Press", 3, 10)
                .add("Romanian Deadlift", 3, 10)
                .add("Leg Extension", 3, 12)
                .add("Lying Leg Curl", 3, 12)
                .add("Standing Calf Raise", 4, 15));

        ALL.add(new Template("Upper Body", "Seluruh tubuh bagian atas")
                .add("Bench Press", 3, 8)
                .add("Barbell Row", 3, 8)
                .add("Overhead Press", 3, 10)
                .add("Lat Pulldown", 3, 10)
                .add("Barbell Curl", 2, 12)
                .add("Tricep Pushdown", 2, 12));

        ALL.add(new Template("Lower Body", "Seluruh tubuh bagian bawah")
                .add("Squat", 4, 8)
                .add("Romanian Deadlift", 3, 10)
                .add("Lunges", 3, 10)
                .add("Lying Leg Curl", 3, 12)
                .add("Hip Thrust", 3, 10)
                .add("Standing Calf Raise", 3, 15));

        ALL.add(new Template("Full Body Pemula", "Gerakan dasar untuk seluruh tubuh")
                .add("Squat", 3, 10)
                .add("Bench Press", 3, 10)
                .add("Lat Pulldown", 3, 10)
                .add("Dumbbell Shoulder Press", 3, 10)
                .add("Crunch", 3, 15));

        ALL.add(new Template("Dada & Trisep", "Fokus dada dan lengan belakang")
                .add("Bench Press", 4, 8)
                .add("Incline Dumbbell Press", 3, 10)
                .add("Cable Crossover", 3, 12)
                .add("Dips", 3, 10)
                .add("Skull Crusher", 3, 10)
                .add("Tricep Pushdown", 3, 12));

        ALL.add(new Template("Punggung & Bisep", "Fokus punggung dan lengan depan")
                .add("Pull Up", 3, 8)
                .add("Barbell Row", 3, 8)
                .add("Seated Cable Row", 3, 10)
                .add("Dumbbell Curl", 3, 10)
                .add("Hammer Curl", 3, 12)
                .add("Cable Curl", 2, 12));

        ALL.add(new Template("Bahu & Core", "Bahu dan otot perut")
                .add("Overhead Press", 4, 8)
                .add("Lateral Raise", 4, 12)
                .add("Rear Delt Fly", 3, 12)
                .add("Shrug", 3, 12)
                .add("Hanging Leg Raise", 3, 12)
                .add("Cable Crunch", 3, 15));

        ALL.add(new Template("Kardio & Core", "Pembakaran kalori dan perut")
                .add("Lari", 1, 20)
                .add("Sepeda Statis", 1, 15)
                .add("Crunch", 3, 20)
                .add("Leg Raise", 3, 15)
                .add("Russian Twist", 3, 20));

        ALL.add(new Template("Calisthenics", "Latihan dengan berat badan sendiri")
                .add("Push Up", 4, 15)
                .add("Pull Up", 4, 8)
                .add("Dips", 3, 10)
                .add("Burpee", 3, 12)
                .add("Leg Raise", 3, 15));
    }

    private WorkoutTemplates() {
    }

    public static List<Template> getAll() {
        return ALL;
    }
}
