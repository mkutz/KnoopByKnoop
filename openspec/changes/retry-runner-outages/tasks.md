# Tasks

## 1. Decision script

- [x] 1.1 `.github/scripts/runner-outage-retry.sh <attempt> <jobs-file>`: prints `retry` when attempt < 3 and every line (one failed job with its annotation messages) contains "not acquired by Runner" and there is at least one; `no` otherwise, the reason on stderr
- [x] 1.2 `.github/scripts/runner-outage-retry-test.sh` with `# Scenario: Retry after a runner outage` (attempt 1, one outage line → retry), `# Scenario: No retry after a real failure` (a line with a step failure, also next to an outage line → no), `# Scenario: At most three attempts` (attempt 3 with outages → no), and an empty file → no
- [x] 1.3 Run the test in `build.yml`'s "Workflows and release scripts" job, next to the other script tests

## 2. Workflow

- [x] 2.1 `.github/workflows/retry-runner-outages.yml`: `workflow_run` on Build, Release and Store screenshots, `completed`; the job only when the conclusion is `failure`; `permissions: actions: write, checks: read`; `GH_TOKEN: ${{ github.token }}`
- [x] 2.2 Steps: list the latest attempt's failed and cancelled jobs with their annotation messages into a file (`gh api`), run the script with `github.event.workflow_run.run_attempt`, and `gh run rerun <id> --failed` on `retry`; write the decision to the job summary
- [x] 2.3 actionlint (in the scripts job) and `check-workflow-secrets.sh` pass

## 3. Docs and checks

- [x] 3.1 `CONTRIBUTING.md` "Releasing": runs that fail only for lack of a runner are rerun automatically, up to three attempts
- [x] 3.2 Add `A release uploads nothing twice` to `openspec/checked-by-hand.md` under release-delivery: seen with manual reruns of Release 1.7.0 on 2026-12-30 (Android kept from attempt 1); confirmed with the automatic retry at the next outage
- [x] 3.3 `./gradlew check`
- [x] 3.4 Run `./gradlew checkScenarios -Pchange=retry-runner-outages`
