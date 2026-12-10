package com.dujeo.dailycheckin;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Set;

/** 每日定时提醒：把当天未完成的打卡应用列成通知。 */
public final class ReminderReceiver extends BroadcastReceiver {
    private static final String TAG = "DailyCheckin";
    private static final String CHANNEL = "daily_checkin";
    private static final int REQ = 1001;

    @Override
    public void onReceive(Context c, Intent intent) {
        if (intent != null && "TEST".equals(intent.getAction())) {
            notifyNow(c, true);
            return;
        }
        Prefs prefs = new Prefs(c);
        if (!prefs.isAuthorized() || !prefs.isRemindOn()) return;
        notifyNow(c, false);
        scheduleNext(c); // 续订下一天，防止系统清理闹钟后失效
    }

    /** 计算下一次触发时间并登记闹钟。 */
    static void schedule(Context c) {
        Prefs prefs = new Prefs(c);
        if (!prefs.isAuthorized() || !prefs.isRemindOn()) {
            cancel(c);
            return;
        }
        scheduleNext(c);
    }

    private static void scheduleNext(Context c) {
        Prefs prefs = new Prefs(c);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, prefs.getRemindHour());
        cal.set(Calendar.MINUTE, prefs.getRemindMin());
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = pending(c);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        } else {
            am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        }
        Log.i(TAG, "next reminder at " + cal.getTime());
    }

    static void cancel(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pending(c));
    }

    private static PendingIntent pending(Context c) {
        Intent i = new Intent(c, ReminderReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c, REQ, i, flags);
    }

    static void test(Context c) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.setAction("TEST");
        c.sendBroadcast(i);
    }

    private static void notifyNow(Context c, boolean force) {
        Prefs prefs = new Prefs(c);
        Set<String> selected = prefs.getSelected();
        Set<String> done = prefs.getDone();
        List<String> pending = new ArrayList<String>();
        for (String pkg : selected) {
            if (!done.contains(pkg)) pending.add(pkg);
        }

        String title;
        String text;
        if (pending.isEmpty()) {
            title = "今日打卡已全部完成 ✓";
            text = "很好，今天没有待办了。";
        } else {
            title = "今日还有 " + pending.size() + " 个应用待打卡";
            StringBuilder sb = new StringBuilder();
            AppStore store = new AppStore(c);
            int n = Math.min(pending.size(), 6);
            for (int k = 0; k < n; k++) {
                String label = store.labelOf(pending.get(k));
                if (k > 0) sb.append("、");
                sb.append(label);
            }
            if (pending.size() > n) sb.append(" 等");
            text = sb.toString();
        }

        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "每日打卡提醒", NotificationManager.IMPORTANCE_HIGH);
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }

        Intent open = new Intent(c, MainActivity.class);
        int f = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) f |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(c, 1002, open, f);

        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            b = new Notification.Builder(c, CHANNEL);
        } else {
            b = new Notification.Builder(c);
        }
        b.setSmallIcon(R.drawable.ic_stat_check)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setOngoing(false);
        try { nm.notify(2001, b.build()); } catch (Exception e) { Log.e(TAG, "notify failed", e); }
    }
}
