## ADDED Requirements

### Requirement: Notices on a Wear OS watch
**On Android**, while navigating with the app not on screen and a Wear OS watch connected, every spoken notice SHALL also reach the watch, without an app on the watch: it SHALL tap the wrist and show the notice's text in the app's language. The phone SHALL NOT make a sound or vibrate for it, apart from the spoken notice. It SHALL NOT need a setting in the app. Changes without a spoken notice SHALL NOT reach the watch this way.

#### Scenario: Reminder on a Wear OS watch
- **WHEN** the rider navigates with the phone locked in a pocket and a Wear OS watch connected, and is reminded of 45, with 12 to follow there
- **THEN** the watch taps the wrist and shows "45 ahead, then 12", and the phone gives only the spoken notice

#### Scenario: Off route on a Wear OS watch
- **WHEN** the same rider leaves the route
- **THEN** the watch taps the wrist and shows the off-route notice

#### Scenario: Several notices at once on a Wear OS watch
- **WHEN** the rider passes 45 and is told at the same time that a ferry closes before they get there
- **THEN** the watch taps the wrist once and shows both notices

#### Scenario: Notice on the watch in German
- **WHEN** the app is in German and the rider is reminded of a knot
- **THEN** the watch shows the reminder in German

#### Scenario: Only the distance changes with a watch connected
- **WHEN** the rider rides on and only the distance to the next knot is renewed
- **THEN** no notice is sent to the watch

#### Scenario: App on screen with a watch connected
- **WHEN** a notice is spoken while the app is on screen
- **THEN** no notice is sent to the watch, the panel shows it as before

#### Scenario: No watch connected
- **WHEN** a notice is spoken with the phone locked and no Wear OS watch connected, or on a phone without Google Play services
- **THEN** the phone shows only the navigation's own notification, as before

### Requirement: Notices on the watch don't pile up
**On Android**, at most one notice SHALL be shown for the watch at a time, on the watch and on the phone. A new notice SHALL replace the one before and tap the wrist again. A notice SHALL go away by itself after a minute, and at once when the rider stops the navigation. The notice of arriving SHALL stay for its minute, although the navigation ends with it.

#### Scenario: Next notice on the watch
- **WHEN** the watch shows "45 ahead, then 12" and the rider passes 45 within the minute
- **THEN** the watch taps the wrist again and shows only the notice for the next knot

#### Scenario: Old notice on the watch
- **WHEN** a minute has gone by since the last notice
- **THEN** neither the watch nor the phone shows it any more, and the navigation's own notification stays

#### Scenario: Stopping with a notice on the watch
- **WHEN** the rider taps Stop while a notice is still shown
- **THEN** the notice goes away on the watch and on the phone

#### Scenario: Arriving with a watch connected
- **WHEN** the rider arrives at the end of the route with the phone locked
- **THEN** the watch taps the wrist and shows that they've arrived, also after the navigation has ended
