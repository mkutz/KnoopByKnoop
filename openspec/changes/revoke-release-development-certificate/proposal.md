## Why

The iOS part of release 1.1.1 failed on 2026-11-30 with "Your account has reached the maximum number of certificates".

The cause is how the release signs:
- `release-ios.yml` archives with automatic signing and the App Store Connect API key, on a fresh GitHub runner.
- The archive is signed with an Apple Development certificate. The runner has none, so Xcode makes a new one through the API on every release.
- Its private key is gone with the runner, so the certificate can never be used again.
- Over the releases these certificates piled up until Apple's limit was reached.

The maintainer revoked them by hand in the developer portal, and the re-run passed. Without a change, the same will happen again after some more releases.

## What Changes

- At the end of the iOS release, the Apple Development certificate that the run made is revoked through the App Store Connect API.
- The certificate is found by its serial number:
  - The step compares the development certificates in the runner's keychain before the archive and afterwards.
  - Only a certificate that came in during the run is revoked.
  - Older certificates, the maintainer's own Mac certificate and every Distribution certificate are never touched.
- The step also runs when the release fails after the certificate was made, e.g. on a failed export or upload.
- If revoking fails, the release itself does not fail. The run shows a warning that names the certificate, so the maintainer can revoke it by hand.

## Out of scope

- Changing how the app is signed:
  - manual signing with a stored `.p12`
  - archiving with the distribution certificate
- Cleaning up Distribution certificates or provisioning profiles.
- Revoking certificates left behind by earlier releases. The maintainer did that by hand on 2026-11-30.
- The Android release.

## Capabilities

### New Capabilities

### Modified Capabilities
- `release-delivery`: a new requirement, "Releases leave no development certificate behind".

## Impact

- `.github/workflows/release-ios.yml`:
  - a step before the archive that notes the keychain's development certificates
  - a final step that revokes the new ones, run with `if: always()`
- A new script, `.github/scripts/new-certificates.sh`, that picks the serial numbers that came in during the run, with a test run by Build's "Workflows and release scripts" job.
- The App Store Connect API key in the secrets needs the right to revoke certificates. It can already create them, so it most likely can. The first release will show.
- `openspec/checked-by-hand.md`: the check on the next release run.
