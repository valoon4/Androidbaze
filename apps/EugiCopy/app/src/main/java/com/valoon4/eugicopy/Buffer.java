package com.valoon4.eugicopy;
import android.content.Context;
import android.content.SharedPreferences;

final class Buffer {
    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("local", Context.MODE_PRIVATE); }
    static String read(Context c) { return prefs(c).getString("buffer", ""); }
    static boolean save(Context c, String text) { return prefs(c).edit().putString("buffer", text).commit(); }
    static boolean add(Context c, String text, boolean prepend) {
        String old = read(c);
        if (text.isEmpty()) return true;
        return save(c, old.isEmpty() ? text : prepend ? text + "\n" + old : old + "\n" + text);
    }
}
