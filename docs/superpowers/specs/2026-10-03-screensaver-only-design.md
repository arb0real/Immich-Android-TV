# Immich Screensaver: screensaver-only app

Date: 2026-10-03. Status: approved in chat by kyle.

## Goal

kyle only uses the screensaver. Turn this fork into a lean app that does nothing else, and fix
the screensaver problems seen on the living-room Shield:

- photos with black bars (4:3 photos hit the 20% Safe Center Crop limit),
- a zoom/pan effect that jumps around instead of calmly zooming in,
- the screensaver getting stuck on one photo (any remote key except Right pauses it),
- no way to see why a photo got a bad crop.

## Part 1: the app

- Name "Immich Screensaver", applicationId `com.arb0real.immich.screensaver`. Kotlin packages
  stay `nl.giejay.*` so upstream fixes can still be cherry-picked. Installs next to the Play
  Store app (no signature clash, no settings wipe).
- Launch: the existing login screens (server URL + API key, or login by phone) when not logged
  in, then a single settings screen:
  - Start screensaver now; Set as screensaver.
  - Photos: source (Albums / Random / Recent / Seasonal), album picker, exclude assets in albums.
  - Slideshow: interval, slide transition on/off + speed, zoom on/off + strength.
  - Videos: include videos, sound, original quality.
  - Info: date top left, clock, metadata customizer.
  - Account: change server / log out, debug mode, disable SSL verification.
- Fill is always on; there is no Fit/Fill choice.
- Removed: home screen and browsing (albums, people, folders, timeline), in-app viewer and
  slideshow, home screen channels, donations/billing, Firebase analytics and Crashlytics
  (no `google-services.json` needed).

## Part 2: approach

- Branch `screensaver-only`, merged into `main` when done.
- Delete unused code, fix compile errors. Surviving files keep their paths (cherry-picks from
  upstream keep applying). No reorganizing.
- Drop unused dependencies, tests of deleted features, and the Play Store release workflow.
  Keep the signed APK CI build and unit tests.
- Update `scripts/sideload-shield.sh`, CLAUDE.md and README for the new app ID.
- Commits: strip + rename (screensaver unchanged), then keys, then debug info + logging, then
  Fill, then zoom.

## Part 3: behavior

### Remote keys (dream and in-app preview alike)

| Key | Action |
|---|---|
| Play/Pause | pause/resume (small indicator); the only key that pauses |
| Left / Right | previous / next photo, slideshow keeps playing, timer restarts |
| Fast-forward / Rewind | seek in a video |
| Up | toggle debug info |
| Down | opens the video controller (unchanged) |
| Select / Back | exit (unchanged) |
| anything else | ignored |

The "D-pad seeks in video" setting goes away; Left/Right always change slides.

### Fill

- Landscape and square photos always fill the screen. The crop window is centered on the group
  of faces (group center at 40% from the top vertically). Faces that don't fit get cut rather
  than adding bars. No faces, or no face answer within 3 s: center crop.
- Portrait photos are only shown in pairs; an unpaired portrait is skipped. Each half crops at
  most 20% (face-positioned), so thin bars are possible only there.
- Panoramas (wider than 2:1) keep the existing slow scroll when zoom is on and the interval is
  at least 10 s; otherwise they are filled like any landscape photo.

### Zoom

- One move per photo: from the full frame, zoom toward the faces (center if none) with
  ease-in-out, then hold still until the next slide.
- Duration: 60% of the interval, clamped to 3..8 s. No zoom when the interval is under 5 s.
- Scale: up to 1 + 0.3 × strength% (1.15× at the default 50%), reduced so all faces stay
  on screen. Translation is clamped so the photo's edges never come into view.
- Pairs and videos don't zoom. The animation is cancelled when the slide changes.
- Settings: zoom on/off and zoom strength. Pan Effect Amount is removed.

### Debug info

- Up toggles an overlay: face boxes in the right place after crop and zoom (both halves of a
  pair), and a corner panel with date, filename, asset ID, original size, source, faces
  (count, or "lookup failed"/"timed out"), the crop ("cut 25% height, placed on faces" /
  "centered, no faces"), zoom target and scale, playing/paused, seconds to the next photo, and
  photos loaded.
- Off at every start.
- Logcat: one line per slide with the same details, one line per key press with its action.
- `scripts/shield-debug.sh`: screenshot, logs, key presses and starting the dream from walnut.

## Testing

- Unit tests: Fill crop math, zoom target math, key mapping, portrait pairing/skipping.
- `./gradlew testDebugUnitTest` after each step; install on the living-room Shield and check
  with adb screenshots and key presses.
