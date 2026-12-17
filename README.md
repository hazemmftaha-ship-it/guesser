# Guesser Android project

A native Android starter app for Guesser, built with Kotlin and Jetpack Compose.
Design: clean white surfaces, rounded cards, simple black typography.

## Build an APK with Android Studio

1. Install Android Studio on a computer.
2. Open this `GuesserAndroid` folder as a project.
3. Allow Android Studio to sync Gradle and install any requested Android SDK.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Find the APK under `app/build/outputs/apk/debug/app-debug.apk`.
6. Transfer it to your Android phone, open it, and allow installation from that source if Android asks.

## Build a Play Store bundle

Use **Build > Generate Signed Bundle / APK**, choose **Android App Bundle**, and create/securely store your signing key. The resulting `.aab` is uploaded to Google Play Console.

## Current gameplay

- Two-player pass-and-play on one device.
- Secret person selection.
- Yes/no question handoff.
- Question history.
- Final guess and win screen.

This is a first native prototype. It has not yet been compiled or tested on a physical device. Online multiplayer, persistent statistics, accessibility review, privacy/store listing materials, and final Play requirements remain future work.
