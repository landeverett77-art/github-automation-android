# Comet Alert

Comet Alert is an Android app that combines Bluetooth beacon proximity detection, OSMDroid mapping, and remote camera page monitoring.

## Features

- Bluetooth LE beacon scanning and proximity warnings
- GPS location tracking and map markers
- Audio and vibration proximity alerts
- Periodic HTTP monitoring of camera or status pages
- Android SDK 34 and JDK 17 support

## Build

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

To build and export the APK with Docker Compose, run:

```bash
mkdir -p dist
docker compose run --build --rm android-apk
```

The exported APK is written to `dist/comet-alert-debug.apk`. The Docker build downloads the Android command-line tools and Gradle dependencies, so it requires access to their repositories unless the build environment is pre-provisioned.
