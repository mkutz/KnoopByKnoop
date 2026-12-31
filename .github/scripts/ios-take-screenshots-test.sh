#!/bin/sh
# Tests for ios-take-screenshots.sh, with stand-ins for xcodebuild and xcrun. Run from the
# repository root.
set -eu

script=.github/scripts/ios-take-screenshots.sh
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

# Fails as often as $work/failures says, and refuses an existing result bundle as Xcode does.
cat > "$work/xcodebuild" << 'XCODEBUILD'
#!/bin/sh
work=$(dirname "$0")
echo "$TEST_RUNNER_SCREENSHOT_LANGUAGE $*" >> "$work/runs"
while [ "$1" != -resultBundlePath ]; do shift; done
[ ! -e "$2" ] || exit 64
mkdir -p "$2"
[ "$(wc -l < "$work/runs")" -gt "$(cat "$work/failures")" ] || exit 65
XCODEBUILD
# The export of a result bundle with one screenshot.
cat > "$work/xcrun" << 'XCRUN'
#!/bin/sh
while [ "$1" != --output-path ]; do shift; done
echo png > "$2/a.png"
echo '[{"attachments":[{"suggestedHumanReadableName":"1-route_0.png","exportedFileName":"a.png"}]}]' > "$2/manifest.json"
XCRUN
chmod +x "$work/xcodebuild" "$work/xcrun"

take() {
  rm -rf "$work/runs" "$work/temp"
  mkdir -p "$work/temp/results"
  echo "$1" > "$work/failures"
  PATH="$work:$PATH" RUNNER_TEMP="$work/temp" \
    sh "$script" device de-DE testScreenshots "$work/temp/ios/de-DE" 1
}

runs() { wc -l < "$work/runs" | tr -d ' '; }

out=$(take 0) || fail "a passing test passes"
[ "$(runs)" = 1 ] || fail "a passing test runs once"
[ -z "$out" ] || fail "a passing test gives no warning: $out"
[ -f "$work/temp/ios/de-DE/1-route.png" ] || fail "the screenshots are copied out"
grep -q '^de .*StoreScreenshots/testScreenshots$' "$work/runs" || fail "the test runs in the locale's language"

out=$(take 1) || fail "a test that passes the second time passes"
[ "$(runs)" = 2 ] || fail "a failed test runs again"
case "$out" in "::warning::"*) ;; *) fail "a second run gives a warning: $out" ;; esac
[ -d "$work/temp/results/de-DE-failed.xcresult" ] || fail "the failed run's results are kept"

if take 2 > /dev/null; then fail "a test that fails twice fails"; fi
[ "$(runs)" = 2 ] || fail "a test runs at most twice"

echo "ios-take-screenshots.sh: all tests passed"
