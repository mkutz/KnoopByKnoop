#!/bin/sh
# Tests for changelog-languages-check.sh. Run from the repository root.
set -eu

script=.github/scripts/changelog-languages-check.sh
directory=$(mktemp -d)
trap 'rm -rf "$directory"' EXIT

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

changelog() {
  printf '# Changelog\n\n## Unreleased\n\n%s\n## 1.1.0\n\n- Planner\n- Links\n' "$1"
}

complete() {
  changelog '- One
- Two
' > "$directory/CHANGELOG.md"
  for language in de nl fr; do
    changelog '- Eins
- Zwei
' > "$directory/CHANGELOG.$language.md"
  done
}

complete
sh "$script" "$directory" > /dev/null 2>&1 || fail "complete changelogs pass"

# Scenario: Entry not translated
complete
changelog '- Un
' > "$directory/CHANGELOG.fr.md"
if output=$(sh "$script" "$directory" 2>&1); then fail "an entry missing in French fails"; fi
case "$output" in *CHANGELOG.fr.md*Unreleased*) ;; *) fail "the French changelog and the section are named, got: $output" ;; esac

complete
printf '# Changelog\n\n## 1.1.0\n\n- Planner\n- Links\n' > "$directory/CHANGELOG.nl.md"
if sh "$script" "$directory" > /dev/null 2>&1; then fail "a missing section fails"; fi

complete
rm "$directory/CHANGELOG.de.md"
if sh "$script" "$directory" > /dev/null 2>&1; then fail "a missing language file fails"; fi

# Scenario: Older versions
complete
printf '\n## 1.0.0\n\n- First release\n- More\n\n## 0.1.0\n\n- Setup\n' >> "$directory/CHANGELOG.md"
sh "$script" "$directory" > /dev/null 2>&1 || fail "versions before 1.1.0 need no translation"

echo "changelog-languages-check.sh: all tests passed"
