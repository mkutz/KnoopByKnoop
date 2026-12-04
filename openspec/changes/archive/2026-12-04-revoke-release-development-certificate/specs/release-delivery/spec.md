## ADDED Requirements

### Requirement: Releases leave no development certificate behind
The iOS release SHALL revoke the Apple Development certificate that its signing made during the run, also when the release fails after it was made. It SHALL leave all other certificates alone. A failure to revoke SHALL NOT fail the release, but SHALL show a warning naming the certificate.

#### Scenario: Release revokes its development certificate
- **WHEN** an iOS release run makes an Apple Development certificate while archiving
- **THEN** that certificate is revoked by the end of the run, and the team's certificate list has no new development certificate from it

#### Scenario: Failed release revokes its development certificate
- **WHEN** an iOS release run fails after its development certificate was made
- **THEN** that certificate is revoked all the same

#### Scenario: Other certificates stay
- **WHEN** the runner's keychain had development certificates before the archive
- **THEN** only certificates that came in during the run are picked for revoking

#### Scenario: Revoking fails
- **WHEN** revoking the run's development certificate fails
- **THEN** the release's result is unchanged, and the run shows a warning with the certificate's serial number
