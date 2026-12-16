#!/bin/sh
# Lays out the store screenshots in a fastlane directory side by side for review, see
# `store-screenshots`: one row per platform, device and language, labelled; the iPhone Duo
# screenshots (duo-*.png, next to the iPhone ones), where there are any, in rows of their own.
# Needs ImageMagick. Usage: contact-sheet.sh <fastlane dir> <out.png>
set -eu

fastlane=$1
out=$2
rows=$(mktemp -d)
trap 'rm -rf "$rows"' EXIT

for locale in en-US de-DE fr-FR nl-NL; do
  android="$fastlane/metadata/android/$locale/images/phoneScreenshots"
  ios="$fastlane/screenshots/ios/$locale"
  montage "$android"/*.png -resize x640 -geometry +6+6 -tile 5x1 \
    -title "android $locale" -pointsize 28 "$rows/$locale-1-android.png"
  montage $(find "$ios" -maxdepth 1 -name '*.png' ! -name 'duo-*' | sort) -resize x640 -geometry +6+6 \
    -tile 5x1 -title "ios $locale" -pointsize 28 "$rows/$locale-2-ios.png"
  # Not in a run whose runner could not open the Duo, see `store-screenshots`.
  if ls "$ios"/duo-*.png > /dev/null 2>&1; then
    montage "$ios"/duo-*.png -resize x640 -geometry +6+6 -tile 3x1 \
      -title "ios-duo $locale" -pointsize 28 "$rows/$locale-3-ios-duo.png"
  fi
done
montage "$rows"/*.png -geometry +0+12 -tile 1x "$out"
