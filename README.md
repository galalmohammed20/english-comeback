# English Comeback — GALAL

A bilingual, offline-first English learning planner. Includes daily study plans for the first four groups, vocabulary and writing, practice tools, review scheduling, and independent group start dates. The fifth and sixth groups are placeholders pending their detailed plans.

## Web
Serve `web/` over HTTPS or use `python -m http.server 8080 --directory web` for local testing. GitHub Pages: Settings → Pages → Source → GitHub Actions. The included workflow deploys the web folder on main.
Use Chrome → Install app / Add to Home screen to install the PWA. Load once online to cache it.

## Android
The Android project embeds the exact web files inside the APK and runs them in an Android WebView through a local secure asset origin. Android 6+ (API 23+) supported; a modern Android System WebView is recommended. PDF/text/JSON and audio export use Android's document picker. Microphone permission is required for recordings; external links open separately in the browser.
GitHub Actions builds the APK automatically; find it under Actions → Build Android APK → Artifacts. A tag such as `v14.0.0` triggers a build and a release containing the APK. The initial artifact is a **debug/test APK**, unless release signing secrets are provided.
For durable updates, create and retain your own signing key privately, never commit it:
- ANDROID_KEYSTORE_BASE64 (base64 of the JKS file)
- ANDROID_KEYSTORE_PASSWORD
- ANDROID_KEY_ALIAS
- ANDROID_KEY_PASSWORD
Set these in Settings → Secrets and variables → Actions, then build a release. Use the same key for future versions.
Local build: install JDK 17, Android SDK platform 35/build-tools, and Gradle 8.9; run `gradle -p android :app:assembleDebug`.

## Data and privacy
All progress, documents and recordings stay locally in the app; the public repository does not include personal study records or backups. Browser/PWA and APK use separate storage. When switching from the hosted app, export your JSON backup first, then import it at the new site/app. Avoid uninstalling or clearing app data before exporting. The Android package has no internet permission; external learning resources open in the browser. Book identifiers are informational; original publisher reference links are provided instead of distributing cover artwork. Offline audio is supplementary practice, not publisher recordings.

## Status
Source prepared for build and publication; native Android build must complete on GitHub Actions or an Android SDK-equipped computer and be tested on a phone. No APK is included in the source archive.
