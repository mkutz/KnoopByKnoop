# Tasks

## 1. Picking the run's certificate

- [ ] 1.1 `.github/scripts/new-certificates.sh <before> <after>`:
  - Prints the serial numbers in the file `<after>` that are not in `<before>`, one per line.
  - Serials are compared in upper case, without leading zeros.
  - An empty or missing `<before>` file counts as no certificates.

  Test in `.github/scripts/new-certificates-test.sh`, marked `# Scenario: Other certificates stay`:
  - A serial in both files is not printed.
  - A new serial is printed.
  - `0a1b` and `A1B` count as the same serial.

  Run it in Build's "Workflows and release scripts" job next to the other script tests. Verify: `sh .github/scripts/new-certificates-test.sh`.

## 2. The release workflow

- [ ] 2.1 `release-ios.yml`: a step "Note development certificates" before Archive, which writes the serials of the "Apple Development" certificates in the keychains to `$RUNNER_TEMP/certificates-before`. Verify: `actionlint` and `sh .github/scripts/check-workflow-secrets-test.sh` pass.
- [ ] 2.2 `release-ios.yml`: a step "Revoke the run's development certificate", with `if: always()` and placed before "Remove keys":
  - It does nothing without `certificates-before`.
  - It reads the serials again and calls `new-certificates.sh`.
  - It warns "no new development certificate found" when there is none.
  - It runs a fastlane lane that revokes each new serial among the team's development certificates and prints each revoked serial.
  - Any error becomes `::warning::` with the serial, and the step exits 0.

  Verify: `actionlint`.

## 3. Hand checks and wrap-up

No changelog line: the apps don't change.

- [ ] 3.1 Add to `openspec/checked-by-hand.md` under `release-delivery`:
  - `Release revokes its development certificate`: by the next release run. Its log names a revoked serial, and the developer portal's certificate list has no new "Created via API" development certificate.
  - `Failed release revokes its development certificate`: by reading the workflow, as the step has `if: always()`. Or by a release that fails after the archive.
  - `Revoking fails`: by reading the workflow, as errors become a warning and the step exits 0.
- [ ] 3.2 `./gradlew check` and `npx @fission-ai/openspec validate --all` pass.
- [ ] 3.3 Run `./gradlew checkScenarios -Pchange=revoke-release-development-certificate`. Verify: it passes.
