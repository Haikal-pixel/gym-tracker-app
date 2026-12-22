package com.haikal.gym_app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.haikal.gym_app.models.CatatanTubuh;
import com.haikal.gym_app.models.DetailLatihan;
import com.haikal.gym_app.models.MasterLatihan;
import com.haikal.gym_app.models.PersonalRecord;
import com.haikal.gym_app.models.SesiLatihan;
import com.haikal.gym_app.models.User;
import com.haikal.gym_app.utils.ExerciseCatalog;
import com.haikal.gym_app.utils.PasswordUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    // Nama Database dan Versi
    private static final String DATABASE_NAME = "gym_tracker.db";
    private static final int DATABASE_VERSION = 2;

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    // Nama Tabel
    public static final String TABLE_USERS = "users";
    public static final String TABLE_MASTER_LATIHAN = "master_latihan";
    public static final String TABLE_SESI_LATIHAN = "sesi_latihan";
    public static final String TABLE_DETAIL_LATIHAN = "detail_latihan";
    public static final String TABLE_CATATAN_TUBUH = "catatan_tubuh";

    // Set pemanasan tidak dihitung ke volume dan rekor.
    private static final String BUKAN_PEMANASAN = "COALESCE(d.tipe_set,'Normal')<>'Pemanasan'";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ------------------------------------------------------------------
    // Pembuatan & migrasi database
    // ------------------------------------------------------------------

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama TEXT, " +
                "email TEXT, " +
                "password TEXT, " +
                "tinggi_badan REAL, " +
                "berat_badan_awal REAL, " +
                "foto_path TEXT, " +
                "bio TEXT, " +
                "tanggal_lahir TEXT, " +
                "jenis_kelamin TEXT, " +
                "berat_target REAL DEFAULT 0, " +
                "tujuan TEXT, " +
                "level TEXT, " +
                "target_mingguan INTEGER DEFAULT 0, " +
                "lokasi_gym TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_MASTER_LATIHAN + " (" +
                "id_latihan INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama_latihan TEXT, " +
                "kategori TEXT, " +
                "met_value REAL, " +
                "peralatan TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_SESI_LATIHAN + " (" +
                "id_sesi INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "tanggal TEXT, " +
                "durasi_total_menit INTEGER, " +
                "total_kalori INTEGER, " +
                "catatan TEXT, " +
                "nama_sesi TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_DETAIL_LATIHAN + " (" +
                "id_detail INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "sesi_id INTEGER, " +
                "latihan_id INTEGER, " +
                "set_ke INTEGER, " +
                "repetisi INTEGER, " +
                "beban_kg REAL, " +
                "tipe_set TEXT DEFAULT 'Normal', " +
                "durasi_menit INTEGER DEFAULT 0, " +
                "jarak_km REAL DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLE_CATATAN_TUBUH + " (" +
                "id_catatan INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "tanggal TEXT, " +
                "berat_badan REAL)");

        syncMasterLatihan(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Data user dan riwayat latihan TIDAK dihapus; hanya kolom/tabel baru yang ditambahkan.
        if (oldVersion < 2) {
            tambahKolom(db, TABLE_USERS, "foto_path TEXT");
            tambahKolom(db, TABLE_USERS, "bio TEXT");
            tambahKolom(db, TABLE_USERS, "tanggal_lahir TEXT");
            tambahKolom(db, TABLE_USERS, "jenis_kelamin TEXT");
            tambahKolom(db, TABLE_USERS, "berat_target REAL DEFAULT 0");
            tambahKolom(db, TABLE_USERS, "tujuan TEXT");
            tambahKolom(db, TABLE_USERS, "level TEXT");
            tambahKolom(db, TABLE_USERS, "target_mingguan INTEGER DEFAULT 0");
            tambahKolom(db, TABLE_USERS, "lokasi_gym TEXT");

            tambahKolom(db, TABLE_MASTER_LATIHAN, "peralatan TEXT");

            tambahKolom(db, TABLE_SESI_LATIHAN, "nama_sesi TEXT");

            tambahKolom(db, TABLE_DETAIL_LATIHAN, "tipe_set TEXT DEFAULT 'Normal'");
            tambahKolom(db, TABLE_DETAIL_LATIHAN, "durasi_menit INTEGER DEFAULT 0");
            tambahKolom(db, TABLE_DETAIL_LATIHAN, "jarak_km REAL DEFAULT 0");

            syncMasterLatihan(db);
        }
    }

    private void tambahKolom(SQLiteDatabase db, String tabel, String definisi) {
        try {
            db.execSQL("ALTER TABLE " + tabel + " ADD COLUMN " + definisi);
        } catch (SQLException e) {
            // Kolom sudah ada; aman diabaikan.
            Log.w(TAG, "Lewati kolom: " + definisi + " (" + e.getMessage() + ")");
        }
    }

    /**
     * Samakan master latihan dengan katalog: latihan yang sudah ada (cocok nama) di-update,
     * yang belum ada ditambahkan. Id latihan lama tidak berubah, jadi riwayat tetap utuh.
     */
    private void syncMasterLatihan(SQLiteDatabase db) {
        for (String[] row : ExerciseCatalog.DATA) {
            String nama = row[0];

            ContentValues values = new ContentValues();
            values.put("nama_latihan", nama);
            values.put("kategori", row[1]);
            values.put("peralatan", row[2]);
            values.put("met_value", Double.parseDouble(row[3]));

            long idAda = -1;
            Cursor cursor = db.rawQuery(
                    "SELECT id_latihan FROM " + TABLE_MASTER_LATIHAN + " WHERE nama_latihan=?",
                    new String[]{nama});
            if (cursor.moveToFirst()) {
                idAda = cursor.getLong(0);
            }
            cursor.close();

            if (idAda != -1) {
                db.update(TABLE_MASTER_LATIHAN, values, "id_latihan=?",
                        new String[]{String.valueOf(idAda)});
            } else {
                db.insert(TABLE_MASTER_LATIHAN, null, values);
            }
        }
    }

    // ------------------------------------------------------------------
    // Helper cursor
    // ------------------------------------------------------------------

    private static String str(Cursor c, String kolom) {
        int i = c.getColumnIndex(kolom);
        return (i < 0 || c.isNull(i)) ? null : c.getString(i);
    }

    private static double dbl(Cursor c, String kolom) {
        int i = c.getColumnIndex(kolom);
        return (i < 0 || c.isNull(i)) ? 0 : c.getDouble(i);
    }

    private static int num(Cursor c, String kolom) {
        int i = c.getColumnIndex(kolom);
        return (i < 0 || c.isNull(i)) ? 0 : c.getInt(i);
    }

    private static String format(Calendar calendar) {
        return new SimpleDateFormat(DATE_PATTERN, Locale.US).format(calendar.getTime());
    }

    // ------------------------------------------------------------------
    // User & profil
    // ------------------------------------------------------------------

    private User cursorToUser(Cursor c) {
        User user = new User(
                num(c, "id"), str(c, "nama"), str(c, "email"), str(c, "password"),
                dbl(c, "tinggi_badan"), dbl(c, "berat_badan_awal"));
        user.setFotoPath(str(c, "foto_path"));
        user.setBio(str(c, "bio"));
        user.setTanggalLahir(str(c, "tanggal_lahir"));
        user.setJenisKelamin(str(c, "jenis_kelamin"));
        user.setBeratTarget(dbl(c, "berat_target"));
        user.setTujuan(str(c, "tujuan"));
        user.setLevel(str(c, "level"));
        user.setTargetMingguan(num(c, "target_mingguan"));
        user.setLokasiGym(str(c, "lokasi_gym"));
        return user;
    }

    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nama", user.getNama());
        values.put("email", user.getEmail());
        values.put("password", PasswordUtils.hash(user.getPassword()));
        values.put("tinggi_badan", user.getTinggiBadan());
        values.put("berat_badan_awal", user.getBeratBadanAwal());

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    /** Cek apakah email sudah dipakai akun lain (excludeId = id akun yang sedang diedit, atau -1). */
    public boolean isEmailTaken(String email, int excludeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE LOWER(email)=LOWER(?) AND id<>?",
                new String[]{email, String.valueOf(excludeId)});
        boolean taken = cursor.moveToFirst() && cursor.getInt(0) > 0;
        cursor.close();
        return taken;
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE LOWER(email)=LOWER(?)",
                new String[]{email});

        User hasil = null;
        if (cursor.moveToFirst()) {
            do {
                User user = cursorToUser(cursor);
                if (PasswordUtils.verify(password, user.getPassword())) {
                    hasil = user;
                    break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        // Akun lama masih menyimpan password plain text: upgrade ke hash.
        if (hasil != null && !PasswordUtils.isHashed(hasil.getPassword())) {
            ContentValues values = new ContentValues();
            values.put("password", PasswordUtils.hash(password));
            db.update(TABLE_USERS, values, "id=?", new String[]{String.valueOf(hasil.getId())});
        }
        return hasil;
    }

    /**
     * Ambil data user berdasarkan id. Mengembalikan null jika tidak ditemukan.
     */
    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE id=?",
                new String[]{String.valueOf(userId)}
        );

        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    /** Simpan semua data profil yang bisa diedit (kecuali password). */
    public boolean updateProfil(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nama", user.getNama());
        values.put("email", user.getEmail());
        values.put("tinggi_badan", user.getTinggiBadan());
        values.put("berat_badan_awal", user.getBeratBadanAwal());
        values.put("foto_path", user.getFotoPath());
        values.put("bio", user.getBio());
        values.put("tanggal_lahir", user.getTanggalLahir());
        values.put("jenis_kelamin", user.getJenisKelamin());
        values.put("berat_target", user.getBeratTarget());
        values.put("tujuan", user.getTujuan());
        values.put("level", user.getLevel());
        values.put("target_mingguan", user.getTargetMingguan());
        values.put("lokasi_gym", user.getLokasiGym());

        int rows = db.update(TABLE_USERS, values, "id=?", new String[]{String.valueOf(user.getId())});
        return rows > 0;
    }

    /** Ganti password; mengembalikan false kalau password lama salah. */
    public boolean gantiPassword(int userId, String passwordLama, String passwordBaru) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT password FROM " + TABLE_USERS + " WHERE id=?",
                new String[]{String.valueOf(userId)});

        String tersimpan = null;
        if (cursor.moveToFirst()) {
            tersimpan = cursor.getString(0);
        }
        cursor.close();

        if (!PasswordUtils.verify(passwordLama, tersimpan)) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("password", PasswordUtils.hash(passwordBaru));
        return db.update(TABLE_USERS, values, "id=?", new String[]{String.valueOf(userId)}) > 0;
    }

    /** Berat badan terbaru: catatan terakhir, atau berat awal di profil. 0 kalau belum ada. */
    public double getBeratTerbaru(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT berat_badan FROM " + TABLE_CATATAN_TUBUH +
                        " WHERE user_id=? ORDER BY tanggal DESC, id_catatan DESC LIMIT 1",
                new String[]{String.valueOf(userId)});

        double berat = 0;
        if (cursor.moveToFirst()) {
            berat = cursor.getDouble(0);
        }
        cursor.close();

        if (berat > 0) {
            return berat;
        }

        User user = getUserById(userId);
        return user != null ? user.getBeratBadanAwal() : 0;
    }

    // ------------------------------------------------------------------
    // Sesi & detail latihan
    // ------------------------------------------------------------------

    private SesiLatihan cursorToSesi(Cursor c) {
        return new SesiLatihan(
                num(c, "id_sesi"), num(c, "user_id"), str(c, "tanggal"),
                num(c, "durasi_total_menit"), num(c, "total_kalori"),
                str(c, "catatan"), str(c, "nama_sesi"));
    }

    private DetailLatihan cursorToDetail(Cursor c) {
        return new DetailLatihan(
                num(c, "id_detail"), num(c, "sesi_id"), num(c, "latihan_id"),
                num(c, "set_ke"), num(c, "repetisi"), dbl(c, "beban_kg"),
                str(c, "tipe_set"), num(c, "durasi_menit"), dbl(c, "jarak_km"));
    }

    public List<SesiLatihan> getAllSesiLatihan(int userId) {
        List<SesiLatihan> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_SESI_LATIHAN + " WHERE user_id=? ORDER BY tanggal DESC, id_sesi DESC",
                new String[]{String.valueOf(userId)}
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToSesi(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<DetailLatihan> getDetailBySesiId(int sesiId) {
        List<DetailLatihan> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_DETAIL_LATIHAN + " WHERE sesi_id=? ORDER BY id_detail ASC",
                new String[]{String.valueOf(sesiId)}
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToDetail(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public SesiLatihan getSesiById(int sesiId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_SESI_LATIHAN + " WHERE id_sesi=?",
                new String[]{String.valueOf(sesiId)}
        );

        SesiLatihan sesi = null;
        if (cursor.moveToFirst()) {
            sesi = cursorToSesi(cursor);
        }
        cursor.close();
        return sesi;
    }

    /**
     * Simpan satu sesi beserta seluruh set-nya dalam satu transaksi
     * (kalau ada yang gagal, tidak ada data setengah jadi). Mengembalikan id sesi, atau -1.
     */
    public long insertSesiLengkap(SesiLatihan sesi, List<DetailLatihan> details) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues sesiValues = new ContentValues();
            sesiValues.put("user_id", sesi.getUserId());
            sesiValues.put("tanggal", sesi.getTanggal());
            sesiValues.put("durasi_total_menit", sesi.getDurasiTotalMenit());
            sesiValues.put("total_kalori", sesi.getTotalKalori());
            sesiValues.put("catatan", sesi.getCatatan());
            sesiValues.put("nama_sesi", sesi.getNamaSesi());

            long sesiId = db.insert(TABLE_SESI_LATIHAN, null, sesiValues);
            if (sesiId == -1) {
                return -1;
            }

            for (DetailLatihan detail : details) {
                ContentValues values = new ContentValues();
                values.put("sesi_id", sesiId);
                values.put("latihan_id", detail.getLatihanId());
                values.put("set_ke", detail.getSetKe());
                values.put("repetisi", detail.getRepetisi());
                values.put("beban_kg", detail.getBebanKg());
                values.put("tipe_set", detail.getTipeSet());
                values.put("durasi_menit", detail.getDurasiMenit());
                values.put("jarak_km", detail.getJarakKm());
                if (db.insert(TABLE_DETAIL_LATIHAN, null, values) == -1) {
                    return -1;
                }
            }

            db.setTransactionSuccessful();
            return sesiId;
        } finally {
            db.endTransaction();
        }
    }

    public void deleteSesi(int sesiId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_DETAIL_LATIHAN, "sesi_id=?", new String[]{String.valueOf(sesiId)});
            db.delete(TABLE_SESI_LATIHAN, "id_sesi=?", new String[]{String.valueOf(sesiId)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // ------------------------------------------------------------------
    // Statistik
    // ------------------------------------------------------------------

    /** Volume latihan satu sesi = jumlah (repetisi x beban), tanpa set pemanasan. */
    public double getTotalBebanBySesi(int sesiId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(d.repetisi * d.beban_kg) FROM " + TABLE_DETAIL_LATIHAN + " d " +
                        "WHERE d.sesi_id=? AND " + BUKAN_PEMANASAN,
                new String[]{String.valueOf(sesiId)}
        );

        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public int getTotalSetBySesi(int sesiId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_DETAIL_LATIHAN + " WHERE sesi_id=?",
                new String[]{String.valueOf(sesiId)}
        );

        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    /**
     * Jumlah sesi latihan milik user.
     */
    public int getTotalSesiLatihan(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_SESI_LATIHAN + " WHERE user_id=?",
                new String[]{String.valueOf(userId)}
        );

        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    /**
     * Total kalori dari seluruh sesi latihan milik user.
     */
    public int getTotalKalori(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(total_kalori) FROM " + TABLE_SESI_LATIHAN + " WHERE user_id=?",
                new String[]{String.valueOf(userId)}
        );

        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    /**
     * Total volume (repetisi x beban) dari semua sesi milik user.
     */
    public double getTotalBeban(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(d.repetisi * d.beban_kg) FROM " + TABLE_DETAIL_LATIHAN + " d " +
                "INNER JOIN " + TABLE_SESI_LATIHAN + " s ON d.sesi_id = s.id_sesi " +
                "WHERE s.user_id=? AND " + BUKAN_PEMANASAN;
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    /**
     * Kalori untuk 7 hari terakhir.
     * Index 0 = 6 hari lalu, index 6 = hari ini.
     */
    public List<Integer> getKaloriMingguan(int userId) {
        Map<String, Integer> kaloriPerTanggal = new HashMap<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT tanggal, SUM(total_kalori) FROM " + TABLE_SESI_LATIHAN +
                        " WHERE user_id=? GROUP BY tanggal",
                new String[]{String.valueOf(userId)}
        );

        if (cursor.moveToFirst()) {
            do {
                String tanggal = cursor.getString(0);
                if (tanggal == null || tanggal.trim().isEmpty()) {
                    continue;
                }

                // Ambil bagian yyyy-MM-dd saja (antisipasi format tanggal + jam).
                String key = tanggal.trim();
                if (key.length() > 10) {
                    key = key.substring(0, 10);
                }

                int kalori = cursor.getInt(1);
                Integer existing = kaloriPerTanggal.get(key);
                kaloriPerTanggal.put(key, (existing != null ? existing : 0) + kalori);
            } while (cursor.moveToNext());
        }
        cursor.close();

        List<Integer> result = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -6);

        for (int i = 0; i < 7; i++) {
            Integer kalori = kaloriPerTanggal.get(format(calendar));
            result.add(kalori != null ? kalori : 0);
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        return result;
    }

    /** Jumlah sesi latihan pada minggu ini (Senin sampai Minggu). */
    public int getSesiMingguIni(int userId) {
        Calendar mulai = Calendar.getInstance();
        int hariKe = (mulai.get(Calendar.DAY_OF_WEEK) + 5) % 7; // Senin = 0 ... Minggu = 6
        mulai.add(Calendar.DAY_OF_YEAR, -hariKe);
        Calendar akhir = (Calendar) mulai.clone();
        akhir.add(Calendar.DAY_OF_YEAR, 6);

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_SESI_LATIHAN +
                        " WHERE user_id=? AND substr(tanggal,1,10) BETWEEN ? AND ?",
                new String[]{String.valueOf(userId), format(mulai), format(akhir)});

        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    /**
     * Streak: jumlah hari berturut-turut yang ada latihannya. Streak tetap hidup kalau
     * kemarin latihan tapi hari ini belum.
     */
    public int getStreakHari(int userId) {
        Set<String> tanggalLatihan = new HashSet<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT DISTINCT substr(tanggal,1,10) FROM " + TABLE_SESI_LATIHAN + " WHERE user_id=?",
                new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                String t = cursor.getString(0);
                if (t != null) {
                    tanggalLatihan.add(t);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        Calendar hari = Calendar.getInstance();
        if (!tanggalLatihan.contains(format(hari))) {
            hari.add(Calendar.DAY_OF_YEAR, -1);
        }

        int streak = 0;
        while (tanggalLatihan.contains(format(hari))) {
            streak++;
            hari.add(Calendar.DAY_OF_YEAR, -1);
        }
        return streak;
    }

    /**
     * Pembagian kalori hari ini: [0] Cardio, [1] Strength, [2] Running.
     * Kalori tiap sesi dibagi ke tiap baris latihan berdasarkan "bobot waktu"
     * (kardio = durasinya, set beban = kira-kira 2 menit).
     */
    public float[] getDistribusiKaloriHariIni(int userId) {
        float[] hasil = new float[3];
        String hariIni = new SimpleDateFormat(DATE_PATTERN, Locale.US).format(new Date());

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT s.id_sesi, s.total_kalori, m.kategori, m.nama_latihan, d.durasi_menit " +
                        "FROM " + TABLE_DETAIL_LATIHAN + " d " +
                        "INNER JOIN " + TABLE_SESI_LATIHAN + " s ON d.sesi_id = s.id_sesi " +
                        "INNER JOIN " + TABLE_MASTER_LATIHAN + " m ON d.latihan_id = m.id_latihan " +
                        "WHERE s.user_id=? AND substr(s.tanggal,1,10)=?",
                new String[]{String.valueOf(userId), hariIni});

        // id sesi -> kalori sesi, bobot per baris, jenis per baris
        Map<Integer, Float> kaloriSesi = new HashMap<>();
        Map<Integer, List<float[]>> barisSesi = new LinkedHashMap<>();

        if (cursor.moveToFirst()) {
            do {
                int idSesi = cursor.getInt(0);
                float kalori = cursor.getFloat(1);
                boolean kardio = "Kardio".equals(cursor.getString(2));
                String nama = cursor.getString(3);
                int menit = cursor.getInt(4);

                float bobot = kardio ? Math.max(1, menit) : 2f;
                int jenis = kardio ? (nama != null && nama.startsWith("Lari") ? 2 : 0) : 1;

                kaloriSesi.put(idSesi, kalori);
                List<float[]> baris = barisSesi.get(idSesi);
                if (baris == null) {
                    baris = new ArrayList<>();
                    barisSesi.put(idSesi, baris);
                }
                baris.add(new float[]{bobot, jenis});
            } while (cursor.moveToNext());
        }
        cursor.close();

        for (Map.Entry<Integer, List<float[]>> entry : barisSesi.entrySet()) {
            float kalori = kaloriSesi.get(entry.getKey());
            float totalBobot = 0;
            for (float[] baris : entry.getValue()) {
                totalBobot += baris[0];
            }
            if (totalBobot <= 0) {
                continue;
            }
            for (float[] baris : entry.getValue()) {
                hasil[(int) baris[1]] += kalori * baris[0] / totalBobot;
            }
        }
        return hasil;
    }

    // ------------------------------------------------------------------
    // Rekor pribadi & performa terakhir
    // ------------------------------------------------------------------

    /** Beban terberat yang pernah diangkat user untuk satu latihan (tanpa pemanasan). */
    public double getMaxBebanLatihan(int userId, int latihanId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT MAX(d.beban_kg) FROM " + TABLE_DETAIL_LATIHAN + " d " +
                        "INNER JOIN " + TABLE_SESI_LATIHAN + " s ON d.sesi_id = s.id_sesi " +
                        "WHERE s.user_id=? AND d.latihan_id=? AND " + BUKAN_PEMANASAN,
                new String[]{String.valueOf(userId), String.valueOf(latihanId)});

        double max = 0;
        if (cursor.moveToFirst()) {
            max = cursor.getDouble(0);
        }
        cursor.close();
        return max;
    }

    /** Set-set dari sesi terakhir yang memuat latihan ini (kosong kalau belum pernah). */
    public List<DetailLatihan> getRiwayatTerakhir(int userId, int latihanId) {
        List<DetailLatihan> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT s.id_sesi FROM " + TABLE_SESI_LATIHAN + " s " +
                        "INNER JOIN " + TABLE_DETAIL_LATIHAN + " d ON d.sesi_id = s.id_sesi " +
                        "WHERE s.user_id=? AND d.latihan_id=? " +
                        "ORDER BY s.tanggal DESC, s.id_sesi DESC LIMIT 1",
                new String[]{String.valueOf(userId), String.valueOf(latihanId)});

        int sesiId = -1;
        if (cursor.moveToFirst()) {
            sesiId = cursor.getInt(0);
        }
        cursor.close();

        if (sesiId == -1) {
            return list;
        }

        cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_DETAIL_LATIHAN +
                        " WHERE sesi_id=? AND latihan_id=? ORDER BY id_detail ASC",
                new String[]{String.valueOf(sesiId), String.valueOf(latihanId)});
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToDetail(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    /**
     * Rekor terbaik per latihan beban (diukur dari estimasi 1RM rumus Epley),
     * diurutkan dari yang paling baru dicapai.
     */
    public List<PersonalRecord> getPersonalRecords(int userId, int limit) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT d.latihan_id, m.nama_latihan, d.beban_kg, d.repetisi, s.tanggal " +
                        "FROM " + TABLE_DETAIL_LATIHAN + " d " +
                        "INNER JOIN " + TABLE_SESI_LATIHAN + " s ON d.sesi_id = s.id_sesi " +
                        "INNER JOIN " + TABLE_MASTER_LATIHAN + " m ON d.latihan_id = m.id_latihan " +
                        "WHERE s.user_id=? AND d.beban_kg > 0 AND d.repetisi > 0 AND " + BUKAN_PEMANASAN,
                new String[]{String.valueOf(userId)});

        Map<Integer, PersonalRecord> terbaik = new HashMap<>();
        if (cursor.moveToFirst()) {
            do {
                int latihanId = cursor.getInt(0);
                String nama = cursor.getString(1);
                double beban = cursor.getDouble(2);
                int reps = cursor.getInt(3);
                String tanggal = cursor.getString(4);

                double e1rm = reps == 1 ? beban : beban * (1 + reps / 30.0);
                PersonalRecord lama = terbaik.get(latihanId);
                if (lama == null || e1rm > lama.getEstimasi1RM()) {
                    terbaik.put(latihanId, new PersonalRecord(nama, beban, reps, e1rm, tanggal));
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        List<PersonalRecord> hasil = new ArrayList<>(terbaik.values());
        Collections.sort(hasil, new Comparator<PersonalRecord>() {
            @Override
            public int compare(PersonalRecord a, PersonalRecord b) {
                String ta = a.getTanggal() != null ? a.getTanggal() : "";
                String tb = b.getTanggal() != null ? b.getTanggal() : "";
                int byTanggal = tb.compareTo(ta);
                if (byTanggal != 0) {
                    return byTanggal;
                }
                return Double.compare(b.getEstimasi1RM(), a.getEstimasi1RM());
            }
        });

        if (limit > 0 && hasil.size() > limit) {
            return new ArrayList<>(hasil.subList(0, limit));
        }
        return hasil;
    }

    // ------------------------------------------------------------------
    // Berat badan
    // ------------------------------------------------------------------

    /**
     * Simpan catatan berat badan. Mengembalikan id baris baru, atau -1 jika gagal.
     */
    public long insertCatatanTubuh(CatatanTubuh catatan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", catatan.getUserId());
        values.put("tanggal", catatan.getTanggal());
        values.put("berat_badan", catatan.getBeratBadan());
        return db.insert(TABLE_CATATAN_TUBUH, null, values);
    }

    // Ambil Semua Riwayat Berat Badan
    public List<CatatanTubuh> getAllCatatanTubuh(int userId) {
        List<CatatanTubuh> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATATAN_TUBUH + " WHERE user_id=? ORDER BY tanggal ASC", new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                list.add(new CatatanTubuh(
                        cursor.getInt(0), cursor.getInt(1),
                        cursor.getString(2), cursor.getDouble(3)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ------------------------------------------------------------------
    // Master latihan
    // ------------------------------------------------------------------

    /** Semua latihan, diurutkan per kelompok otot lalu nama. */
    public List<MasterLatihan> getAllMasterLatihan() {
        List<MasterLatihan> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MASTER_LATIHAN, null);

        if (cursor.moveToFirst()) {
            do {
                String kategori = str(cursor, "kategori");
                list.add(new MasterLatihan(
                        num(cursor, "id_latihan"), str(cursor, "nama_latihan"),
                        kategori != null ? kategori : "", dbl(cursor, "met_value"),
                        str(cursor, "peralatan")
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        Collections.sort(list, new Comparator<MasterLatihan>() {
            @Override
            public int compare(MasterLatihan a, MasterLatihan b) {
                int byKategori = Integer.compare(
                        ExerciseCatalog.indexKategori(a.getKategori()),
                        ExerciseCatalog.indexKategori(b.getKategori()));
                if (byKategori != 0) {
                    return byKategori;
                }
                String na = a.getNamaLatihan() != null ? a.getNamaLatihan() : "";
                String nb = b.getNamaLatihan() != null ? b.getNamaLatihan() : "";
                return String.CASE_INSENSITIVE_ORDER.compare(na, nb);
            }
        });
        return list;
    }

    /** Tambah latihan buatan sendiri. Mengembalikan id baru, atau -1 kalau namanya sudah ada. */
    public long insertMasterLatihan(String nama, String kategori, String peralatan, double met) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_MASTER_LATIHAN + " WHERE LOWER(nama_latihan)=LOWER(?)",
                new String[]{nama});
        boolean sudahAda = cursor.moveToFirst() && cursor.getInt(0) > 0;
        cursor.close();
        if (sudahAda) {
            return -1;
        }

        ContentValues values = new ContentValues();
        values.put("nama_latihan", nama);
        values.put("kategori", kategori);
        values.put("peralatan", peralatan);
        values.put("met_value", met);
        return db.insert(TABLE_MASTER_LATIHAN, null, values);
    }
}
