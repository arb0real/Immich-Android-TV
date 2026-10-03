---
schema: 1
project: immich-android-tv
updated: 2026-10-03
health: on-track
phase: Early fork work, Smart Crop merged; local build and Shield sideload workflow set up
summary: Kyle's fork of the Immich Android TV app, adding face-aware Smart Crop and Shield sideloading
---
<!-- foreman status file, schema 1. Keep it current: set `updated` to today on every edit.
health: on-track | blocked | paused | done (blocked needs `blocked_on`).
Now: at most 5 bullets. Next: at most 5. Recently completed: at most 10,
as "- YYYY-MM-DD text", newest first; trim the oldest; never invent a date.
Progress, not content. Full format: ~/foreman/docs/status-format.md -->
## Now
- Try Smart Crop on the living-room Shield via scripts/sideload-shield.sh --local --dream

## Next
- Smarter merging of portrait photos
- Places/tags view
- Searching in and for albums
- Background media info on the screensaver

## Recently completed
- 2026-10-03 Local build toolchain on walnut (JDK 17, Android SDK, adb) and debug sideload to the Shield
- 2026-10-03 Merged PR #1 into the fork's main
- 2026-10-03 Run unit tests in signed CI builds, add Shield sideload script
- 2026-10-03 Add Smart Crop: crop around faces detected by Immich
- 2026-10-03 Fix Safe Center Crop so photos can fill the screen
