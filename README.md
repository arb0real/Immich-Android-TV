# Immich Screensaver

An Android TV screensaver that shows photos and videos from a self-hosted
[Immich](https://github.com/immich-app/immich) server.

This is kyle's screensaver-only fork of giejay's
[Immich Android TV](https://github.com/giejay/Immich-Android-TV) app: everything except the
screensaver was removed. It installs next to the original app (application ID
`com.arb0real.immich.screensaver`).

## Features

- Photo sources: albums, random, recent or seasonal photos, with excluded albums.
- Fills the screen without black bars; the crop is placed on the faces Immich detected.
  Portrait photos are shown side by side in pairs.
- A slow zoom toward the faces on each photo.
- Videos (optional, with or without sound).
- Date, clock and customizable photo info.
- Remote: Play/Pause pauses, Left/Right change photos, Up shows debug info (face boxes, crop,
  timing), Select or Back exits.

Requires Immich server v3.0.0 or newer.

## Build

1. Copy `app/strings_other.xml.example` to `app/src/main/res/values/strings_other.xml`.
2. Build with `./gradlew assembleDebug` (or `assembleRelease` with the signing environment
   variables from `app/build.gradle`).
3. Install on a TV with `scripts/sideload-shield.sh --local` (reads the TV's IP from `.shield`).

## Setting it as the screensaver

Open the app and choose "Set as screensaver". Some devices (e.g. Google TV) hide the
screensaver setting; there, connect with adb and run:

```
adb shell settings put secure screensaver_components com.arb0real.immich.screensaver/nl.giejay.android.tv.immich.screensaver.ScreenSaverService
```

## Fonts

The bundled overlay fonts in `app/src/main/res/font` (Quicksand, Nunito, Montserrat, Playfair
Display; latin subset, from Fontsource) are under the SIL Open Font License 1.1.
