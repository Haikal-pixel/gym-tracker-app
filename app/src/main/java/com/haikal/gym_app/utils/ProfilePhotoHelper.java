package com.haikal.gym_app.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.haikal.gym_app.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ProfilePhotoHelper {

    private static final int UKURAN_FOTO = 512;
    private static final String FOLDER = "profile";

    private ProfilePhotoHelper() {
    }

    /**
     * Baca gambar pilihan user, perbaiki rotasi EXIF, potong jadi persegi, kecilkan ke 512px,
     * lalu simpan di penyimpanan internal aplikasi. Mengembalikan path file, atau null kalau gagal.
     */
    public static String simpanFoto(Context context, Uri uri, int userId) {
        ContentResolver resolver = context.getContentResolver();
        Bitmap sumber = null;
        Bitmap diputar = null;
        Bitmap kotak = null;
        Bitmap akhir = null;

        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = resolver.openInputStream(uri)) {
                if (in == null) {
                    return null;
                }
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }

            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= UKURAN_FOTO
                    && bounds.outHeight / (sample * 2) >= UKURAN_FOTO) {
                sample *= 2;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            try (InputStream in = resolver.openInputStream(uri)) {
                if (in == null) {
                    return null;
                }
                sumber = BitmapFactory.decodeStream(in, null, opts);
            }
            if (sumber == null) {
                return null;
            }

            int orientasi = ExifInterface.ORIENTATION_NORMAL;
            try (InputStream in = resolver.openInputStream(uri)) {
                if (in != null) {
                    orientasi = new ExifInterface(in).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                }
            } catch (IOException ignored) {
                // tanpa info EXIF, anggap orientasi normal
            }

            Matrix matrix = buatMatrix(orientasi);
            diputar = Bitmap.createBitmap(sumber, 0, 0, sumber.getWidth(), sumber.getHeight(), matrix, true);

            int sisi = Math.min(diputar.getWidth(), diputar.getHeight());
            int x = (diputar.getWidth() - sisi) / 2;
            int y = (diputar.getHeight() - sisi) / 2;
            kotak = Bitmap.createBitmap(diputar, x, y, sisi, sisi);

            akhir = sisi > UKURAN_FOTO
                    ? Bitmap.createScaledBitmap(kotak, UKURAN_FOTO, UKURAN_FOTO, true)
                    : kotak;

            File folder = new File(context.getFilesDir(), FOLDER);
            if (!folder.exists() && !folder.mkdirs()) {
                return null;
            }
            File file = new File(folder, "profile_" + userId + "_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream out = new FileOutputStream(file)) {
                akhir.compress(Bitmap.CompressFormat.JPEG, 88, out);
            }
            return file.getAbsolutePath();
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            return null;
        } finally {
            if (akhir != null && akhir != kotak) {
                akhir.recycle();
            }
            if (kotak != null && kotak != diputar) {
                kotak.recycle();
            }
            if (diputar != null && diputar != sumber) {
                diputar.recycle();
            }
            if (sumber != null) {
                sumber.recycle();
            }
        }
    }

    private static Matrix buatMatrix(int orientasi) {
        Matrix m = new Matrix();
        switch (orientasi) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                m.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                m.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                m.postRotate(270);
                break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                m.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                m.postScale(1, -1);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                m.postRotate(90);
                m.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                m.postRotate(270);
                m.postScale(-1, 1);
                break;
            default:
                break;
        }
        return m;
    }

    public static void hapusFile(String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        File file = new File(path);
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    /** Tampilkan foto ke ImageView; kalau belum ada foto, tampilkan ikon profil bawaan. */
    public static void tampilkan(ImageView imageView, String path) {
        Context context = imageView.getContext();
        Bitmap bitmap = null;

        if (path != null && !path.isEmpty() && new File(path).exists()) {
            bitmap = BitmapFactory.decodeFile(path);
        }

        if (bitmap != null) {
            imageView.setPadding(0, 0, 0, 0);
            imageView.setImageTintList(null);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setImageBitmap(bitmap);
        } else {
            int pad = Math.round(28 * context.getResources().getDisplayMetrics().density);
            imageView.setPadding(pad, pad, pad, pad);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageView.setImageResource(R.drawable.ic_profile);
            imageView.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.coral)));
        }
    }
}
