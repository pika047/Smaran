# Smaran

A simple, elderly-friendly Android app for notes and reminders. Add a reminder and choose when, keep plain notes, keep birthdays and anniversaries (also added to the phone calendar), and see today's tasks on the home screen.

Status: early development. Android 8.0+ only, English first, built to add more languages later.

## Modules

| Module | What it holds |
| --- | --- |
| `app` | App start, navigation, dependency wiring |
| `core:model` | Plain data classes (pure Kotlin) |
| `core:domain` | Use cases and repository interfaces (pure Kotlin, no Android) |
| `core:data` | Encrypted Room database (SQLCipher) and repository implementations |
| `core:security` | Android Keystore key handling |
| `core:reminders` | Alarms, reminder and special-day notifications, rescheduling after restart |
| `core:calendar` | Adds birthdays and anniversaries to the phone calendar as yearly events |
| `core:drive` | Google account permission and the hidden Google Drive folder that holds the backup |
| `core:ui` | Large-text, high-contrast theme and shared components |
| `feature:today` | Today's notes with a large Done button |
| `feature:notes` | Adding a reminder: what, which day, what time |
| `feature:notebook` | Notes section: plain notes with no reminder, to write, read, change and delete |
| `feature:upcoming` | Notes for tomorrow and later, grouped by day |
| `feature:occasions` | Special days (birthdays, anniversaries), soonest first, and adding one |
| `feature:backup` | Back up to and restore from Google Drive |

Dependencies point inward: features depend on `core:domain` interfaces, and `core:data` implements them. Shared Gradle setup lives in `build-logic/` as convention plugins, so a new feature module needs only:

```kotlin
plugins { alias(libs.plugins.smaran.android.feature) }
android { namespace = "com.smaran.feature.yourfeature" }
```

## Security

- The database is encrypted with SQLCipher using a random 256-bit key, which is itself encrypted by an Android Keystore key.
- The only internet use is the optional Google Drive backup, which sends nothing until the person taps "Back up to Google Drive". CI fails if the merged manifest asks for microphone, camera, location, contacts, accounts, phone state, media or advertising-id permissions.
- The backup goes to the Drive "app data" folder (scope `drive.appdata`): hidden from the person and from every other app, and readable only by Smaran signed in to the same Google account. It is protected by that Google account, with no separate backup PIN, so nobody loses their notes to a forgotten PIN. Phone calendar ids are not backed up.
- Android's own Auto Backup and device transfer stay off: the database key lives in Android Keystore and cannot move to another phone, so Smaran makes its own backup instead.
- Special days (birthdays, anniversaries) are the one thing that leaves the app: with the person's permission, the name and date are written to the phone calendar, which may sync to their Google account. Without permission, they stay only in Smaran.
- Release builds are shrunk and obfuscated with R8 and have debug logging removed.

## Google Drive backup setup

Backup needs a Google Cloud project once, before it works on a real phone:

1. In [Google Cloud Console](https://console.cloud.google.com/), create a project and enable the **Google Drive API**.
2. Set up the OAuth consent screen (Google Auth Platform): app name Smaran, audience External, and add the scope `https://www.googleapis.com/auth/drive.appdata`. While the app is in Testing, add the Google accounts that will test it as test users.
3. Create an OAuth client of type **Android** with package name `com.smaran.app` and the SHA-1 of the signing key. For test builds, that is the shared `app/debug.keystore`:
   `F9:12:7E:73:A5:EC:BE:4F:28:D7:E2:5C:A7:ED:71:78:33:09:87:7E`.
   Add another Android client for the release key (and Play App Signing key) when there is one.

No client id goes into the code: Google matches the app by package name and signature.

## Database changes

Every schema change bumps the version in `SmaranDatabase` and adds a hand-written migration to `ALL_MIGRATIONS` in `core/data/.../db/Migrations.kt`, so updating the app never loses notes. CI uploads the exported schema JSON as the `room-schemas` artifact.

## Adding a language

All on-screen text is in `res/values/strings.xml` in each module. To add Hindi, for example, add `res/values-hi/strings.xml` next to each one. Dates and times are already formatted for the phone's language.

## Building

Requires JDK 17 and the Android SDK (Android Studio sets both up).

```bash
./gradlew testDebugUnitTest :core:domain:test   # unit tests
./gradlew :app:assembleDebug                    # debug APK
```
