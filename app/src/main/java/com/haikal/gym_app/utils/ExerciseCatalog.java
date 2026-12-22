package com.haikal.gym_app.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Daftar latihan yang umum ada di gym. Format baris: {nama, kategori (kelompok otot), peralatan, MET}.
 * Lima latihan pertama sama dengan versi lama aplikasi supaya id dan riwayat lama tidak berubah.
 * Nilai MET adalah perkiraan (Compendium of Physical Activities), jadi kalori hanya estimasi.
 */
public final class ExerciseCatalog {

    public static final List<String> KATEGORI = Collections.unmodifiableList(Arrays.asList(
            "Dada", "Punggung", "Bahu", "Bisep", "Trisep", "Kaki", "Core", "Kardio", "Full Body"));

    public static final List<String> PERALATAN = Collections.unmodifiableList(Arrays.asList(
            "Barbell", "Dumbbell", "Cable", "Mesin", "Bodyweight", "Alat Lain"));

    public static final String[][] DATA = {
            // --- latihan versi lama (urutan jangan diubah) ---
            {"Bench Press", "Dada", "Barbell", "5.0"},
            {"Squat", "Kaki", "Barbell", "5.5"},
            {"Lari", "Kardio", "Bodyweight", "8.0"},
            {"Angkat Beban", "Full Body", "Alat Lain", "6.0"},
            {"Push Up", "Dada", "Bodyweight", "4.5"},

            // --- Dada ---
            {"Incline Bench Press", "Dada", "Barbell", "5.0"},
            {"Decline Bench Press", "Dada", "Barbell", "5.0"},
            {"Dumbbell Bench Press", "Dada", "Dumbbell", "5.0"},
            {"Incline Dumbbell Press", "Dada", "Dumbbell", "5.0"},
            {"Dumbbell Fly", "Dada", "Dumbbell", "4.0"},
            {"Cable Crossover", "Dada", "Cable", "4.0"},
            {"Chest Press Machine", "Dada", "Mesin", "4.5"},
            {"Pec Deck Fly", "Dada", "Mesin", "4.0"},
            {"Dips", "Dada", "Bodyweight", "5.0"},

            // --- Punggung ---
            {"Deadlift", "Punggung", "Barbell", "6.0"},
            {"Barbell Row", "Punggung", "Barbell", "5.5"},
            {"Dumbbell Row", "Punggung", "Dumbbell", "5.0"},
            {"T-Bar Row", "Punggung", "Barbell", "5.5"},
            {"Lat Pulldown", "Punggung", "Cable", "4.5"},
            {"Pull Up", "Punggung", "Bodyweight", "6.0"},
            {"Chin Up", "Punggung", "Bodyweight", "6.0"},
            {"Assisted Pull Up", "Punggung", "Mesin", "4.5"},
            {"Seated Cable Row", "Punggung", "Cable", "4.5"},
            {"Straight Arm Pulldown", "Punggung", "Cable", "4.0"},
            {"Back Extension", "Punggung", "Bodyweight", "4.0"},

            // --- Bahu ---
            {"Overhead Press", "Bahu", "Barbell", "5.0"},
            {"Dumbbell Shoulder Press", "Bahu", "Dumbbell", "5.0"},
            {"Arnold Press", "Bahu", "Dumbbell", "5.0"},
            {"Shoulder Press Machine", "Bahu", "Mesin", "4.5"},
            {"Lateral Raise", "Bahu", "Dumbbell", "3.5"},
            {"Front Raise", "Bahu", "Dumbbell", "3.5"},
            {"Rear Delt Fly", "Bahu", "Dumbbell", "3.5"},
            {"Face Pull", "Bahu", "Cable", "3.5"},
            {"Upright Row", "Bahu", "Barbell", "4.5"},
            {"Shrug", "Bahu", "Dumbbell", "4.0"},

            // --- Bisep ---
            {"Barbell Curl", "Bisep", "Barbell", "4.0"},
            {"Dumbbell Curl", "Bisep", "Dumbbell", "3.5"},
            {"Hammer Curl", "Bisep", "Dumbbell", "3.5"},
            {"Preacher Curl", "Bisep", "Barbell", "3.5"},
            {"Concentration Curl", "Bisep", "Dumbbell", "3.5"},
            {"Incline Dumbbell Curl", "Bisep", "Dumbbell", "3.5"},
            {"Cable Curl", "Bisep", "Cable", "3.5"},

            // --- Trisep ---
            {"Tricep Pushdown", "Trisep", "Cable", "3.5"},
            {"Skull Crusher", "Trisep", "Barbell", "4.0"},
            {"Overhead Tricep Extension", "Trisep", "Dumbbell", "3.5"},
            {"Close Grip Bench Press", "Trisep", "Barbell", "5.0"},
            {"Tricep Kickback", "Trisep", "Dumbbell", "3.5"},
            {"Bench Dips", "Trisep", "Bodyweight", "4.5"},

            // --- Kaki ---
            {"Front Squat", "Kaki", "Barbell", "5.5"},
            {"Goblet Squat", "Kaki", "Dumbbell", "5.0"},
            {"Leg Press", "Kaki", "Mesin", "5.0"},
            {"Hack Squat", "Kaki", "Mesin", "5.0"},
            {"Lunges", "Kaki", "Dumbbell", "5.0"},
            {"Bulgarian Split Squat", "Kaki", "Dumbbell", "5.5"},
            {"Romanian Deadlift", "Kaki", "Barbell", "5.5"},
            {"Leg Extension", "Kaki", "Mesin", "4.0"},
            {"Lying Leg Curl", "Kaki", "Mesin", "4.0"},
            {"Seated Leg Curl", "Kaki", "Mesin", "4.0"},
            {"Hip Thrust", "Kaki", "Barbell", "5.0"},
            {"Hip Abduction", "Kaki", "Mesin", "3.5"},
            {"Step Up", "Kaki", "Dumbbell", "5.0"},
            {"Standing Calf Raise", "Kaki", "Mesin", "3.5"},
            {"Seated Calf Raise", "Kaki", "Mesin", "3.5"},

            // --- Core ---
            {"Plank", "Core", "Bodyweight", "3.8"},
            {"Side Plank", "Core", "Bodyweight", "3.8"},
            {"Crunch", "Core", "Bodyweight", "3.8"},
            {"Sit Up", "Core", "Bodyweight", "3.8"},
            {"Leg Raise", "Core", "Bodyweight", "4.0"},
            {"Hanging Leg Raise", "Core", "Bodyweight", "4.5"},
            {"Russian Twist", "Core", "Bodyweight", "4.0"},
            {"Cable Crunch", "Core", "Cable", "4.0"},
            {"Ab Wheel Rollout", "Core", "Alat Lain", "4.5"},
            {"Mountain Climber", "Core", "Bodyweight", "8.0"},

            // --- Kardio ---
            {"Jalan Cepat", "Kardio", "Bodyweight", "4.3"},
            {"Treadmill Incline Walk", "Kardio", "Mesin", "5.0"},
            {"Sepeda Statis", "Kardio", "Mesin", "7.0"},
            {"Elliptical", "Kardio", "Mesin", "5.0"},
            {"Stair Climber", "Kardio", "Mesin", "8.0"},
            {"Rowing Machine", "Kardio", "Mesin", "7.0"},
            {"Lompat Tali", "Kardio", "Alat Lain", "10.0"},
            {"HIIT", "Kardio", "Bodyweight", "8.0"},
            {"Berenang", "Kardio", "Bodyweight", "6.0"},

            // --- Full Body ---
            {"Burpee", "Full Body", "Bodyweight", "8.0"},
            {"Kettlebell Swing", "Full Body", "Alat Lain", "6.0"},
            {"Clean and Press", "Full Body", "Barbell", "6.0"},
            {"Thruster", "Full Body", "Barbell", "6.5"},
            {"Battle Rope", "Full Body", "Alat Lain", "8.0"},
            {"Farmer's Walk", "Full Body", "Dumbbell", "5.0"},
            {"Sled Push", "Full Body", "Alat Lain", "7.0"},
    };

    private ExerciseCatalog() {
    }

    /** Urutan kategori untuk pengurutan daftar; kategori tak dikenal ditaruh paling akhir. */
    public static int indexKategori(String kategori) {
        int idx = KATEGORI.indexOf(kategori);
        return idx >= 0 ? idx : KATEGORI.size();
    }
}
