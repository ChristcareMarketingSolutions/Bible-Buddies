package com.christcare.teluguverses;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Alarms are wiped on reboot, app update and clock changes: re-arm the half-hourly verse. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        VerseScheduler.scheduleNext(context);
    }
}
