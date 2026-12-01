#!/bin/sh
# Prints the serial numbers of the "Apple Development" certificates in the keychains, one per line,
# for the iOS release, see `release-delivery` "Releases leave no development certificate behind".
# macOS only; prints nothing when there are none.
set -eu

directory=$(mktemp -d)
trap 'rm -rf "$directory"' EXIT

security find-certificate -a -c "Apple Development" -p 2>/dev/null |
  awk -v directory="$directory" '
    /-----BEGIN CERTIFICATE-----/ { count++ }
    count { print > (directory "/" count ".pem") }
  ' || true

for pem in "$directory"/*.pem; do
  [ -f "$pem" ] || continue
  openssl x509 -noout -serial -in "$pem" | sed 's/^serial=//'
done
