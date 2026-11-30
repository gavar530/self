# Jayra — 100% Offline, Open-Source Personal Life, Fitness & Device Tracker

**Jayra (जयरा)** is a free, open-source, privacy-first Android application built with **Kotlin, Jetpack Compose, Material 3, and SQLCipher**. Designed with a soft, clean, modern interface, Jayra works **100% offline**—it does not even request the Android `INTERNET` permission—keeping all of your personal fitness, phone usage, sleep, habit, focus, and device statistics encrypted strictly on your own phone.

- **Languages:** Full Bilingual Support — **English** (Default) & **हिन्दी (Hindi)** with instant in-app switching.
- **License:** MIT Open Source License (publicly auditable for GitHub & F-Droid-style builds).
- **Consistent APK Signature:** Pre-configured for persistent release signing (`keystore.properties` + GitHub Actions Secrets) so future updates install smoothly over existing installations without uninstalling.

---

## Navigation Architecture

Jayra uses a clean 5-tab bottom navigation bar:

| Tab | English | हिन्दी | Core Purpose |
| :--- | :--- | :--- | :--- |
| 1 | **Home** | होम | Daily Balance Score, quick metrics (Steps, Calories, Water, Screen Time), quick logs, and today's Habits & Tasks |
| 2 | **Activity** | एक्टिविटी | Live Walking/Running/Cycling/Journey tracker (opt-in session GPS), Focus/Deep Work timer, Places check-in, Weight & BMI calculator |
| 3 | **Analytics** | एनालिटिक्स | Daily, Weekly & Monthly reports, Digital Wellbeing & App-wise usage, Sleep & Productivity scores, Battery & Device stats |
| 4 | **History** | इतिहास | Filterable offline logs for GPS Routes, Sleep history, Focus sessions, and Daily App Usage history |
| 5 | **Settings** | सेटिंग्स | Language switcher (EN/HI), PIN/Biometric App Lock, Permissions, Local JSON/CSV Backup & Restore, Delete All Data |

---

## Complete Feature Set

### 1. Activity & Movement Tracking
- **Daily Steps Counter** (hardware `TYPE_STEP_COUNTER` sensor + manual adjustment)
- **Running, Walking & Cycling Trackers** with live session controls
- **Real-time Metrics:** Distance (KM), Current Speed, Average Pace (min/km), Maximum Speed, Active Minutes, Estimated Calories Burned (MET formula)
- **GPS Route History** with offline polyline route preview
- **Daily, Weekly & Monthly Reports**

### 2. Phone Usage & Digital Wellbeing
- **Daily Mobile Active Time & Total Screen Time** (via Android `UsageStatsManager`)
- **App-wise Usage:** Dedicated breakdowns for **Instagram, YouTube, WhatsApp, Browsers**, and **Most Used Applications**
- **Screen & Unlock Statistics:** Number of Phone Unlocks (`ACTION_USER_PRESENT`) and Screen On/Off counts
- **Notification Count:** Optional local-only counter (`NotificationListenerService` — counts notifications without ever reading message content)
- **Daily App Usage History** stored locally

### 3. Sleep & Rest Tracking
- **Manual Sleep Start Time & Wake-up Time** logging
- **Total Sleep Duration & Rest/Nap Duration**
- **Sleep Schedule, Consistency & Weekly Sleep Report**

### 4. Daily Routine, Habits & Goals
- **Working Hours, Exercise Time & Reading Time** logs
- **Water Intake Tracker** (one-tap `+250 ml` quick log)
- **Daily Habits with Streaks, Personal Goals & Daily Task Completion**

### 5. Location & Journey Tracking (Privacy-First, Opt-In Only)
- **Session-Only GPS:** GPS is **never** kept running continuously in the background; it activates only during explicitly started tracking sessions when toggled on by the user.
- **Running Routes, Walking Routes, Total Distance Travelled, Travel Duration & Journey History**
- **Places Visited (Opt-In):** Manual check-in log for places you choose to save

### 6. Health & Fitness Statistics
- **Daily Activity Summary & Estimated Calories**
- **Weight Tracking (Manual) & Built-in BMI Calculator** (with category classification)
- **Exercise Duration, Resting Time, Fitness Progress & Weekly Activity Trends**

### 7. Focus & Productivity
- **Deep Work Timer, Study Sessions & Reading Sessions**
- **Distraction Tracking** (`+1 Distraction` counter during active sessions)
- **Daily Productivity Score, Focus Duration & Goal Completion**

### 8. Battery & Device Statistics
- **Battery Usage & Battery Health** (via Android `BatteryManager` API)
- **Charging Sessions Log** (start/end level & peak temperature)
- **Screen On Time & Device Temperature** (from device thermal/battery sensors)
- **Storage Usage** (`StatFs`) & **Network Usage** (`NetworkStatsManager`, where permitted by Android)

### 9. Personal Data & Security (Mandatory Architecture)
- **100% Offline-First:** `android.permission.INTERNET` is intentionally absent from `AndroidManifest.xml`.
- **Encrypted Local Database:** Room + **SQLCipher (AES-256)** with a random 256-bit passphrase protected by the Android Keystore (`EncryptedSharedPreferences`).
- **Zero Tracking:** No account required, no advertisements, no analytics SDKs, no third-party data sharing.
- **App Lock:** 4-digit PIN (salted SHA-256) + Android BiometricPrompt (Fingerprint / Face).
- **Data Ownership:** Full Local JSON Backup, CSV Report Export, One-Tap Data Restore, and Permanent **Delete All Data** option.

---

## Permissions Transparency

| Permission | Required? | Purpose |
| :--- | :--- | :--- |
| `INTERNET` | **NOT REQUESTED** | Enforces 100% offline privacy at the Android OS level |
| `ACTIVITY_RECOGNITION` | Optional | Hardware step counter sensor |
| `ACCESS_FINE_LOCATION` | Optional (Opt-In) | Route distance/speed strictly during active GPS sessions |
| `PACKAGE_USAGE_STATS` | Optional (System Settings) | Screen time, app-wise usage, and local network stats |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Optional (System Settings) | Counts daily notifications locally without reading content |
| `USE_BIOMETRIC` | Optional | Fingerprint/Face unlock when App Lock is enabled |

---

## How to Build a Signed Release APK (Consistent Signature for Future Updates)

Android requires every future update of **Jayra** to be signed with the **exact same keystore (`jayra-release.jks`)**. Keep your `.jks` file and passwords private—**never commit them to a public GitHub repository** (`.gitignore` already excludes `signing/`, `*.jks`, and `keystore.properties`).

### Option A: Automatic Signed APK Build on GitHub Actions (No Local Android Studio Needed)
1. Upload the `jayra-android-project` contents to your public GitHub repository.
2. Convert your private `jayra-release.jks` file to Base64:
   ```bash
   base64 -w 0 jayra-release.jks
   ```
3. In your GitHub repo, go to **Settings → Secrets and variables → Actions → New repository secret** and add:
   - `JAYRA_KEYSTORE_BASE64` — Base64 string of `jayra-release.jks`
   - `JAYRA_KEYSTORE_PASSWORD` — Your keystore password
   - `JAYRA_KEY_ALIAS` — `jayra_release`
   - `JAYRA_KEY_PASSWORD` — Your key password
4. Go to the **Actions** tab → **Build & Sign Jayra APK** → **Run workflow** (or push a version tag like `git tag v1.0.0 && git push --tags`).
5. Download the signed `app-release.apk` directly from the workflow **Artifacts** section.
6. For future updates, simply increment `versionCode` and `versionName` in `app/build.gradle.kts` and re-run the workflow—the APK will carry the exact same signature and update smoothly on user devices.

### Option B: Build Locally in Android Studio / CLI
1. Open the project folder in **Android Studio** (JDK 17, Android SDK 35).
2. Place `jayra-release.jks` inside `signing/jayra-release.jks`.
3. Copy `keystore.properties.example` to `keystore.properties` and fill in your passwords.
4. Run:
   ```bash
   ./gradlew assembleRelease
   ```
   The signed APK will be created at `app/build/outputs/apk/release/app-release.apk`.

---

## Tech Stack
- **Language:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3 (Adaptive Light/Dark Soft Sage Theme)
- **Database:** Room + SQLCipher 4.6 (AES-256)
- **Security:** AndroidX Security Crypto (`EncryptedSharedPreferences`), AndroidX Biometric
- **Min SDK:** Android 8.0 (API 26) • **Target SDK:** Android 15 (API 35)
