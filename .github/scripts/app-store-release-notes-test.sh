#!/bin/sh
# Tests for app-store-release-notes.sh. Run from the repository root.
set -eu

script=.github/scripts/app-store-release-notes.sh
directory=$(mktemp -d)
trap 'rm -rf "$directory"' EXIT
changelogs="$directory/changelogs"
metadata="$directory/metadata"
mkdir -p "$changelogs"

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

write() {
  printf '# Changelog\n\n## Unreleased\n\n- %s next\n\n## 1.2.0\n\n- %s\n\n## 1.1.0\n\n- Old\n' "$2" "$2" \
    > "$changelogs/$1"
}

write CHANGELOG.md Bridges
write CHANGELOG.de.md Brücken
write CHANGELOG.nl.md Bruggen
write CHANGELOG.fr.md Ponts

# Without a version, the newest released one; each locale gets its language's entries.
version=$(sh "$script" "" "$metadata" "$changelogs") || fail "the notes are written"
[ "$version" = 1.2.0 ] || fail "the newest released version, not Unreleased, got: $version"
[ "$(cat "$metadata/en-US/release_notes.txt")" = "- Bridges" ] || fail "English notes"
[ "$(cat "$metadata/de-DE/release_notes.txt")" = "- Brücken" ] || fail "German notes"
[ "$(cat "$metadata/nl-NL/release_notes.txt")" = "- Bruggen" ] || fail "Dutch notes"
[ "$(cat "$metadata/fr-FR/release_notes.txt")" = "- Ponts" ] || fail "French notes"

# A version given is written as given.
rm -rf "$metadata"
version=$(sh "$script" 1.1.0 "$metadata" "$changelogs") || fail "the notes of 1.1.0 are written"
[ "$version" = 1.1.0 ] || fail "the version given, got: $version"
[ "$(cat "$metadata/de-DE/release_notes.txt")" = "- Old" ] || fail "the notes of the version given"

# Scenario: Translation missing for the listing
rm -rf "$metadata"
printf '# Änderungen\n\n## 1.1.0\n\n- Alt\n' > "$changelogs/CHANGELOG.de.md"
if output=$(sh "$script" 1.2.0 "$metadata" "$changelogs" 2>&1); then fail "a missing German section fails"; fi
case "$output" in *CHANGELOG.de.md*) ;; *) fail "the German changelog is named, got: $output" ;; esac
[ ! -e "$metadata" ] || fail "nothing is written when a language is missing"

echo "app-store-release-notes.sh: all tests passed"
