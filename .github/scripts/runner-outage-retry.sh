#!/bin/sh
# Decides whether a failed run is retried because GitHub had no runner for it, see
# `release-delivery` "Retry after runner outages". Prints `retry` or `no`, the reason on stderr.
#
# Usage: runner-outage-retry.sh <attempt> <jobs-file>
# The jobs file has one line per failed job of the run's latest attempt: the job's name, a tab
# and the messages of its annotations.
set -eu

attempt=$1
jobs=$2
outage='not acquired by Runner'
last_attempt=3

if [ "$attempt" -ge "$last_attempt" ]; then
  echo "attempt $attempt is the last one" >&2
  echo no
  exit 0
fi

if ! grep -q . "$jobs"; then
  echo "no failed jobs" >&2
  echo no
  exit 0
fi

if grep -v "$outage" "$jobs" | grep -q .; then
  echo "a job failed on its own steps:" >&2
  grep -v "$outage" "$jobs" | cut -f1 >&2
  echo no
  exit 0
fi

echo "every failed job got no runner:" >&2
cut -f1 "$jobs" >&2
echo retry
