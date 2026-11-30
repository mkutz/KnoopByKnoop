#!/bin/sh
# Tests for release-notes.sh. Run from the repository root.
set -eu

script=.github/scripts/release-notes.sh
changelog=$(mktemp)
trap 'rm -f "$changelog"' EXIT

cat > "$changelog" <<'CHANGELOG'
# Changelog

## Unreleased

- Something not yet released

## 0.2.0

- Navigate a route knot by knot
- Release pipelines

## 0.1.0

- Project setup
CHANGELOG

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

# Scenario: Release notes
expected='- Navigate a route knot by knot
- Release pipelines'
actual=$(sh "$script" 0.2.0 "$changelog") || fail "the section for 0.2.0 is found"
[ "$actual" = "$expected" ] || fail "only the entries of 0.2.0, got: $actual"

actual=$(sh "$script" 0.1.0 "$changelog") || fail "the last section is found"
[ "$actual" = "- Project setup" ] || fail "the last section ends at the end of the file, got: $actual"

# Scenario: Missing changelog section
if sh "$script" 0.3.0 "$changelog" 2> /dev/null; then fail "a missing section fails"; fi
if sh "$script" 0.2 "$changelog" 2> /dev/null; then fail "a version prefix is not a section"; fi

printf '# Changelog\n\n## 0.4.0\n\n## 0.3.0\n\n- Old\n' > "$changelog"
if sh "$script" 0.4.0 "$changelog" 2> /dev/null; then fail "an empty section fails"; fi

# Scenario: Release notes in every store language
directory=$(mktemp -d)
trap 'rm -f "$changelog"; rm -rf "$directory"' EXIT
printf '# Changelog\n\n## 1.2.0\n\n- Bridges\n' > "$directory/CHANGELOG.md"
printf '# Änderungen\n\n## 1.2.0\n\n- Brücken\n' > "$directory/CHANGELOG.de.md"
printf '# Wijzigingen\n\n## 1.2.0\n\n- Bruggen\n' > "$directory/CHANGELOG.nl.md"
printf '# Modifications\n\n## 1.2.0\n\n- Ponts\n' > "$directory/CHANGELOG.fr.md"
for pair in md:Bridges de.md:Brücken nl.md:Bruggen fr.md:Ponts; do
  file="$directory/CHANGELOG.${pair%%:*}"
  actual=$(sh "$script" 1.2.0 "$file") || fail "the section of $file is found"
  [ "$actual" = "- ${pair#*:}" ] || fail "each language's own entries from $file, got: $actual"
done

# Scenario: Missing translation
printf '# Wijzigingen\n\n## 1.1.0\n\n- Planner\n' > "$directory/CHANGELOG.nl.md"
if output=$(sh "$script" 1.2.0 "$directory/CHANGELOG.nl.md" 2>&1); then fail "a missing Dutch section fails"; fi
case "$output" in *CHANGELOG.nl.md*) ;; *) fail "the Dutch changelog is named, got: $output" ;; esac

echo "release-notes.sh: all tests passed"
