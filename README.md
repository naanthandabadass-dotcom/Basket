# Basket – Grocery List Android App

This project implements the uploaded Basket design as a native Android app using Kotlin and Jetpack Compose.

## Included screens
- Home: shopping progress, view-list action, add-item shortcut, next item preview.
- Add item: item name, quantity stepper, category chips, save action and blank-name validation.
- List: To Buy / Checked Off sections, checkbox toggling, add shortcut.
- Settings: Shop reminders and Show checked items preferences.
- About: app description and version.

## Data persistence
Grocery items and settings are saved locally using Android SharedPreferences. Items remain after the app is closed and reopened. The first launch creates sample grocery items matching the design board.

## Build an APK in GitHub Actions (no local Android SDK required)
1. Create a new GitHub repository and upload the contents of this folder.
2. Open the repository's **Actions** tab.
3. Run the workflow named **Build Basket APK** (or push a commit to trigger it).
4. Open the completed workflow run and download the `Basket-debug-apk` artifact.
5. Install `app-debug.apk` on your Android phone.

## Build locally in Android Studio
Open this folder as a project. Use JDK 17 and Android SDK Platform 35. Let Android Studio sync Gradle, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Notes
- The UI is a close native recreation of the supplied screen reference. Font choices use Android's serif family for display headings and sans-serif for interface text; the exact Lora/Inter font files can be added later if licensed font assets are supplied.
- Shop reminders is currently a saved preference toggle. It does not schedule notifications yet.
- No cloud account or internet permission is required; app data stays on the phone.
