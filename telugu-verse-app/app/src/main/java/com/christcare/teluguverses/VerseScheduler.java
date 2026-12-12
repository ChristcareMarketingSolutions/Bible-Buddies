package com.christcare.teluguverses;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.Build;

import java.util.Calendar;

/**
 * Arms one alarm for the next slot on the clock for the chosen frequency
 * (e.g. every 30 minutes = xx:00 and xx:30; every 2 hours = 00:00, 02:00, 04:00 ...).
 * Each time it fires, VerseAlarmReceiver posts a verse and arms the next one,
 * so the chain keeps going, including in Doze mode.
 */
public final class VerseScheduler {

    private VerseScheduler() {}

    /**
     * High-importance channel: sound, vibration, heads-up pop-up and lock-screen display,
     * like a normal message notification. (A channel's importance cannot be raised after
     * it is created, so this replaces the earlier, quieter "verse_every_30_min" channel.)
     */
    public static final String CHANNEL_ID = "verse_alerts";
    private static final String OLD_CHANNEL_ID = "verse_every_30_min";

    /** Frequencies the user can choose, in minutes. Each one divides a day evenly. */
    public static final int[] INTERVAL_MINUTES = {5, 10, 15, 30, 60, 120, 180, 240, 360, 720, 1440};
    public static final String[] INTERVAL_LABELS = {
        "Every 5 minutes",
        "Every 10 minutes",
        "Every 15 minutes",
        "Every 30 minutes",
        "Every hour",
        "Every 2 hours",
        "Every 3 hours",
        "Every 4 hours",
        "Every 6 hours",
        "Every 12 hours (midnight and noon)",
        "Once a day (at a time you choose)",
    };
    public static final int DEFAULT_INTERVAL = 30;

    static final String PREFS = "verse_prefs";
    static final String KEY_ENABLED = "enabled";
    static final String KEY_QUIET_NIGHT = "quiet_night";
    static final String KEY_LAST_INDEX = "last_verse_whole_bible";
    static final String KEY_NEXT_AT = "next_at";
    static final String KEY_INTERVAL = "interval_minutes";
    static final String KEY_LANGUAGE = "language";
    static final String KEY_KINDS = "verse_kinds";
    static final String KEY_DAILY_MINUTE = "daily_minute_of_day";
    static final int DEFAULT_DAILY_MINUTE = 7 * 60; // 7:00 am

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

    /**
     * The ticked verse kinds: any of Verses.KINDS, or just Verses.KIND_ALL.
     * Default: blessings + warnings + directions.
     */
    public static java.util.Set<String> kinds(Context c) {
        java.util.Set<String> saved = prefs(c).getStringSet(KEY_KINDS, null);
        java.util.Set<String> out = new java.util.HashSet<>();
        if (saved == null) {
            out.addAll(java.util.Arrays.asList(Verses.KINDS));
        } else {
            out.addAll(saved);
        }
        if (out.isEmpty()) out.add(Verses.KIND_ALL);
        return out;
    }

    public static void setKinds(Context c, java.util.Set<String> kinds) {
        prefs(c).edit().putStringSet(KEY_KINDS, new java.util.HashSet<>(kinds)).apply();
    }

    /** Verses.LANG_BOTH (default), LANG_TELUGU or LANG_ENGLISH. */
    public static String language(Context c) {
        String l = prefs(c).getString(KEY_LANGUAGE, Verses.LANG_BOTH);
        for (String code : Verses.LANG_CODES) if (code.equals(l)) return l;
        return Verses.LANG_BOTH;
    }

    public static int intervalMinutes(Context c) {
        int m = prefs(c).getInt(KEY_INTERVAL, DEFAULT_INTERVAL);
        for (int v : INTERVAL_MINUTES) if (v == m) return m;
        return DEFAULT_INTERVAL;
    }

    /** For the once-a-day option: the time of day, in minutes after midnight. */
    public static int dailyMinute(Context c) {
        return prefs(c).getInt(KEY_DAILY_MINUTE, DEFAULT_DAILY_MINUTE);
    }

    public static String intervalLabel(int minutes) {
        for (int k = 0; k < INTERVAL_MINUTES.length; k++) {
            if (INTERVAL_MINUTES[k] == minutes) return INTERVAL_LABELS[k];
        }
        return "Every " + minutes + " minutes";
    }

    public static void createChannel(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.deleteNotificationChannel(OLD_CHANNEL_ID);

        NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID, "Bible verse notifications",
                NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("A random Bible verse at the frequency you choose");
        // The phone's default notification tone, like other apps.
        ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
        ch.enableVibration(true);
        ch.setVibrationPattern(new long[]{0, 250, 150, 250});
        ch.enableLights(true);
        ch.setLightColor(0xFF6A1B9A);
        ch.setShowBadge(true);
        // Show the full verse on the lock screen.
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(ch);
    }

    /**
     * The next clock slot strictly after {@code now}: a multiple of {@code interval}
     * minutes counted from {@code offset} minutes after midnight.
     */
    static long nextSlot(long now, int interval, int offset) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        int minuteNow = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        int slot = offset % interval;
        while (slot <= minuteNow) slot += interval;
        if (slot >= 24 * 60) {
            // Roll over to the first slot of tomorrow.
            cal.add(Calendar.DAY_OF_MONTH, 1);
            slot = offset % interval;
        }
        cal.add(Calendar.MINUTE, slot);
        return cal.getTimeInMillis();
    }

    static long nextSlot(Context c, long now) {
        int interval = intervalMinutes(c);
        int offset = interval == 1440 ? dailyMinute(c) : 0;
        return nextSlot(now, interval, offset);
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

    /** Arms the next verse alarm (or cancels it if notifications are switched off). */
    public static void scheduleNext(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = alarmIntent(c);
        if (!isEnabled(c)) {
            am.cancel(pi);
            prefs(c).edit().remove(KEY_NEXT_AT).apply();
            return;
        }
        long at = nextSlot(c, System.currentTimeMillis());
        // Quiet hours do not apply to the once-a-day verse: the user picked its time.
        if (isQuietNight(c) && intervalMinutes(c) < 1440) {
            for (int guard = 0; guard < 200 && inQuietHours(at); guard++) at = nextSlot(c, at);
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
