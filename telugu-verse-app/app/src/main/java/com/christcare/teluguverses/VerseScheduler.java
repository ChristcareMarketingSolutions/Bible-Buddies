package com.christcare.teluguverses;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.Calendar;

/**
 * Arms one alarm for the next half-hour mark on the clock (xx:00 or xx:30).
 * Each time it fires, VerseAlarmReceiver posts a verse and arms the next one,
 * so the chain keeps going every 30 minutes, including in Doze mode.
 */
public final class VerseScheduler {

    private VerseScheduler() {}

    public static final String CHANNEL_ID = "verse_every_30_min";
    public static final long HALF_HOUR_MS = 30L * 60L * 1000L;

    static final String PREFS = "verse_prefs";
    static final String KEY_ENABLED = "enabled";
    static final String KEY_QUIET_NIGHT = "quiet_night";
    static final String KEY_LAST_INDEX = "last_index";
    static final String KEY_NEXT_AT = "next_at";

    /** Night quiet hours (when switched on): 22:00 to 06:00. */
    static final int QUIET_FROM_HOUR = 22;
    static final int QUIET_TO_HOUR = 6;

    private static final int ALARM_REQUEST = 1001;

    public static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context c) {
        return prefs(c).getBoolean(KEY_ENABLED, true);
    }

    public static boolean isQuietNight(Context c) {
        return prefs(c).getBoolean(KEY_QUIET_NIGHT, false);
    }

    public static void createChannel(Context c) {
        NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID, "ప్రతి అరగంటకు బైబిల్ వాక్యము",
                NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription("ప్రతి 30 నిమిషాలకు ఒక యాదృచ్ఛిక తెలుగు బైబిల్ వాక్యము");
        c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    /** Time of the next xx:00 or xx:30, strictly in the future. */
    static long nextHalfHour(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        int m = cal.get(Calendar.MINUTE);
        if (m < 30) {
            cal.set(Calendar.MINUTE, 30);
        } else {
            cal.set(Calendar.MINUTE, 0);
            cal.add(Calendar.HOUR_OF_DAY, 1);
        }
        return cal.getTimeInMillis();
    }

    static boolean inQuietHours(long when) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(when);
        int h = cal.get(Calendar.HOUR_OF_DAY);
        return h >= QUIET_FROM_HOUR || h < QUIET_TO_HOUR;
    }

    private static PendingIntent alarmIntent(Context c) {
        Intent i = new Intent(c, VerseAlarmReceiver.class);
        return PendingIntent.getBroadcast(c, ALARM_REQUEST, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static boolean canUseExactAlarms(Context c) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true;
        return c.getSystemService(AlarmManager.class).canScheduleExactAlarms();
    }

    /** Arms the next half-hourly alarm (or cancels it if notifications are switched off). */
    public static void scheduleNext(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = alarmIntent(c);
        if (!isEnabled(c)) {
            am.cancel(pi);
            prefs(c).edit().remove(KEY_NEXT_AT).apply();
            return;
        }
        long at = nextHalfHour(System.currentTimeMillis());
        if (isQuietNight(c)) {
            while (inQuietHours(at)) at += HALF_HOUR_MS;
        }
        if (canUseExactAlarms(c)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        } else {
            // Without the "Alarms & reminders" permission Android may delay this by a few minutes.
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
        prefs(c).edit().putLong(KEY_NEXT_AT, at).apply();
    }
}
