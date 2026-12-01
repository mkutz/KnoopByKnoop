#!/bin/sh
# Prints the certificate serial numbers in <after> that are not in <before>, one per line, see
# `release-delivery` "Releases leave no development certificate behind". Serials are compared in
# upper case without leading zeros, as openssl and the App Store Connect API may write them
# differently. A missing <before> file counts as no certificates.
#
# Usage: new-certificates.sh <before> <after>
set -eu

before=$1
after=$2

normalize() {
  [ -f "$1" ] || return 0
  sed -e 's/^serial=//' -e 's/[[:space:]]//g' "$1" | tr '[:lower:]' '[:upper:]' |
    sed -e 's/^0*//' | grep -v '^$' || true
}

known=$(normalize "$before")
normalize "$after" | sort -u | while read -r serial; do
  if ! printf '%s\n' "$known" | grep -qx "$serial"; then
    echo "$serial"
  fi
done
