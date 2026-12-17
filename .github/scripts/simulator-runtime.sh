#!/bin/sh
# Prints the newest available iOS simulator runtime that can run the given device type, e.g.
# iPhone-17-Pro-Max or iPhone-Duo. Xcode also brings runtimes for a single device type, such as
# iOS-27-2-iPhone19-4 for the iPhone Duo, which other iPhones can't use ("Incompatible device"),
# so the runtime is chosen by the device types it supports, not by its name. With --min, only
# runtimes of that iOS version or newer count. Fails when no runtime fits.
# Reads `xcrun simctl list runtimes available -j` from the file given second, or else runs it.
# Usage: simulator-runtime.sh [--min <version>] <device-type> [runtimes.json]
set -eu

min=0
if [ "${1:-}" = --min ]; then
  min=$2
  shift 2
fi
type="com.apple.CoreSimulator.SimDeviceType.$1"
if [ $# -ge 2 ]; then list=$(cat "$2"); else list=$(xcrun simctl list runtimes available -j); fi

runtime=$(printf '%s' "$list" | jq -r --arg type "$type" --arg min "$min" '
  def numbers: split(".") | map(tonumber);
  [.runtimes[]
    | select(.platform == "iOS" and .isAvailable != false)
    | select(any(.supportedDeviceTypes[]?; .identifier == $type))
    | select((.version | numbers) >= ($min | numbers))]
  | sort_by(.version | numbers)
  | last
  | .identifier // empty')

if [ -z "$runtime" ]; then
  if [ "$min" = 0 ]; then echo "No iOS simulator runtime here can run $1" >&2
  else echo "No iOS $min or newer simulator runtime here can run $1" >&2; fi
  exit 1
fi
echo "$runtime"
