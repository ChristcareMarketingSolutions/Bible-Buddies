package com.christcare.teluguverses;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Posts a random Telugu verse, then arms the alarm for the next slot at the chosen frequency. */
public class VerseAlarmReceiver extends BroadcastReceiver {

    static final int NOTIFICATION_ID = 7;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (VerseScheduler.isEnabled(context)) {
            boolean quiet = VerseScheduler.isQuietNight(context)
                    && VerseScheduler.inQuietHours(System.currentTimeMillis());
            if (!quiet) showRandomVerse(context);
        }
        VerseScheduler.scheduleNext(context);
    }

    /** Picks a purely random verse (from the selected complete verses), remembers it, and shows it. */
    public static void showRandomVerse(Context c) {
        int i = Verses.get(c).random();
        VerseScheduler.prefs(c).edit().putInt(VerseScheduler.KEY_LAST_INDEX, i).apply();
        notifyVerse(c, i);
    }

    static void notifyVerse(Context c, int i) {
        VerseScheduler.createChannel(c);
        String lang = VerseScheduler.language(c);
        Verses bible = Verses.get(c);
        String body = bible.body(i, lang);

        Intent open = new Intent(c, MainActivity.class)
                .putExtra(MainActivity.EXTRA_VERSE_INDEX, i)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent openPi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // "Share" opens the app, which draws the Bible Buddies picture card and opens the share sheet.
        Intent share = new Intent(c, MainActivity.class)
                .putExtra(MainActivity.EXTRA_VERSE_INDEX, i)
                .putExtra(MainActivity.EXTRA_SHARE, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent sharePi = PendingIntent.getActivity(c, 1, share,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification n = new Notification.Builder(c, VerseScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(c.getColor(R.color.primary))
                .setContentTitle("📖 " + bible.title(i, lang))
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle()
                        .bigText(body)
                        .setSummaryText(Verses.LANG_ENGLISH.equals(lang) ? "Verse for you" : "ఈనాటి వాక్యము"))
                .setContentIntent(openPi)
                .addAction(new Notification.Action.Builder(null, Verses.LANG_ENGLISH.equals(lang) ? "Share" : "పంచుకోండి", sharePi).build())
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_REMINDER)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setShowWhen(true)
                .setWhen(System.currentTimeMillis())
                .build();

        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm.areNotificationsEnabled()) nm.notify(NOTIFICATION_ID, n);
    }
}
