#!/bin/sh
# Fits release notes, read on stdin, into Google Play's limit, see `release-delivery` "Release notes
# from the changelog": the entries in their order, as many whole entries as fit, then a pointer to
# the full changelog when some were left out. An entry too long on its own is cut with "…".
# Counts characters, as Play does, so in Python: awk on macOS and Ubuntu counts bytes.
#
# The pointer goes to [changelog], CHANGELOG.md by default, in that changelog's language.
#
# Usage: release-notes.sh <version> [changelog] | play-release-notes.sh [limit] [changelog]
set -eu

exec python3 -c '
import sys

limit = int(sys.argv[1])
changelog = sys.argv[2]
label = {"CHANGELOG.de.md": "Mehr", "CHANGELOG.nl.md": "Meer", "CHANGELOG.fr.md": "Plus"}.get(changelog, "More")
more = label + ": github.com/mkutz/KnoopByKnoop/blob/main/" + changelog
entries = []
for line in sys.stdin.read().splitlines():
    if line.startswith("- "):
        entries.append(line)
    elif line.strip() and entries:
        entries[-1] += "\n" + line

if len("\n".join(entries)) <= limit:
    print("\n".join(entries))
    sys.exit()

budget = limit - len(more) - 1
kept = []
for entry in entries:
    if len("\n".join(kept + [entry])) > budget:
        break
    kept.append(entry)
if not kept:
    kept = [entries[0][: budget - 1] + "…"]
print("\n".join(kept + [more]))
' "${1:-500}" "${2:-CHANGELOG.md}"
