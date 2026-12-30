## ADDED Requirements

### Requirement: Retry after runner outages
When a Build, Release or Store screenshots run fails and every failed job of it failed because GitHub had no runner for it ("not acquired by Runner"), the failed jobs SHALL be run again automatically, keeping the jobs that passed, up to the run's third attempt. A run in which any job failed on its own steps SHALL NOT be retried. Retrying SHALL use no secret other than the workflow's own GitHub token.

#### Scenario: Retry after a runner outage
- **WHEN** the iOS job of a Build run on `main` waited for a runner and failed with "not acquired by Runner", and the other jobs passed
- **THEN** the iOS job is run again, in a second attempt of the same run

#### Scenario: No retry after a real failure
- **WHEN** a job of a Build run failed on one of its steps, for example a failing test
- **THEN** the run is not retried, also if another job of it got no runner

#### Scenario: At most three attempts
- **WHEN** the third attempt of a run also fails for lack of a runner
- **THEN** it is not retried again and stays failed

#### Scenario: A release uploads nothing twice
- **WHEN** the TestFlight job of a Release run got no runner, after the Android job uploaded to Google Play
- **THEN** only the TestFlight job is run again, and Android is not uploaded again
