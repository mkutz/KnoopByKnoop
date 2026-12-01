#!/bin/sh
# Tests for new-certificates.sh. Run from the repository root.
set -eu

script=.github/scripts/new-certificates.sh
before=$(mktemp)
after=$(mktemp)
trap 'rm -f "$before" "$after"' EXIT

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

# Scenario: Other certificates stay
printf '1A2B\n' > "$before"
printf '1A2B\n3C4D\n' > "$after"
[ "$(sh "$script" "$before" "$after")" = "3C4D" ] ||
  fail "only the certificate that came in is picked, got: $(sh "$script" "$before" "$after")"

printf '1A2B\n' > "$after"
[ -z "$(sh "$script" "$before" "$after")" ] || fail "a certificate there before is never picked"

# openssl writes serial=0A1B, the API may write a1b.
printf 'serial=0A1B\n' > "$before"
printf 'a1b\n' > "$after"
[ -z "$(sh "$script" "$before" "$after")" ] || fail "0A1B and a1b are the same serial"

# A fresh runner has no development certificates before the archive.
rm -f "$before"
printf 'serial=00FF10\n' > "$after"
[ "$(sh "$script" "$before" "$after")" = "FF10" ] || fail "without a before list, every certificate is new"

: > "$after"
[ -z "$(sh "$script" "$before" "$after")" ] || fail "nothing new, nothing printed"

echo "new-certificates: all tests passed"
