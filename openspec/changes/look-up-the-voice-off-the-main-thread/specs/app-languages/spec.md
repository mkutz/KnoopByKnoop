# Spec Delta

## ADDED Requirements

### Requirement: Voice looked up ahead
On iOS, whether the phone has a voice for the app's language SHALL be found out before navigation starts, off the main thread: when the app starts, when its language changes and when it comes back to the foreground. Starting navigation and speaking a notice SHALL NOT wait for the phone's speech system. If that answer is not there yet when navigation starts, navigation SHALL start anyway, with the notices in the app's language.

#### Scenario: Navigate with a slow speech system
- **WHEN** the phone's speech system takes long to answer, as on a fresh simulator, and the rider plans a route and taps Navigate
- **THEN** navigation starts at once and the app keeps answering taps, and the notices are spoken in the app's language

#### Scenario: Voice added while the app runs
- **WHEN** the app's language is French, the phone has no French voice, and the rider adds one in the system settings, comes back to the app and navigates
- **THEN** the notices are spoken in French with the new voice
