# తెలుగు బైబిల్ వాక్యము (Telugu Bible Verse app)

A small native Android app that shows a **random Telugu Bible verse as a notification every half hour** (on the clock: xx:00 and xx:30).

## Features
- 65 well-known verses in Telugu (Telugu Old Version wording). Edit or add verses in
  `app/src/main/java/com/christcare/teluguverses/Verses.java`.
- Notification every 30 minutes, never the same verse twice in a row; tap it to open the verse, or **పంచుకోండి** to share it (WhatsApp etc.).
- In-app: **మరో వాక్యము** (another verse), share, on/off switch, optional night quiet hours (10 pm – 6 am), "send one now" test button, and the time of the next verse.
- Keeps working after a phone restart, app update or clock change.
- No internet, no ads, no data collection, no third-party libraries. Android 8.0+.

## Getting the APK
Every push that changes `telugu-verse-app/` builds the APK with GitHub Actions
(`.github/workflows/telugu-verse-apk.yml`) and publishes it on the
[`telugu-verse-app` release](https://github.com/ChristcareMarketingSolutions/Bible-Buddies/releases/tag/telugu-verse-app).

To build locally: open this folder in Android Studio, or run `./gradlew assembleDebug`.

## After installing
1. Open the app and **allow notifications**.
2. On Android 12+, if a "Alarms & reminders" button shows, tap it and allow it, so verses arrive exactly on the half hour (otherwise Android may delay them by a few minutes).
3. On some phones (Xiaomi, Oppo, Vivo, Realme, Samsung) set the app's **Battery** setting to *Unrestricted / No restrictions*, or the phone may stop the alarms.
