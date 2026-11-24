---
schema: 1
project: immich-android-tv
updated: 2026-10-25
health: shelf
phase: Screensaver-only app built on branch screensaver-only, awaiting kyle's review
summary: Kyle's screensaver-only fork of the Immich Android TV app (Fill crop on faces, calm zoom, debug overlay)
roadmap_doc: docs/superpowers/plans/2026-10-03-screensaver-only.md
---
<!-- foreman status file, schema 1. Keep it current: set `updated` to today on every edit.
health: active | blocked | shelf | done (blocked needs `blocked_on`).
Now: at most 5 bullets, each prefixed `[kyle]` or `[agent]`. Next: at most 5. Recently completed: at most 10,
as "- YYYY-MM-DD text", newest first; trim the oldest; never invent a date.
Progress, not content. Full format: ~/foreman/docs/status-format.md -->
## Now
- [kyle] Review branch screensaver-only and merge to main; the living-room Shield runs it under the old app ID for testing

## Next
- Watch whether repeats still feel frequent (shown photos are now remembered across screensaver starts)
- Install under the new ID (com.arb0real.immich.screensaver), log in once, pick it as screensaver
- Push to origin so CI builds a signed APK
- Try the zoom (it is off in kyle's settings) and judge Fill on 4:3 phone photos
- Try the new text settings; Now playing was added to the left column on the living-room Shield

## Recently completed
- 2026-10-20 Screensaver skips photos it already showed, also across starts, until most of the pool has been seen (fixes frequent repeats)
- 2026-10-03 Now playing overlay item (Spotify song/artist), info text settings (font, size, color, opacity, shadow, backdrop), each photo's date on pairs
- 2026-10-03 Zoom slowly toward faces then hold (replaces random zoom/pan)
- 2026-10-03 Fill: no black bars except portrait pairs; unpaired portraits skipped
- 2026-10-03 Debug info on Up (face boxes, crop, timing), per-slide logs, scripts/shield-debug.sh
- 2026-10-03 Only Play/Pause pauses (fixes screensaver stuck on one photo)
- 2026-10-03 Stripped the app to the screensaver, new app ID com.arb0real.immich.screensaver
- 2026-10-03 Local build toolchain on walnut (JDK 17, Android SDK, adb) and debug sideload to the Shield
- 2026-10-03 Merged PR #1 into the fork's main
- 2026-10-03 Run unit tests in signed CI builds, add Shield sideload script
