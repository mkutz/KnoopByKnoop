#!/bin/sh
# Tests for store-listing-check.sh. Run from the repository root.
set -eu

script=.github/scripts/store-listing-check.sh
listing=$(mktemp -d)
trap 'rm -rf "$listing"' EXIT

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

# A complete listing within the limits, in every language.
reset() {
  rm -rf "${listing:?}"/*
  for locale in en-US de-DE fr-FR nl-NL; do
    ios="$listing/metadata/ios/$locale"
    android="$listing/metadata/android/$locale"
    mkdir -p "$ios" "$android"
    echo "Knoop by Knoop" > "$ios/name.txt"
    echo "Ride knot by knot" > "$ios/subtitle.txt"
    echo "knooppunt,cycling" > "$ios/keywords.txt"
    echo "Plan and ride" > "$ios/promotional_text.txt"
    echo "A navigator for knot networks." > "$ios/description.txt"
    case $locale in
      en-US) site="https://knoopbyknoop.com/" ;;
      *) site="https://knoopbyknoop.com/${locale%%-*}/" ;;
    esac
    echo "${site}help/" > "$ios/support_url.txt"
    echo "${site}privacy/" > "$ios/privacy_url.txt"
    echo "Knoop by Knoop" > "$android/title.txt"
    echo "Plan and ride the knot networks" > "$android/short_description.txt"
    ln -s "../../ios/$locale/description.txt" "$android/full_description.txt"
    mkdir -p "$listing/screenshots/ios/$locale" "$android/images/phoneScreenshots"
    for number in 1 2 3 4 5; do
      png 1320 2868 "$listing/screenshots/ios/$locale/$number.png"
      png 1080 1920 "$android/images/phoneScreenshots/$number.png"
    done
    for number in 1 2 3; do
      png 2853 2007 "$listing/screenshots/ios/$locale/duo-$number.png"
    done
  done
}

# Writes a PNG signature and header of the given width and height, all the check reads.
png() {
  python3 -c 'import struct, sys; sys.stdout.buffer.write(b"\x89PNG\r\n\x1a\n" + struct.pack(">I", 13) + b"IHDR" + struct.pack(">II", int(sys.argv[1]), int(sys.argv[2])) + bytes(5))' "$1" "$2" > "$3"
}

# Prints n times the character $1.
repeat() { python3 -c 'import sys; print(sys.argv[1] * int(sys.argv[2]))' "$1" "$2"; }

reset
sh "$script" "$listing" > /dev/null 2>&1 || fail "a complete listing passes"

# Scenario: Missing text
reset
rm "$listing/metadata/ios/nl-NL/subtitle.txt"
if output=$(sh "$script" "$listing" 2>&1); then fail "a missing subtitle fails"; fi
case "$output" in *"ios/nl-NL/subtitle.txt: missing"*) ;; *) fail "names the Dutch subtitle, got: $output" ;; esac

# Scenario: Privacy URL in the listing's language
reset
echo "https://knoopbyknoop.com/privacy/" > "$listing/metadata/ios/de-DE/privacy_url.txt"
if output=$(sh "$script" "$listing" 2>&1); then fail "an English privacy URL in the German listing fails"; fi
case "$output" in *"ios/de-DE/privacy_url.txt: https://knoopbyknoop.com/privacy/, needs https://knoopbyknoop.com/de/privacy/"*) ;; *) fail "names the German privacy URL, got: $output" ;; esac

# Scenario: Text over the limit
reset
repeat a 81 > "$listing/metadata/android/de-DE/short_description.txt"
if output=$(sh "$script" "$listing" 2>&1); then fail "81 characters in a short description fail"; fi
case "$output" in *"android/de-DE/short_description.txt: 81 characters, at most 80"*) ;; *) fail "names the file and its length, got: $output" ;; esac

reset
repeat a 80 > "$listing/metadata/android/de-DE/short_description.txt"
sh "$script" "$listing" > /dev/null 2>&1 || fail "80 characters in a short description pass"

# Scenario: Limits count characters, not bytes
reset
repeat é 30 > "$listing/metadata/ios/fr-FR/subtitle.txt"
sh "$script" "$listing" > /dev/null 2>&1 || fail "30 accented characters in a subtitle pass"

# Scenario: Different descriptions
reset
rm "$listing/metadata/android/en-US/full_description.txt"
echo "Another text." > "$listing/metadata/android/en-US/full_description.txt"
if output=$(sh "$script" "$listing" 2>&1); then fail "different descriptions fail"; fi
case "$output" in *"android/en-US/full_description.txt: differs from"*"ios/en-US/description.txt"*) ;; *) fail "names both files, got: $output" ;; esac

# Scenario: Missing screenshot
reset
rm "$listing/screenshots/ios/de-DE/5.png"
if output=$(sh "$script" "$listing" 2>&1); then fail "four German iPhone screenshots fail"; fi
case "$output" in *"screenshots/ios/de-DE: 4 iPhone screenshots, needs 5"*) ;; *) fail "names the German iPhone screenshots, got: $output" ;; esac

# Scenario: Wrong screenshot size
reset
png 1179 2556 "$listing/metadata/android/en-US/images/phoneScreenshots/2.png"
if output=$(sh "$script" "$listing" 2>&1); then fail "a 1179 × 2556 Android screenshot fails"; fi
case "$output" in *"en-US/images/phoneScreenshots/2.png: 1179 × 2556"*) ;; *) fail "names it and its size, got: $output" ;; esac
case "$output" in *"phoneScreenshots/1.png"*) fail "a 1080 × 1920 Android screenshot passes, got: $output" ;; esac

reset
png 1290 2796 "$listing/screenshots/ios/fr-FR/1.png"
if sh "$script" "$listing" > /dev/null 2>&1; then fail "an iPhone screenshot of another size fails"; fi

# Scenario: Missing Duo screenshot
reset
rm "$listing/screenshots/ios/fr-FR/duo-3.png"
if output=$(sh "$script" "$listing" 2>&1); then fail "two French Duo screenshots fail"; fi
case "$output" in *"screenshots/ios/fr-FR: 2 Duo screenshots, needs 3"*) ;; *) fail "names the French Duo screenshots, got: $output" ;; esac
case "$output" in *"iPhone screenshots"*) fail "the French iPhone screenshots are still five, got: $output" ;; esac

# Scenario: Wrong Duo screenshot size
reset
png 2000 1400 "$listing/screenshots/ios/nl-NL/duo-2.png"
if output=$(sh "$script" "$listing" 2>&1); then fail "a 2000 × 1400 Duo screenshot fails"; fi
case "$output" in *"ios/nl-NL/duo-2.png: 2000 × 1400, needs 1320 × 2868 (iPhone) or 2853 × 2007 (iPhone Duo)"*) ;; *) fail "names it, its size and the sizes the store takes, got: $output" ;; esac

echo "store-listing-check.sh: all tests passed"
