# CLAUDE.md

## Status for foreman

This project is tracked by foreman (`~/foreman`). After finishing a task, or
before ending a session that changed anything, update `STATUS.md` at the
project root. Its rules are in the comment at the top of that file. It is
kept on the main checkout: from a worktree, update the main checkout's copy.

## Build and sideload (walnut)

kyle's screensaver-only fork of giejay/Immich-Android-TV (`origin` = arb0real, `upstream` = giejay).
Everything except the screensaver was removed; Kotlin packages and file paths of what's left are
unchanged so upstream slider/screensaver fixes can be cherry-picked.

- App ID `com.arb0real.immich.screensaver` ("Immich Screensaver"): installs next to the Play
  Store app (`nl.giejay.android.tv.immich`), no signature clash.
- Toolchain is user-local: JDK 17 in `~/.local/jdk-17`, Android SDK in `~/Android/Sdk`. `~/.bashrc`
  sets `JAVA_HOME`/`ANDROID_HOME`/`PATH` only for interactive shells; in a non-interactive shell
  export them first.
- Local-only config, gitignored: `app/src/main/res/values/strings_other.xml` (copied from
  `app/strings_other.xml.example`) and `.shield`, which holds the target Shield's IP (living room,
  192.168.1.115; the bedroom Shield is 192.168.1.104, use `SHIELD_IP=...` to override).
- Build and install a debug APK: `scripts/sideload-shield.sh --local` (add `--dream` to start the
  screensaver). Install the latest CI build instead: `scripts/sideload-shield.sh`.
- Debugging on the Shield: `scripts/shield-debug.sh` (screenshots, logs, remote keys, start the
  screensaver). On the TV, Up toggles the debug overlay.
- Tests: `./gradlew testDebugUnitTest`.
