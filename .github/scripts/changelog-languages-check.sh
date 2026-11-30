#!/bin/sh
# Checks that the changelog of every store language has the sections of CHANGELOG.md from
# "## Unreleased" down to "## 1.1.0", each with as many entries, see `release-delivery` "Changelog in
# every store language". Names each file and section that differ.
#
# Usage: changelog-languages-check.sh [directory]
set -eu

directory=${1:-.}

# "<section> <entries>" lines of a changelog, from its first section down to 1.1.0.
sections() {
  awk '
    /^## / {
      if (heading != "") print heading, count
      if (stop) { heading = ""; exit }
      heading = substr($0, 4); count = 0
      if ($0 == "## 1.1.0") stop = 1
      next
    }
    heading != "" && /^- / { count++ }
    END { if (heading != "") print heading, count }
  ' "$1"
}

english=$(sections "$directory/CHANGELOG.md")
problems=0
for language in de nl fr; do
  file="$directory/CHANGELOG.$language.md"
  if [ ! -f "$file" ]; then
    echo "::error::$file is missing" >&2
    problems=$((problems + 1))
    continue
  fi
  translated=$(sections "$file")
  while read -r section count; do
    other=$(printf '%s\n' "$translated" | awk -v s="$section" '$1 == s { print $2 }')
    if [ -z "$other" ]; then
      echo "::error::$file has no section \"$section\"" >&2
      problems=$((problems + 1))
    elif [ "$other" != "$count" ]; then
      echo "::error::$file has $other entries in \"$section\", CHANGELOG.md has $count" >&2
      problems=$((problems + 1))
    fi
  done <<SECTIONS
$english
SECTIONS
done

if [ "$problems" -gt 0 ]; then
  echo "The changelogs differ in $problems places: add each entry to all four, translated." >&2
  exit 1
fi
echo "Changelogs in all store languages: complete"
