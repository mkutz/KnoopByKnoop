#!/bin/sh
# Takes the three iPhone Duo store screenshots per language on this Mac, see `store-screenshots`
# "Screenshots on the iPhone Duo", for as long as the workflow's runner cannot open the Duo: a fresh
# iPhone Duo simulator on the newest iOS runtime, the networks seeded as in the workflow, the UI test
# testDuoScreenshots per language, and the shots turned upright and made 2853 × 2007 into
# <out-dir>/<locale>/. The clock is this Mac's: run it when the demo route's ferries are open.
# Needs Xcode 27.3 or newer, XcodeGen and ImageMagick. Run from the repository root.
# Usage: ios-duo-screenshots.sh [out-dir, default fastlane/screenshots/ios] [locales]
set -eu

out=${1:-fastlane/screenshots/ios}
locales=${2:-en-US de-DE fr-FR nl-NL}
work=$(mktemp -d)

version=$(xcodebuild -version | sed -n 's/^Xcode //p')
if [ "$(printf '%s\n27.3\n' "$version" | sort -V | head -1)" != 27.3 ]; then
  echo "Xcode $version cannot open the iPhone Duo; it needs 27.3 or newer" >&2
  exit 1
fi

# The newest general iOS runtime: one for a single device type, such as iOS-27-2-iPhone19-4,
# can't run other iPhones ("Incompatible device").
runtime=$(xcrun simctl list runtimes available \
  | grep -oE 'com\.apple\.CoreSimulator\.SimRuntime\.iOS-[0-9]+(-[0-9]+)*$' | tail -1)
device=$(xcrun simctl create "Screenshots Duo" com.apple.CoreSimulator.SimDeviceType.iPhone-Duo "$runtime")
trap 'xcrun simctl shutdown "$device" 2> /dev/null || true; xcrun simctl delete "$device"; rm -rf "$work"' EXIT

xcodegen --spec apps/ios/project.yml > /dev/null
xcodebuild build-for-testing -project apps/ios/KnoopByKnoop.xcodeproj -scheme 'KnoopByKnoop Screenshots' \
  -destination "platform=iOS Simulator,id=$device" -derivedDataPath "$work/derived" \
  CODE_SIGNING_ALLOWED=NO -quiet
xcrun simctl boot "$device"
xcrun simctl bootstatus "$device" -b > /dev/null
xcrun simctl install "$device" "$work/derived/Build/Products/Debug-iphonesimulator/KnoopByKnoop.app"
xcrun simctl privacy "$device" grant location-always com.knoopbyknoop
sh .github/scripts/ios-seed-networks.sh "$device"
xcrun simctl status_bar "$device" override \
  --batteryState charged --batteryLevel 100 --wifiBars 3 --cellularMode notSupported

for locale in $locales; do
  TEST_RUNNER_SCREENSHOT_LANGUAGE=${locale%-*} xcodebuild test-without-building \
    -project apps/ios/KnoopByKnoop.xcodeproj -scheme 'KnoopByKnoop Screenshots' \
    -destination "platform=iOS Simulator,id=$device" -derivedDataPath "$work/derived" \
    -resultBundlePath "$work/$locale.xcresult" \
    -only-testing:KnoopByKnoopScreenshots/StoreScreenshots/testDuoScreenshots -quiet
  sh .github/scripts/ios-screenshots-from-results.sh "$work/$locale.xcresult" "$out/$locale" 3 duo- \
    > /dev/null
  echo "$out/$locale: $(ls "$out/$locale"/duo-*.png | wc -l | tr -d ' ') Duo screenshots"
done
