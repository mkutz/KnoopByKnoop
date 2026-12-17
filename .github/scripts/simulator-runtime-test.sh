#!/bin/sh
# Tests for simulator-runtime.sh. Run from the repository root.
set -eu

script=.github/scripts/simulator-runtime.sh
fixture=$(mktemp)
trap 'rm -f "$fixture"' EXIT

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

runtime() {
  printf '{"identifier":"com.apple.CoreSimulator.SimRuntime.%s","platform":"%s","version":"%s","isAvailable":true,"supportedDeviceTypes":[%s]}' \
    "$1" "$2" "$3" "$4"
}

types() {
  for type in "$@"; do printf '{"identifier":"com.apple.CoreSimulator.SimDeviceType.%s"}\n' "$type"; done | paste -sd, -
}

# As on the runner on 2026-12-17: the newest runtime is for the iPhone Duo only.
printf '{"runtimes":[%s,%s,%s,%s]}' \
  "$(runtime iOS-27-0 iOS 27.0 "$(types iPhone-17-Pro-Max iPhone-17)")" \
  "$(runtime iOS-27-2 iOS 27.2 "$(types iPhone-17-Pro-Max iPhone-17)")" \
  "$(runtime iOS-27-2-iPhone19-4 iOS 27.2 "$(types iPhone-Duo)")" \
  "$(runtime watchOS-27-3 watchOS 27.3 "$(types Apple-Watch-Ultra-3)")" > "$fixture"

[ "$(sh "$script" iPhone-17-Pro-Max "$fixture")" = com.apple.CoreSimulator.SimRuntime.iOS-27-2 ] \
  || fail "an iPhone gets the newest runtime that can run it, not one for another device type"
[ "$(sh "$script" iPhone-Duo "$fixture")" = com.apple.CoreSimulator.SimRuntime.iOS-27-2-iPhone19-4 ] \
  || fail "the iPhone Duo gets the runtime made for it"
if sh "$script" iPad-Pro "$fixture" > /dev/null 2>&1; then fail "a device type no runtime can run fails"; fi
if sh "$script" --min 27.3 iPhone-Duo "$fixture" > /dev/null 2>&1; then
  fail "the iPhone Duo fails without a runtime of iOS 27.3 or newer"
fi

# As on a Mac with Xcode 27.3: a general runtime newer than the one for the Duo, and 27.10 after 27.3.
printf '{"runtimes":[%s,%s,%s]}' \
  "$(runtime iOS-27-2-iPhone19-4 iOS 27.2 "$(types iPhone-Duo)")" \
  "$(runtime iOS-27-10 iOS 27.10 "$(types iPhone-17-Pro-Max iPhone-Duo)")" \
  "$(runtime iOS-27-3 iOS 27.3 "$(types iPhone-17-Pro-Max iPhone-Duo)")" > "$fixture"

[ "$(sh "$script" iPhone-Duo "$fixture")" = com.apple.CoreSimulator.SimRuntime.iOS-27-10 ] \
  || fail "the newest runtime by version wins"
[ "$(sh "$script" --min 27.3 iPhone-Duo "$fixture")" = com.apple.CoreSimulator.SimRuntime.iOS-27-10 ] \
  || fail "iOS 27.10 counts as newer than 27.3"

echo "simulator-runtime.sh: all tests passed"
