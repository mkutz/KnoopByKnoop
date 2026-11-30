#!/bin/sh
# Writes the App Store's "What's new in this version" for every store language into a copy of
# fastlane's iOS metadata, as `release_notes.txt` per locale, see `store-listing` "What's new in every
# store language". The version is the one given, or else the newest released version in
# CHANGELOG.md; it is printed, for `deliver --app_version`. Writes nothing when a changelog has no
# section for it.
#
# Usage: app-store-release-notes.sh <version or ""> <metadata folder> [changelog directory]
set -eu

version=$1
metadata=$2
directory=${3:-.}
script_directory=$(dirname "$0")

if [ -z "$version" ]; then
  version=$(awk '/^## [0-9]+\.[0-9]+\.[0-9]+$/ { print substr($0, 4); exit }' "$directory/CHANGELOG.md")
  if [ -z "$version" ]; then
    echo "$directory/CHANGELOG.md has no released version" >&2
    exit 1
  fi
fi

notes=$(mktemp -d)
trap 'rm -rf "$notes"' EXIT
for pair in en-US:CHANGELOG.md de-DE:CHANGELOG.de.md nl-NL:CHANGELOG.nl.md fr-FR:CHANGELOG.fr.md; do
  sh "$script_directory/release-notes.sh" "$version" "$directory/${pair#*:}" > "$notes/${pair%%:*}"
done

for locale in en-US de-DE nl-NL fr-FR; do
  mkdir -p "$metadata/$locale"
  cp "$notes/$locale" "$metadata/$locale/release_notes.txt"
done
echo "$version"
