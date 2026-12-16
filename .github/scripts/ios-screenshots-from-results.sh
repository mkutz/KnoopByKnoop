#!/bin/sh
# Copies the screenshots the UI test KnoopByKnoopScreenshots attached out of its result bundle,
# as <out-dir>/<prefix><n>-<name>.png, see `store-screenshots`, and fails unless there are <count>.
# With the prefix duo-, the iPhone Duo screenshots, which XCTest gives in the inner screen's own
# orientation with an orientation tag and a pixel short of whole points, are turned upright and
# brought to the 2853 × 2007 the store takes by repeating the edge pixels (needs ImageMagick).
# Usage: ios-screenshots-from-results.sh <result.xcresult> <out-dir> [count, default 5] [prefix]
set -eu

results=$1
out=$2
count=${3:-5}
prefix=${4:-}
exported=$(mktemp -d)
trap 'rm -rf "$exported"' EXIT

xcrun xcresulttool export attachments --path "$results" --output-path "$exported"
mkdir -p "$out"
python3 - "$exported" "$out" "$count" "$prefix" << 'PYTHON'
import json, re, shutil, sys
exported, out, expected, prefix = sys.argv[1:]
count = 0
for test in json.load(open(f"{exported}/manifest.json")):
    for attachment in test.get("attachments", []):
        name = attachment.get("suggestedHumanReadableName", "")
        match = re.match(re.escape(prefix) + r"(\d-[a-z]+)", name)
        if match:
            shutil.copy(f"{exported}/{attachment['exportedFileName']}", f"{out}/{prefix}{match.group(1)}.png")
            count += 1
if count != int(expected):
    sys.exit(f"{count} screenshots in the results, expected {expected}")
PYTHON

[ "$prefix" = duo- ] || exit 0
for file in "$out"/duo-*.png; do
  magick "$file" -auto-orient "$file"
  size=$(magick identify -format '%w %h' "$file")
  set -- $size
  if [ "$1" -lt 2852 ] || [ "$1" -gt 2853 ] || [ "$2" -lt 2006 ] || [ "$2" -gt 2007 ]; then
    echo "$file: $1 × $2 upright, cannot make it 2853 × 2007" >&2
    exit 1
  fi
  magick "$file" -define distort:viewport=2853x2007+0+0 -virtual-pixel edge -filter point \
    -distort SRT 0 +repage "$file"
done
