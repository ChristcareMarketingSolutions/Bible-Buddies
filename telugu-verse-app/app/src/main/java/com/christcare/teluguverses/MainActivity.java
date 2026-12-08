package com.christcare.teluguverses;

import android.Manifest;
import android.app.Activity;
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
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DateFormat;
import java.util.Date;

/** Shows a verse, and lets the user switch the half-hourly verse notifications on or off. */
public class MainActivity extends Activity {

    public static final String EXTRA_VERSE_INDEX = "verse_index";
    private static final int REQ_NOTIFICATIONS = 42;

    private int currentIndex;
    private TextView refView, textView, statusView;
    private Button exactAlarmButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        VerseScheduler.createChannel(this);
        buildUi();

        int fromNotification = getIntent().getIntExtra(EXTRA_VERSE_INDEX, -1);
        int last = VerseScheduler.prefs(this).getInt(VerseScheduler.KEY_LAST_INDEX, -1);
        showVerse(fromNotification >= 0 ? fromNotification
                : (last >= 0 ? last : Verses.randomIndex(-1)));

        askNotificationPermission();
        VerseScheduler.scheduleNext(this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        int i = intent.getIntExtra(EXTRA_VERSE_INDEX, -1);
        if (i >= 0) showVerse(i);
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
        heading.setText("✝ దేవుని వాక్యము");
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

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row);
        Button another = button("🔄 మరో వాక్యము", v ->
                showVerse(Verses.randomIndex(currentIndex)));
        Button share = button("📤 పంచుకోండి", v -> shareVerse());
        row.addView(another, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(share, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // Settings
        TextView settings = new TextView(this);
        settings.setText("నోటిఫికేషన్ సెట్టింగ్స్");
        settings.setTextSize(18);
        settings.setTypeface(Typeface.DEFAULT_BOLD);
        settings.setTextColor(purple);
        settings.setPadding(0, dp(26), 0, dp(6));
        root.addView(settings);

        Switch enabled = new Switch(this);
        enabled.setText("ప్రతి అరగంటకు (30 నిమిషాలకు) ఒక వాక్యము పంపు");
        enabled.setTextSize(16);
        enabled.setPadding(0, dp(10), 0, dp(10));
        enabled.setChecked(VerseScheduler.isEnabled(this));
        enabled.setOnCheckedChangeListener((b, on) -> {
            VerseScheduler.prefs(this).edit().putBoolean(VerseScheduler.KEY_ENABLED, on).apply();
            VerseScheduler.scheduleNext(this);
            refreshStatus();
        });
        root.addView(enabled);

        Switch quiet = new Switch(this);
        quiet.setText("రాత్రి 10 నుండి ఉదయం 6 వరకు నిశ్శబ్దం");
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

        root.addView(button("🔔 ఇప్పుడే ఒక వాక్యము నోటిఫికేషన్ పంపు", v -> {
            askNotificationPermission();
            VerseAlarmReceiver.showRandomVerse(this);
            showVerse(VerseScheduler.prefs(this).getInt(VerseScheduler.KEY_LAST_INDEX, currentIndex));
        }));

        exactAlarmButton = button("⏰ సమయానికి రావడానికి \"Alarms & reminders\" అనుమతి ఇవ్వండి",
                v -> openExactAlarmSettings());
        root.addView(exactAlarmButton);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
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
        textView.setText("“" + Verses.text(i) + "”");
        refView.setText("— " + Verses.reference(i));
    }

    private void shareVerse() {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, Verses.shareText(currentIndex));
        startActivity(Intent.createChooser(send, "వాక్యము పంచుకోండి"));
    }

    private void refreshStatus() {
        if (!VerseScheduler.isEnabled(this)) {
            statusView.setText("నోటిఫికేషన్లు ఆపివేయబడ్డాయి.");
        } else {
            long next = VerseScheduler.prefs(this).getLong(VerseScheduler.KEY_NEXT_AT, 0);
            String time = next > 0
                    ? DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(next)) : "—";
            statusView.setText("తదుపరి వాక్యము: " + time);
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
                    "వాక్యములు రావడానికి సెట్టింగ్స్‌లో నోటిఫికేషన్లను అనుమతించండి",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + getPackageName())));
        }
    }
}
