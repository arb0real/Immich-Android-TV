# CLAUDE.md

## Status for foreman

This project is tracked by foreman (`~/foreman`). After finishing a task, or
before ending a session that changed anything, update `STATUS.md` at the
project root. Its rules are in the comment at the top of that file. It is
kept on the main checkout: from a worktree, update the main checkout's copy.

## Build and sideload (walnut)

kyle's fork of giejay/Immich-Android-TV (`origin` = arb0real, `upstream` = giejay).

- Toolchain is user-local: JDK 17 in `~/.local/jdk-17`, Android SDK in `~/Android/Sdk`
  (`JAVA_HOME`, `ANDROID_HOME` and `PATH` are set in `~/.bashrc`). No sudo needed.
- Local-only config, gitignored: `app/google-services.json` and
  `app/src/main/res/values/strings_other.xml` (copied from the `.example` files) and
  `.shield`, which holds the target Shield's IP (living room, 192.168.1.115; the bedroom
  Shield is 192.168.1.104, use `SHIELD_IP=...` to override).
- Build and install a debug APK: `scripts/sideload-shield.sh --local` (add `--dream` to
  start the screensaver). Install the latest CI build instead: `scripts/sideload-shield.sh`.
- Debug builds share the release package name. If the Shield has the Play Store version,
  the first install fails on the signature; uninstalling it (with kyle's OK) wipes its settings.
- Tests: `./gradlew testDebugUnitTest`.
