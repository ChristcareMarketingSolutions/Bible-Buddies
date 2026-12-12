package com.christcare.teluguverses;

import android.Manifest;
import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

/** Shows a verse, and lets the user choose how often verse notifications come. */
public class MainActivity extends Activity {

    public static final String EXTRA_VERSE_INDEX = "verse_index";
    public static final String EXTRA_SHARE = "share_card";
    private static final int REQ_NOTIFICATIONS = 42;

    private int currentIndex;
    private TextView refView, textView, enTextView, enRefView, statusView;
    private View divider;
    private Button exactAlarmButton, dailyTimeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        VerseScheduler.createChannel(this);
        buildUi();

        int fromNotification = getIntent().getIntExtra(EXTRA_VERSE_INDEX, -1);
        int last = VerseScheduler.prefs(this).getInt(VerseScheduler.KEY_LAST_INDEX, -1);
        Verses bible = Verses.get(this);
        showVerse(bible.valid(fromNotification >= 0 ? fromNotification : last));
        if (savedInstanceState == null) handleShareRequest(getIntent()); // not again on rotation

        askNotificationPermission();
        VerseScheduler.scheduleNext(this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        int i = intent.getIntExtra(EXTRA_VERSE_INDEX, -1);
        if (i >= 0) showVerse(i);
        handleShareRequest(intent);
    }

    /** The notification's "Share" button opens the app with EXTRA_SHARE set. */
    private void handleShareRequest(Intent intent) {
        if (intent == null || !intent.getBooleanExtra(EXTRA_SHARE, false)) return;
        getSystemService(android.app.NotificationManager.class)
                .cancel(VerseAlarmReceiver.NOTIFICATION_ID);
        shareVerse();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The user may have just granted "Alarms & reminders" in Settings.
        VerseScheduler.scheduleNext(this);
        refreshStatus();
    }

    // ---------------------------------------------------------------- UI

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }

    private void buildUi() {
        int purple = getColor(R.color.primary);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(28));

        TextView heading = new TextView(this);
        heading.setText("✝ God's Prompt");
        heading.setTextSize(24);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setTextColor(purple);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading);

        // Verse card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(22), dp(20), dp(22));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(2), getColor(R.color.accent));
        card.setBackground(bg);
        card.setElevation(dp(4));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(0, dp(18), 0, dp(18));
        root.addView(card, cardLp);

        textView = new TextView(this);
        textView.setTextSize(21);
        textView.setLineSpacing(dp(6), 1f);
        textView.setTextColor(Color.parseColor("#212121"));
        textView.setTextIsSelectable(true);
        card.addView(textView);

        refView = new TextView(this);
        refView.setTextSize(17);
        refView.setTypeface(Typeface.DEFAULT_BOLD);
        refView.setTextColor(purple);
        refView.setGravity(Gravity.END);
        refView.setPadding(0, dp(14), 0, 0);
        card.addView(refView);

        divider = new View(this);
        divider.setBackgroundColor(getColor(R.color.accent));
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        divLp.setMargins(0, dp(16), 0, dp(16));
        card.addView(divider, divLp);

        enTextView = new TextView(this);
        enTextView.setTextSize(19);
        enTextView.setLineSpacing(dp(4), 1f);
        enTextView.setTypeface(Typeface.SERIF);
        enTextView.setTextColor(Color.parseColor("#212121"));
        enTextView.setTextIsSelectable(true);
        card.addView(enTextView);

        enRefView = new TextView(this);
        enRefView.setTextSize(16);
        enRefView.setTypeface(Typeface.DEFAULT_BOLD);
        enRefView.setTextColor(purple);
        enRefView.setGravity(Gravity.END);
        enRefView.setPadding(0, dp(12), 0, 0);
        card.addView(enRefView);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row);
        Button another = button("🔄 Another verse", v ->
                showVerse(Verses.get(this).random(VerseScheduler.kinds(this))));
        Button share = button("📤 Share", v -> shareVerse());
        row.addView(another, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(share, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // Settings
        TextView settings = new TextView(this);
        settings.setText("Notification settings");
        settings.setTextSize(18);
        settings.setTypeface(Typeface.DEFAULT_BOLD);
        settings.setTextColor(purple);
        settings.setPadding(0, dp(26), 0, dp(6));
        root.addView(settings);

        Switch enabled = new Switch(this);
        enabled.setText("Send verse notifications");
        enabled.setTextSize(16);
        enabled.setPadding(0, dp(10), 0, dp(10));
        enabled.setChecked(VerseScheduler.isEnabled(this));
        enabled.setOnCheckedChangeListener((b, on) -> {
            VerseScheduler.prefs(this).edit().putBoolean(VerseScheduler.KEY_ENABLED, on).apply();
            VerseScheduler.scheduleNext(this);
            refreshStatus();
        });
        root.addView(enabled);

        // Kinds of verses: tick one or any combination, or "All Bible verses"
        TextView kindLabel = new TextView(this);
        kindLabel.setText("Verse types (tick one or more)");
        kindLabel.setTextSize(16);
        kindLabel.setPadding(0, dp(12), 0, dp(4));
        root.addView(kindLabel);
        buildKindBoxes(root);

        // Language
        TextView langLabel = new TextView(this);
        langLabel.setText("Verse language");
        langLabel.setTextSize(16);
        langLabel.setPadding(0, dp(12), 0, dp(4));
        root.addView(langLabel);

        Spinner language = new Spinner(this);
        ArrayAdapter<String> langAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Verses.LANG_LABELS);
        langAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        language.setAdapter(langAdapter);
        String curLang = VerseScheduler.language(this);
        for (int k = 0; k < Verses.LANG_CODES.length; k++) {
            if (Verses.LANG_CODES[k].equals(curLang)) language.setSelection(k, false);
        }
        GradientDrawable langBg = new GradientDrawable();
        langBg.setColor(Color.WHITE);
        langBg.setCornerRadius(dp(10));
        langBg.setStroke(dp(1), purple);
        language.setBackground(langBg);
        language.setPadding(dp(12), dp(12), dp(12), dp(12));
        language.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                VerseScheduler.prefs(MainActivity.this).edit()
                        .putString(VerseScheduler.KEY_LANGUAGE, Verses.LANG_CODES[pos]).apply();
                showVerse(currentIndex);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        root.addView(language, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // How often
        TextView freqLabel = new TextView(this);
        freqLabel.setText("How often?");
        freqLabel.setTextSize(16);
        freqLabel.setPadding(0, dp(12), 0, dp(4));
        root.addView(freqLabel);

        Spinner frequency = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, VerseScheduler.INTERVAL_LABELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        frequency.setAdapter(adapter);
        int current = VerseScheduler.intervalMinutes(this);
        for (int k = 0; k < VerseScheduler.INTERVAL_MINUTES.length; k++) {
            if (VerseScheduler.INTERVAL_MINUTES[k] == current) frequency.setSelection(k, false);
        }
        GradientDrawable spinnerBg = new GradientDrawable();
        spinnerBg.setColor(Color.WHITE);
        spinnerBg.setCornerRadius(dp(10));
        spinnerBg.setStroke(dp(1), purple);
        frequency.setBackground(spinnerBg);
        frequency.setPadding(dp(12), dp(12), dp(12), dp(12));
        frequency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                int minutes = VerseScheduler.INTERVAL_MINUTES[pos];
                if (minutes == VerseScheduler.intervalMinutes(MainActivity.this)) {
                    refreshStatus();
                    return;
                }
                VerseScheduler.prefs(MainActivity.this).edit()
                        .putInt(VerseScheduler.KEY_INTERVAL, minutes).apply();
                VerseScheduler.scheduleNext(MainActivity.this);
                refreshStatus();
                Toast.makeText(MainActivity.this,
                        "A verse " + VerseScheduler.intervalLabel(minutes).toLowerCase(java.util.Locale.US),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        root.addView(frequency, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        dailyTimeButton = button("", v -> pickDailyTime());
        root.addView(dailyTimeButton);

        Switch quiet = new Switch(this);
        quiet.setText("Quiet at night (10 pm – 6 am)");
        quiet.setTextSize(16);
        quiet.setPadding(0, dp(10), 0, dp(10));
        quiet.setChecked(VerseScheduler.isQuietNight(this));
        quiet.setOnCheckedChangeListener((b, on) -> {
            VerseScheduler.prefs(this).edit().putBoolean(VerseScheduler.KEY_QUIET_NIGHT, on).apply();
            VerseScheduler.scheduleNext(this);
            refreshStatus();
        });
        root.addView(quiet);

        statusView = new TextView(this);
        statusView.setTextSize(15);
        statusView.setTextColor(Color.parseColor("#555555"));
        statusView.setPadding(0, dp(8), 0, dp(8));
        root.addView(statusView);

        root.addView(button("🔔 Send a verse now", v -> {
            askNotificationPermission();
            VerseAlarmReceiver.showRandomVerse(this);
            showVerse(VerseScheduler.prefs(this).getInt(VerseScheduler.KEY_LAST_INDEX, currentIndex));
        }));

        root.addView(button("🎵 Change notification tone", v -> openToneSettings()));

        exactAlarmButton = button("⏰ Allow \"Alarms & reminders\" so verses come on time",
                v -> openExactAlarmSettings());
        root.addView(exactAlarmButton);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private final java.util.Map<String, android.widget.CheckBox> kindBoxes = new java.util.LinkedHashMap<>();
    private boolean updatingKinds;

    private void buildKindBoxes(LinearLayout root) {
        Verses bible = Verses.get(this);
        String[][] items = {
            {Verses.KIND_BLESSINGS, "🙏 Blessings & promises"},
            {Verses.KIND_WARNINGS, "⚠️ Warnings"},
            {Verses.KIND_DIRECTIONS, "🧭 Directions (commands & instructions)"},
            {Verses.KIND_ALL, "📖 All Bible verses"},
        };
        java.util.Set<String> chosen = VerseScheduler.kinds(this);
        for (String[] it : items) {
            android.widget.CheckBox cb = new android.widget.CheckBox(this);
            cb.setText(it[1] + "  (" + String.format(java.util.Locale.US, "%,d", bible.kindCount(it[0])) + ")");
            cb.setTextSize(16);
            cb.setChecked(chosen.contains(it[0]));
            final String kind = it[0];
            cb.setOnCheckedChangeListener((b, on) -> onKindToggled(kind, on));
            kindBoxes.put(kind, cb);
            root.addView(cb);
        }
    }

    /** "All Bible verses" and the three kinds exclude each other; nothing ticked falls back to All. */
    private void onKindToggled(String kind, boolean on) {
        if (updatingKinds) return;
        updatingKinds = true;
        if (on && Verses.KIND_ALL.equals(kind)) {
            for (String k : Verses.KINDS) kindBoxes.get(k).setChecked(false);
        } else if (on) {
            kindBoxes.get(Verses.KIND_ALL).setChecked(false);
        }
        java.util.Set<String> chosen = new java.util.HashSet<>();
        for (java.util.Map.Entry<String, android.widget.CheckBox> e : kindBoxes.entrySet()) {
            if (e.getValue().isChecked()) chosen.add(e.getKey());
        }
        if (chosen.isEmpty()) {
            kindBoxes.get(Verses.KIND_ALL).setChecked(true);
            chosen.add(Verses.KIND_ALL);
        }
        updatingKinds = false;
        VerseScheduler.setKinds(this, chosen);
    }

    private Button button(String label, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setOnClickListener(l);
        return b;
    }

    private void showVerse(int i) {
        currentIndex = i;
        String lang = VerseScheduler.language(this);
        boolean te = !Verses.LANG_ENGLISH.equals(lang);
        boolean en = !Verses.LANG_TELUGU.equals(lang);
        Verses bible = Verses.get(this);
        textView.setText("“" + bible.teluguText(i) + "”");
        refView.setText("— " + bible.teluguReference(i));
        enTextView.setText("“" + bible.englishText(i) + "”");
        enRefView.setText("— " + bible.englishReference(i) + " (KJV)");
        textView.setVisibility(te ? View.VISIBLE : View.GONE);
        refView.setVisibility(te ? View.VISIBLE : View.GONE);
        enTextView.setVisibility(en ? View.VISIBLE : View.GONE);
        enRefView.setVisibility(en ? View.VISIBLE : View.GONE);
        divider.setVisibility(te && en ? View.VISIBLE : View.GONE);
    }

    private void shareVerse() {
        ShareCard.share(this, currentIndex, VerseScheduler.language(this));
    }

    private String formatMinuteOfDay(int minuteOfDay) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, minuteOfDay / 60);
        cal.set(Calendar.MINUTE, minuteOfDay % 60);
        return DateFormat.getTimeInstance(DateFormat.SHORT).format(cal.getTime());
    }

    private void pickDailyTime() {
        int m = VerseScheduler.dailyMinute(this);
        new TimePickerDialog(this, (picker, hour, minute) -> {
            VerseScheduler.prefs(this).edit()
                    .putInt(VerseScheduler.KEY_DAILY_MINUTE, hour * 60 + minute).apply();
            VerseScheduler.scheduleNext(this);
            refreshStatus();
        }, m / 60, m % 60, android.text.format.DateFormat.is24HourFormat(this)).show();
    }

    private void refreshStatus() {
        boolean daily = VerseScheduler.intervalMinutes(this) == 1440;
        dailyTimeButton.setVisibility(daily ? View.VISIBLE : View.GONE);
        dailyTimeButton.setText("🕖 Daily verse time: "
                + formatMinuteOfDay(VerseScheduler.dailyMinute(this)) + " (change)");
        if (!VerseScheduler.isEnabled(this)) {
            statusView.setText("Verse notifications are off.");
        } else {
            long next = VerseScheduler.prefs(this).getLong(VerseScheduler.KEY_NEXT_AT, 0);
            String time = next > 0
                    ? DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(next)) : "—";
            statusView.setText(VerseScheduler.intervalLabel(VerseScheduler.intervalMinutes(this))
                    + "\nNext verse: " + time);
        }
        boolean needExact = VerseScheduler.isEnabled(this) && !VerseScheduler.canUseExactAlarms(this);
        exactAlarmButton.setVisibility(needExact ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------- Permissions

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_NOTIFICATIONS
                && (results.length == 0 || results[0] != PackageManager.PERMISSION_GRANTED)) {
            Toast.makeText(this,
                    "Please allow notifications in Settings to receive verses",
                    Toast.LENGTH_LONG).show();
        }
    }

    /** Opens Android's own settings for the verse channel, where the user can pick any tone. */
    private void openToneSettings() {
        VerseScheduler.createChannel(this);
        Intent i = new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName())
                .putExtra(Settings.EXTRA_CHANNEL_ID, VerseScheduler.CHANNEL_ID);
        startActivity(i);
    }

    private void openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + getPackageName())));
        }
    }
}
