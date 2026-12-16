#!/bin/sh
# Checks the store listing in fastlane/, see `store-listing`: every app language has every text,
# each within its store's limit in characters, the support and privacy URLs on the website in the
# listing's language, the same description on both stores, five
# screenshots per platform in sizes the stores take, and three iPhone Duo screenshots next to the
# iPhone ones, told apart by size.
# Names each file at fault and fails if there is one. Run from the repository root.
# Usage: store-listing-check.sh [fastlane directory]
set -eu

root=${1:-fastlane}
locales="en-US de-DE fr-FR nl-NL"
failed=0

problem() {
  echo "$1" >&2
  failed=1
}

# Characters, not bytes, without the trailing newlines the stores drop.
chars() { python3 -c 'import sys; print(len(open(sys.argv[1], encoding="utf-8").read().rstrip("\n")))' "$1"; }

text() {
  file=$1
  limit=$2
  if [ ! -s "$file" ]; then
    problem "$file: missing"
    return
  fi
  length=$(chars "$file")
  if [ "$length" -gt "$limit" ]; then
    problem "$file: $length characters, at most $limit"
  fi
}

url() {
  file=$1
  expected=$2
  [ -s "$file" ] || return 0
  actual=$(tr -d '\n' < "$file")
  if [ "$actual" != "$expected" ]; then
    problem "$file: $actual, needs $expected"
  fi
}

for locale in $locales; do
  ios="$root/metadata/ios/$locale"
  android="$root/metadata/android/$locale"

  text "$ios/name.txt" 30
  text "$ios/subtitle.txt" 30
  text "$ios/keywords.txt" 100
  text "$ios/promotional_text.txt" 170
  text "$ios/description.txt" 4000
  text "$ios/support_url.txt" 255
  text "$ios/privacy_url.txt" 255

  text "$android/title.txt" 30
  text "$android/short_description.txt" 80
  text "$android/full_description.txt" 4000

  # The website's help and privacy pages in the listing's language, see `project-website`.
  case $locale in
    en-US) site="https://knoopbyknoop.com/" ;;
    *) site="https://knoopbyknoop.com/${locale%%-*}/" ;;
  esac
  url "$ios/support_url.txt" "${site}help/"
  url "$ios/privacy_url.txt" "${site}privacy/"

  if [ -s "$ios/description.txt" ] && [ -s "$android/full_description.txt" ] &&
    ! cmp -s "$ios/description.txt" "$android/full_description.txt"; then
    problem "$android/full_description.txt: differs from $ios/description.txt"
  fi
done

# Width and height of a PNG, from its header.
size() { od -An -tu1 -j16 -N8 "$1" | awk '{ print $1*16777216+$2*65536+$3*256+$4, $5*16777216+$6*65536+$7*256+$8 }'; }

screenshots() {
  directory=$1
  label=$2
  count=$(find "$directory" -maxdepth 1 -name '*.png' 2> /dev/null | wc -l | tr -d ' ')
  if [ "$count" -ne 5 ]; then
    problem "$directory: $count $label screenshots, needs 5"
  fi
}

for locale in $locales; do
  ios="$root/screenshots/ios/$locale"
  android="$root/metadata/android/$locale/images/phoneScreenshots"

  # The iPhone and the iPhone Duo screenshots share the folder; deliver sorts them by size.
  iphone=0
  duo=0
  for file in "$ios"/*.png; do
    [ -f "$file" ] || continue
    set -- $(size "$file")
    if [ "$1" -eq 1320 ] && [ "$2" -eq 2868 ]; then
      iphone=$((iphone + 1))
    elif [ "$1" -eq 2853 ] && [ "$2" -eq 2007 ]; then
      duo=$((duo + 1))
    else
      problem "$file: $1 × $2, needs 1320 × 2868 (iPhone) or 2853 × 2007 (iPhone Duo)"
    fi
  done
  if [ "$iphone" -ne 5 ]; then
    problem "$ios: $iphone iPhone screenshots, needs 5"
  fi
  if [ "$duo" -ne 3 ]; then
    problem "$ios: $duo Duo screenshots, needs 3"
  fi

  screenshots "$android" Android
  for file in "$android"/*.png; do
    [ -f "$file" ] || continue
    set -- $(size "$file")
    if [ "$1" -lt 320 ] || [ "$2" -gt 3840 ] || [ $(($1 * 16)) -ne $(($2 * 9)) ]; then
      problem "$file: $1 × $2, needs 9:16 portrait with sides between 320 and 3840"
    fi
  done
done

exit "$failed"
