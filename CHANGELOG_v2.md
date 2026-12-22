# Gym App v2.0 — ringkasan perubahan

## Latihan
- Katalog 89 latihan gym (Dada, Punggung, Bahu, Bisep, Trisep, Kaki, Core, Kardio, Full Body) lengkap dengan peralatan & nilai MET.
- Form latihan baru: dikelompokkan per gerakan, tiap gerakan punya banyak set.
  Ketuk nomor set untuk ganti jenis: Normal / Pemanasan (W) / Dropset (D) / Failure (F).
- Latihan kardio dicatat dengan menit + km.
- 11 template program (Push, Pull, Leg, Upper, Lower, Full Body, dst) + buat latihan sendiri.
- Info "Terakhir: 60×10, 60×8" dan hint angka dari sesi sebelumnya.
- Stopwatch sesi (durasi terisi otomatis), timer istirahat 30/60/90/120 detik, layar tetap menyala.
- Deteksi rekor baru saat simpan, ringkasan hasil sesi.
- Kalori dihitung dari MET x berat badan x durasi (bukan lagi 5 kkal/menit).
- Volume = repetisi x beban (sebelumnya hanya menjumlah kg).

## Riwayat
- Nama sesi, detail dikelompokkan per latihan, hapus sesi, tombol "Ulangi Latihan Ini".

## Profil
- Foto profil (galeri, otomatis dipotong persegi), bio, tanggal lahir, jenis kelamin, tinggi,
  berat awal, berat target, tujuan, level, target latihan per minggu, lokasi gym.
- BMI, usia, streak, progres target mingguan, daftar rekor pribadi.
- Ganti password.

## Data & keamanan
- Database naik ke versi 2 dengan MIGRASI (data lama tidak dihapus).
- Password di-hash (SHA-256 + salt); akun lama otomatis di-upgrade saat login.
- Register: validasi format email, password minimal 6 karakter, email tidak boleh ganda.
- Home: diagram "Workout Type" kini memakai data asli, bukan angka dummy.
