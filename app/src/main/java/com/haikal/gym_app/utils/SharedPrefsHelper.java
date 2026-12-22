package com.haikal.gym_app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public final class SharedPrefsHelper {

    public static final String PREFS_NAME = "gym_prefs";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_NAMA_USER = "nama_user";

    private SharedPrefsHelper() {
    }

    public static SharedPreferences get(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int getUserId(Context context) {
        return get(context).getInt(KEY_USER_ID, -1);
    }

    public static void setNamaUser(Context context, String nama) {
        get(context).edit().putString(KEY_NAMA_USER, nama).apply();
    }
}
