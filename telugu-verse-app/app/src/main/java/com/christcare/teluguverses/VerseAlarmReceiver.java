package com.christcare.teluguverses;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Posts a random Telugu verse, then arms the alarm for the next slot at the chosen frequency. */
public class VerseAlarmReceiver extends BroadcastReceiver {

    private static final int NOTIFICATION_ID = 7;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (VerseScheduler.isEnabled(context)) {
            boolean quiet = VerseScheduler.isQuietNight(context)
                    && VerseScheduler.inQuietHours(System.currentTimeMillis());
            if (!quiet) showRandomVerse(context);
        }
        VerseScheduler.scheduleNext(context);
    }

    /** Picks a new random verse, remembers it, and shows it as a notification. */
    public static void showRandomVerse(Context c) {
        int last = VerseScheduler.prefs(c).getInt(VerseScheduler.KEY_LAST_INDEX, -1);
        int i = Verses.randomIndex(last);
        VerseScheduler.prefs(c).edit().putInt(VerseScheduler.KEY_LAST_INDEX, i).apply();
        notifyVerse(c, i);
    }

    static void notifyVerse(Context c, int i) {
        VerseScheduler.createChannel(c);
        String lang = VerseScheduler.language(c);
        String body = Verses.body(i, lang);

        Intent open = new Intent(c, MainActivity.class)
                .putExtra(MainActivity.EXTRA_VERSE_INDEX, i)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent openPi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent share = Intent.createChooser(new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, Verses.shareText(i, lang)), "వాక్యము పంచుకోండి / Share");
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent sharePi = PendingIntent.getActivity(c, 1, share,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification n = new Notification.Builder(c, VerseScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(c.getColor(R.color.primary))
                .setContentTitle("📖 " + Verses.title(i, lang))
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
