## Context

`release-ios.yml` runs on a fresh `xcode-27` runner. It writes the API key to `$RUNNER_TEMP`, archives with `-allowProvisioningUpdates` and the key, and exports with `signingStyle automatic` and method `app-store-connect`.
- For the archive, Xcode needs an Apple Development identity. The runner has none, so Xcode creates a certificate through the API and puts the identity into the login keychain.
- The export re-signs with the distribution certificate, so the uploaded build doesn't depend on the development certificate.
- fastlane is already installed for the TestFlight upload, and its Spaceship talks to the App Store Connect API with the same key.

## Goals / Non-Goals

**Goals:**
- Each release revokes the development certificate it made, and only that one.
- The logic that picks the certificate can be tested without a Mac or the API.

**Non-Goals:**
- Another way of signing.
- Cleaning up older certificates or profiles.

## Decisions

**Find the run's certificate by comparing the keychain before and after.**
- A step before Archive saves the serial numbers of the "Apple Development" certificates in the keychains to `$RUNNER_TEMP/certificates-before`.
  - Taken from `security find-certificate -a -c "Apple Development" -p`, with each PEM's serial read by `openssl x509 -noout -serial`.
  - On a fresh runner the list is empty.
- The final step reads the same list again and asks `new-certificates.sh <before> <after>` for the serials in the second list only.
- *Alternative: revoke every API-made development certificate in the team.* That could revoke one that another run or Xcode on a Mac is using. Rejected.
- *Alternative: match by creation time.* Clocks and the API's dates are less certain than a serial number. Rejected.

**Revoke with Spaceship in a small fastlane lane.**
- The lane logs in with `app_store_connect_api_key`, as the upload lane does.
- It lists the team's development certificates (`Spaceship::ConnectAPI::Certificate.all`, filtered to the development types), picks those whose `serial_number` matches, and deletes them.
- Serial numbers are compared in upper case, without leading zeros, as `openssl` and the API may write them differently.
- *Alternative: `curl` against `DELETE /v1/certificates/{id}` with a hand-made JWT.* That would mean more code for signing the token. Rejected, since fastlane is already there.

**Runs always, never fails the release.**
- The step has `if: always()`. It is placed before "Remove keys", which deletes the API key.
- The step does nothing if the "before" list is missing, i.e. the run failed before the archive.
- Errors become a `::warning::` with the serial number, and the step exits 0. The release's result stays what the upload made it.

**The serial numbers are not secret.** They also show in the developer portal, so they may be printed. The key file stays in `$RUNNER_TEMP`, as before.

## Risks / Trade-offs

- The API key may lack the right to revoke. → The warning says so on the first release, and the maintainer can give the key the Admin role, or revoke by hand.
- Xcode might put the identity somewhere other than the default keychains. → `security find-certificate` searches the whole keychain list. If the first run finds nothing new, the step warns: "no new development certificate found".
- If Xcode one day reuses a cloud-managed certificate, nothing new is found and nothing is revoked. That warning is harmless then.
