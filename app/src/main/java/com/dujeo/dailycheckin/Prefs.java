package com.dujeo.dailycheckin;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** 本地存储：授权状态、勾选打卡的应用、每日完成记录、提醒设置。 */
final class Prefs {
    private static final String NAME = "dailycheckin.v1";
    private static final String K_AUTHORIZED = "authorized";
    private static final String K_SELECTED = "selected_pkgs";
    private static final String K_REMIND_ON = "remind_on";
    private static final String K_REMIND_HOUR = "remind_hour";
    private static final String K_REMIND_MIN = "remind_min";
    private static final String PREFIX_DONE = "done_";

    private final SharedPreferences sp;

    Prefs(Context c) {
        sp = c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    boolean isAuthorized() { return sp.getBoolean(K_AUTHORIZED, false); }
    void setAuthorized(boolean v) { sp.edit().putBoolean(K_AUTHORIZED, v).apply(); }

    Set<String> getSelected() {
        Set<String> s = sp.getStringSet(K_SELECTED, null);
        return s == null ? new HashSet<String>() : new HashSet<String>(s);
    }
    void setSelected(Set<String> s) {
        sp.edit().putStringSet(K_SELECTED, s == null ? Collections.<String>emptySet() : s).apply();
    }
    boolean isSelected(String pkg) { return getSelected().contains(pkg); }
    void setSelected(String pkg, boolean on) {
        Set<String> s = getSelected();
        if (on) s.add(pkg); else s.remove(pkg);
        setSelected(s);
    }

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    Set<String> getDone() { return getDone(today()); }
    Set<String> getDone(String date) {
        Set<String> s = sp.getStringSet(PREFIX_DONE + date, null);
        return s == null ? new HashSet<String>() : new HashSet<String>(s);
    }
    void setDone(String pkg, boolean done) { setDone(pkg, done, today()); }
    void setDone(String pkg, boolean done, String date) {
        Set<String> s = getDone(date);
        if (done) s.add(pkg); else s.remove(pkg);
        sp.edit().putStringSet(PREFIX_DONE + date, s).apply();
    }
    boolean isDone(String pkg) { return getDone().contains(pkg); }

    boolean isRemindOn() { return sp.getBoolean(K_REMIND_ON, true); }
    void setRemindOn(boolean v) { sp.edit().putBoolean(K_REMIND_ON, v).apply(); }
    int getRemindHour() { return sp.getInt(K_REMIND_HOUR, 9); }
    int getRemindMin() { return sp.getInt(K_REMIND_MIN, 0); }
    void setRemindTime(int hour, int min) {
        sp.edit().putInt(K_REMIND_HOUR, hour).putInt(K_REMIND_MIN, min).apply();
    }
}
