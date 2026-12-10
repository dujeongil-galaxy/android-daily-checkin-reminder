package com.dujeo.dailycheckin;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** 开机 / 重装后重新登记每日提醒闹钟。 */
public final class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        ReminderReceiver.schedule(c);
    }
}
