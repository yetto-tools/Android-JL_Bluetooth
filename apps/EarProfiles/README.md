# EarProfiles

The app opens on a native YouTube search screen without requiring an API key.
Results use YouTube's internal search endpoint, which may change without notice.
Selected videos use the embedded YouTube player. The Options menu contains the
equalizer, saved profiles, and local file player.

Android app (Kotlin + Jetpack Compose) to manage the profiles of JieLi-based earphones:
volume, noise control (off / noise cancelling / transparency) and an equalizer curve,
saved as named profiles on the phone, with JSON import and export.

It reuses the JieLi RCSP SDK binaries from `code/PiHome_V1.13.0_SDK_V4.2.0/btsmart/libs`,
so this project must stay inside the repository next to that folder.

## Build

```
./gradlew :app:assembleDebug        # APK: app/build/outputs/apk/debug/app-debug.apk
```

## Test checklist (with real earphones)

1. Install the APK, grant the Bluetooth permissions.
2. Device tab: Scan, then Connect to the earphones.
3. Controls tab: move the volume, pick a noise mode, change EQ bands, Apply EQ, Save as profile.
4. Profiles tab: Apply a profile, Export to a JSON file, Delete, and Import it back.

## Open points

- The earphones must speak the JieLi RCSP protocol. Confirm this first with the reference app
  (`apk/btsmart-*.apk`) before relying on this app.
- EQ band gains are sent as signed dB values. Confirm the range and scale on your model.
