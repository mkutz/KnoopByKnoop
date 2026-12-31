#!/bin/sh
# Tests for ios-wait-for-wallpapers.sh, with a stand-in for xcrun. Run from the repository root.
set -eu

script=.github/scripts/ios-wait-for-wallpapers.sh
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

# Reports the wallpapers as rendered from the call in $work/ready-at on.
cat > "$work/xcrun" << 'XCRUN'
#!/bin/sh
work=$(dirname "$0")
calls=$(($(cat "$work/calls") + 1))
echo "$calls" > "$work/calls"
echo "Timestamp               Ty Process[PID:TID]"
[ "$calls" -ge "$(cat "$work/ready-at")" ] || exit 1
echo "2027-01-02 12:13:22.444 Df PosterBoard[6592:70bb] [com.apple.PosterBoard:Prewarm] (00DA49E/prewarm) Prewarm is complete; executed in 131.470818 seconds"
XCRUN
chmod +x "$work/xcrun"

wait_for_wallpapers() {
  echo 0 > "$work/calls"
  echo "$1" > "$work/ready-at"
  PATH="$work:$PATH" WAIT_INTERVAL=0 sh "$script" device 1
}

out=$(wait_for_wallpapers 3)
[ "$out" = "Wallpapers rendered: executed in 131.470818 seconds" ] || fail "says when they are rendered: $out"
[ "$(cat "$work/calls")" = 3 ] || fail "stops waiting once they are rendered"

out=$(wait_for_wallpapers 100) || fail "goes on after the time limit"
case "$out" in "::warning::"*) ;; *) fail "warns after the time limit: $out" ;; esac
[ "$(cat "$work/calls")" = 4 ] || fail "checks four times a minute"

echo "ios-wait-for-wallpapers.sh: all tests passed"
