#!/bin/sh
# Waits until a freshly booted simulator has rendered its wallpaper gallery, once, some minutes
# after the boot. While it does, for over two minutes on a CI runner, apps get so little time that
# UI queries time out (found 2026-12-31 in the failed store screenshots). Its end is only in the
# simulator's log. Warns and goes on after <minutes>: a runtime may not render them, or say so
# differently. For the store screenshots, see `store-screenshots`.
# Usage: ios-wait-for-wallpapers.sh <simulator id> [minutes, default 15]
set -eu

device=$1
minutes=${2:-15}
interval=${WAIT_INTERVAL:-15}
checks=$((minutes * 60 / 15))

check=0
while [ "$check" -lt "$checks" ]; do
  lines=$(xcrun simctl spawn "$device" log show --last 1h --style compact --predicate \
    'process == "PosterBoard" AND category == "Prewarm" AND eventMessage CONTAINS "Prewarm is complete"' \
    2> /dev/null || true)
  case "$lines" in
    *"Prewarm is complete"*)
      echo "Wallpapers rendered: ${lines##*Prewarm is complete; }"
      exit 0
      ;;
  esac
  check=$((check + 1))
  sleep "$interval"
done
echo "::warning::The simulator did not report its wallpapers as rendered within $minutes minutes; the screenshots may time out"
