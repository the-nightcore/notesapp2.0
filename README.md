# Secure Notes

A clean-slate Android notes app built with Kotlin and Jetpack Compose. The screen styling and flows follow the supplied Secure Notes redesign mockup.

## Build

- Open the project in Android Studio.
- Use JDK 17 or newer and Android SDK 37.
- Run the `app` configuration or run `gradlew.bat :app:assembleDebug` from Windows.

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Included flows

- PIN setup and unlock, optional biometric unlock through Android's system prompt
- AES-GCM vault storage with a PIN-derived key wrapping a random vault key
- Notes, folders, pinning, sensitive-note reveal, list/grid layouts, deep search, and checklists
- Note formatting, attachments, voice memos, expiry timers, and encrypted trash
- Appearance settings, auto-lock, a separate decoy vault, and encrypted backup export/restore

Automatic backup keeps encrypted snapshots in the app's private device storage. Manual export creates a PIN-protected file that can be saved through Android's file picker, including to a cloud file provider available on the device.

The first run seeds the vault with the example notes shown in the design mockup so the dashboard has the same populated look. Delete those notes when you are ready to use the app for your own notes.

