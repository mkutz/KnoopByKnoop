# Spec Delta

## ADDED Requirements

### Requirement: Memory use
In a release build, the app's memory, counted as anonymous memory plus swap, SHALL stay below 400 MB while it shows a knot network, while it switches between the cycling and the hiking network, and while it navigates. It SHALL be measured on the reference devices named in the design, with the networks of the Netherlands, Belgium and Germany installed.

#### Scenario: Showing a network
- **WHEN** the release build shows the cycling or the hiking network with its courses, and the user pans and zooms across the Netherlands for a minute
- **THEN** the app's memory stays below 400 MB throughout

#### Scenario: Switching networks
- **WHEN** the user switches from cycling to hiking and back five times, each time waiting until the courses are shown
- **THEN** the app's memory stays below 400 MB throughout, also at the moment of each switch, and no switch takes longer than before

#### Scenario: Navigating
- **WHEN** the release build navigates a route for ten minutes
- **THEN** the app's memory stays below 400 MB throughout

#### Scenario: Switching networks on a phone with little memory
- **WHEN** the app runs on an Android phone that gives an app only 192 MB of Java heap, and the user switches between the networks ten times
- **THEN** every switch shows the new network with its courses, without the app crashing
