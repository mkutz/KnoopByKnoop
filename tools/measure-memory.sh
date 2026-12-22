#!/bin/sh
# Measures the Android app's memory as Google Play and Android 17 count it, see `map-planning`
# "Memory use": anonymous memory plus swap (RssAnon + VmSwap in /proc/<pid>/status), sampled every
# second while you use the app, with the peak at the end and `dumpsys meminfo` for the breakdown.
#
# Usage: tools/measure-memory.sh <serial> [seconds] [output-dir]
#
# Runs for <seconds> (default 60), or until Ctrl-C. Each second it prints the time, RssAnon +
# VmSwap in MB and the two parts. If the app restarts, the new process is followed and the line is
# marked; while it is not running, the line says so. At the end: the peak, and the meminfo of the
# moment written to <output-dir> (default the current directory) as meminfo-<time>.txt.
#
# Measure release builds on a real phone: the emulator renders in software inside the app's
# process, so its graphics memory shows up as native heap.

set -u

serial=${1:?usage: tools/measure-memory.sh <serial> [seconds] [output-dir]}
seconds=${2:-60}
output=${3:-.}
package=com.knoopbyknoop
adb=$(command -v adb || echo "${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools/adb")

adb_shell() {
  "$adb" -s "$serial" shell "$@" 2>/dev/null | tr -d '\r'
}

peak=0
peak_time=-
last_pid=
elapsed=0

finish() {
  echo
  if [ "$peak" -gt 0 ]; then
    echo "Peak: $peak MB at $peak_time"
  else
    echo "Peak: none, $package never ran"
  fi
  if [ -n "$last_pid" ]; then
    file="$output/meminfo-$(date +%H%M%S).txt"
    adb_shell dumpsys meminfo "$package" > "$file"
    echo "Breakdown: $file"
    grep -E "Native Heap|Dalvik Heap|Graphics|TOTAL PSS|TOTAL RSS|TOTAL SWAP" "$file" | head -8
  fi
  exit 0
}
trap finish INT TERM

echo "time      anon+swap  RssAnon  VmSwap  (MB)"
while [ "$elapsed" -lt "$seconds" ]; do
  pid=$(adb_shell pidof "$package")
  now=$(date +%H:%M:%S)
  if [ -z "$pid" ]; then
    echo "$now  not running"
  else
    # kB in /proc/<pid>/status
    set -- $(adb_shell cat "/proc/$pid/status" \
      | awk '/^RssAnon:/ {anon = $2} /^VmSwap:/ {swap = $2} END {print anon + 0, swap + 0}')
    anon=$(( $1 / 1024 ))
    swap=$(( $2 / 1024 ))
    total=$(( anon + swap ))
    note=
    if [ -n "$last_pid" ] && [ "$pid" != "$last_pid" ]; then
      note="  (new process $pid)"
    fi
    last_pid=$pid
    printf '%s  %9d  %7d  %6d%s\n' "$now" "$total" "$anon" "$swap" "$note"
    if [ "$total" -gt "$peak" ]; then
      peak=$total
      peak_time=$now
    fi
  fi
  sleep 1
  elapsed=$(( elapsed + 1 ))
done
finish
