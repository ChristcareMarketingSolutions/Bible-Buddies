# తెలుగు బైబిల్ వాక్యము (Telugu + English Bible Verse app)

A small native Android app that shows a **random Bible verse in Telugu and/or English (KJV) as a notification** at a frequency you choose (every half hour by default, on the clock: xx:00 and xx:30).

## Features
- 65 well-known verses in Telugu (Telugu Old Version wording) and English (**King James Version**).
- **Language choice** in the app: తెలుగు + English (default), తెలుగు only, or English only.
- Edit or add verses in
  `app/src/main/java/com/christcare/teluguverses/Verses.java`.
- **Choose the frequency** in the app: every 15 or 30 minutes, every 1, 2, 3, 4, 6 or 12 hours, or once a day at a time you pick. Verses arrive on clock slots (e.g. every 2 hours = 12:00, 2:00, 4:00 …).
- Full, normal notifications: the phone's notification tone, vibration, a pop-up banner, and the full verse on the **lock screen** and in the notification panel. Use **🎵 నోటిఫికేషన్ టోన్ మార్చండి** in the app to pick a different tone.
- Never the same verse twice in a row; tap it to open the verse, or **పంచుకోండి** to share it (WhatsApp etc.).
- In-app: **మరో వాక్యము** (another verse), share, on/off switch, optional night quiet hours (10 pm – 6 am, not applied to the once-a-day verse), "send one now" test button, and the time of the next verse.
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
