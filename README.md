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
- Date, clock, customizable photo info and the song playing (e.g. Spotify); font, size,
  color, opacity and shadow of that text are settings.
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

## Now playing

"Now playing" in Customize overlay info shows the song and artist playing on the TV (e.g.
Spotify), only while it plays. Android only shares that with apps that have notification
access, and Android TV has no screen to grant it; `scripts/sideload-shield.sh` grants it on
install, or run:

```
adb shell cmd notification allow_listener com.arb0real.immich.screensaver/nl.giejay.mediaslider.nowplaying.NowPlayingListener
```

## Fonts

The bundled overlay fonts in `app/src/main/res/font` (Quicksand, Nunito, Montserrat, Playfair
Display; latin subset, from Fontsource) are under the SIL Open Font License 1.1.
