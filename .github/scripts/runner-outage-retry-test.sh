#!/bin/sh
# Tests for runner-outage-retry.sh. Run from the repository root.
set -eu

script=.github/scripts/runner-outage-retry.sh
jobs=$(mktemp)
trap 'rm -f "$jobs"' EXIT

fail() {
  echo "FAIL: $1" >&2
  exit 1
}

outage='The job was not acquired by Runner of type hosted even after multiple attempts'

decide() {
  sh "$script" "$1" "$jobs" 2> /dev/null
}

# Scenario: Retry after a runner outage
printf 'Core on iOS and iOS app\t%s\n' "$outage" > "$jobs"
[ "$(decide 1)" = retry ] || fail "an outage in attempt 1 is retried"
[ "$(decide 2)" = retry ] || fail "an outage in attempt 2 is retried"
printf 'ios / TestFlight\t%s\nCore on iOS and iOS app\t%s\n' "$outage" "$outage" > "$jobs"
[ "$(decide 1)" = retry ] || fail "outages in several jobs are retried"

# Scenario: No retry after a real failure
printf 'Core, pipeline and Android\tProcess completed with exit code 1\n' > "$jobs"
[ "$(decide 1)" = no ] || fail "a step failure is not retried"
printf 'Core on iOS and iOS app\t%s\nCore, pipeline and Android\tProcess completed with exit code 1\n' "$outage" > "$jobs"
[ "$(decide 1)" = no ] || fail "a step failure next to an outage is not retried"
printf 'Core on iOS and iOS app\t\n' > "$jobs"
[ "$(decide 1)" = no ] || fail "a failed job without annotations is not retried"

# Scenario: At most three attempts
printf 'Core on iOS and iOS app\t%s\n' "$outage" > "$jobs"
[ "$(decide 3)" = no ] || fail "an outage in attempt 3 is not retried"

: > "$jobs"
[ "$(decide 1)" = no ] || fail "a run without failed jobs is not retried"

echo "runner-outage-retry: all tests passed"
