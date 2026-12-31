#!/bin/sh
# Runs one screenshot test of KnoopByKnoopScreenshots in one language on a prepared simulator and
# copies its screenshots out, see `store-screenshots`. A failed test runs a second time, as a UI
# query can time out on a busy runner; a warning says so and the first result bundle is kept as
# <locale>-failed.xcresult, so a real problem does not go unseen. Needs the test built into
# $RUNNER_TEMP/derived; results go to $RUNNER_TEMP/results.
# Usage: ios-take-screenshots.sh <simulator id> <locale> <test> <out-dir> [count] [prefix]
set -eu

device=$1
locale=$2
test=$3
out=$4
shift 4
results="$RUNNER_TEMP/results/$locale.xcresult"

take() {
  TEST_RUNNER_SCREENSHOT_LANGUAGE=${locale%-*} xcodebuild test-without-building \
    -project apps/ios/KnoopByKnoop.xcodeproj \
    -scheme 'KnoopByKnoop Screenshots' \
    -destination "platform=iOS Simulator,id=$device" \
    -derivedDataPath "$RUNNER_TEMP/derived" \
    -resultBundlePath "$results" \
    "-only-testing:KnoopByKnoopScreenshots/StoreScreenshots/$test"
}

if ! take; then
  echo "::warning::$test failed in $locale, trying once more; see results/$locale-failed.xcresult"
  if [ -e "$results" ]; then mv "$results" "${results%.xcresult}-failed.xcresult"; fi
  take
fi
sh .github/scripts/ios-screenshots-from-results.sh "$results" "$out" "$@"
