#!/usr/bin/env bash
# Look at and drive the screensaver on an Android TV device (e.g. Nvidia Shield) from this machine.
#
# Usage:
#   scripts/shield-debug.sh screenshot [file.png]   save what the TV shows (default: shield-<time>.png)
#   scripts/shield-debug.sh logs [-f]               the app's log (-f: follow)
#   scripts/shield-debug.sh key <KEY>               press a remote key, e.g. DPAD_UP, DPAD_LEFT, MEDIA_PLAY_PAUSE
#   scripts/shield-debug.sh dream                   start the screensaver
#
# On the TV, Up toggles the debug info (face boxes, crop, zoom, timing); every photo and every
# key press is also logged, see `logs`.
#
# The device address is read from $SHIELD_IP, or from a .shield file in the repo root (port 5555
# when none is given). The app ID defaults to com.arb0real.immich.screensaver; set APP_ID to
# override (e.g. nl.giejay.android.tv.immich for a build made with -PappId=...).
set -euo pipefail

APP_ID="${APP_ID:-com.arb0real.immich.screensaver}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

die() { echo "Error: $*" >&2; exit 1; }
usage() { sed -n '2,15p' "$0" | sed 's/^# \{0,1\}//'; }

command -v adb >/dev/null || die "adb not found (Android platform-tools)"

host="${SHIELD_IP:-}"
if [ -z "$host" ] && [ -f "$ROOT/.shield" ]; then
  host="$(tr -d '[:space:]' < "$ROOT/.shield")"
fi
[ -n "$host" ] || die "set SHIELD_IP or put the device's IP address in $ROOT/.shield"
case "$host" in *:*) ;; *) host="$host:5555" ;; esac

adb connect "$host" >/dev/null || true
[ "$(adb -s "$host" get-state 2>/dev/null || true)" = "device" ] || die "cannot reach $host over adb"

case "${1:-}" in
  screenshot)
    file="${2:-shield-$(date +%Y%m%d-%H%M%S).png}"
    adb -s "$host" exec-out screencap -p > "$file"
    echo "$file"
    ;;
  logs)
    pid="$(adb -s "$host" shell pidof "$APP_ID" | tr -d '\r' || true)"
    [ -n "$pid" ] || die "$APP_ID is not running"
    if [ "${2:-}" = "-f" ]; then
      adb -s "$host" logcat -v time --pid="$pid"
    else
      adb -s "$host" logcat -d -v time --pid="$pid"
    fi
    ;;
  key)
    [ -n "${2:-}" ] || die "which key? e.g. DPAD_UP"
    key="$2"
    case "$key" in KEYCODE_*) ;; *) key="KEYCODE_$key" ;; esac
    adb -s "$host" shell input keyevent "$key"
    ;;
  dream)
    adb -s "$host" shell am start -n com.android.systemui/.Somnambulator >/dev/null
    ;;
  -h|--help|"") usage ;;
  *) die "unknown command: $1 (see --help)" ;;
esac
