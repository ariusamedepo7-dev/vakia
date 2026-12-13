# Vakıa — Android project

Minimal, portrait-only, offline Android reader. AMOLED black background, vertically scrolling page images, and two small outlined footer counters.

## Current source-image status
The provided combined image was 461 × 2047 px. Three complete page panels were cropped from it and included in `app/src/main/assets/pages/`. The fourth page panel is visibly cut off by the bottom edge of the supplied image and is therefore not included. Replace the included JPEGs with full-resolution original page images before a final reading-quality release.

## Build a debug APK
Open this folder in Android Studio (Hedgehog or newer), allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

The GitHub Actions workflow in `.github/workflows/android.yml` can also build the APK in the cloud after this project is pushed to a GitHub repository.
