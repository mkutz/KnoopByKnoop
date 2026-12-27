# Spec Delta

## Purpose

Puts the running navigation of the iPhone on the rider's wrist: what to look for on the signs at a glance, and a tap with a meaning at every notice, so the phone can stay in the pocket.

## ADDED Requirements

### Requirement: Apple Watch app with the iPhone app
The iPhone app SHALL come with an app for Apple Watches with watchOS 11 or later. The iPhone SHALL stay the one that navigates and speaks; the watch app SHALL show its navigation and SHALL need no account, no download of a network and no internet connection of its own.

#### Scenario: Installing the watch app
- **WHEN** a rider with an Apple Watch on watchOS 11 or later installs the iPhone app, and the watch installs apps automatically
- **THEN** the watch app is on the watch, with the same name and icon

#### Scenario: Riding without internet
- **WHEN** the iPhone has no internet connection, and the rider navigates in a downloaded network with the watch app open
- **THEN** the watch app shows the navigation and taps as with a connection

### Requirement: Navigation on the watch
While the iPhone navigates, the watch app SHALL show the row of the iPhone's header (see `knot-navigation` "Number to follow") without words, on a dark background, with the element to look for on the signs as the most prominent one. Below it, it SHALL show the bar along the route with the rider's place and the arrival at the end. It SHALL be renewed whenever the Live Activity is, and nothing SHALL be cut off.

#### Scenario: Close to a knot in the watch app
- **WHEN** the rider is 150 m before 45, with 12 to follow there to the right
- **THEN** the watch app shows 12 on its sign plate with the turn's arrow as the most prominent element, "150 m" and 45, and no words

#### Scenario: Far from the next knot in the watch app
- **WHEN** the rider is 1.4 km from 29 with 25 to follow, and arrives at the end around 15:25
- **THEN** the watch app shows the badge 29 and "1.4 km" as the most prominent elements, 25 smaller, and the bar with "15:25"

#### Scenario: Last knot in the watch app
- **WHEN** the next knot is 31, the end of the route, 900 m ahead
- **THEN** the watch app shows 31 with the end's corner symbol and "900 m", and no number to follow

#### Scenario: Smallest watch with a large text size
- **WHEN** the app runs on the smallest watch with watchOS 11 with the largest text size, 12.4 km from the next knot
- **THEN** the knot, the distance and the bar are all visible, made smaller instead of cut off

#### Scenario: Watch app with VoiceOver
- **WHEN** VoiceOver reaches the row while the rider is 150 m before 45 with 12 to follow
- **THEN** it says what the iPhone's header says, "At 45 follow 12, 150 m", in the app's language

### Requirement: Off route and wrong way on the watch
Off route and riding the wrong way, the watch app SHALL show the light tile with the arrow or the U-turn as its most prominent element, with the distance, so it can't be mistaken for the usual view. On the way to the route it SHALL show the plain arrow with the distance. On a guided way it SHALL show the next turn's arrow with the distance to that turn, and the distance left to the route smaller.

#### Scenario: Off route in the watch app
- **WHEN** the rider is off route without a guided way, 300 m from the route to the front left
- **THEN** the watch app shows the light tile with the arrow to the front left and "300 m"

#### Scenario: Guided way in the watch app
- **WHEN** the rider is on a guided way back, 80 m before a left turn, with 600 m left to the route
- **THEN** the watch app shows the arrow to the left with "80 m", and "600 m" smaller

#### Scenario: Wrong way in the watch app
- **WHEN** the rider rides the wrong way, 400 m from 79
- **THEN** the watch app shows the light tile with the U-turn, 79 and "400 m"

### Requirement: Taps with a meaning
With every notice of the iPhone, the watch app SHALL tap the wrist, also with the wrist down and also while the iPhone app is on its screen. The tap SHALL tell apart: a way to the left, a way to the right, straight on, all is well, something is wrong, and a notice to look at. Notices given at the same moment SHALL tap once, with the most urgent meaning. Renewed distances without a notice SHALL NOT tap.

#### Scenario: Reminder before a right turn
- **WHEN** the rider is reminded "45 ahead, then 12", and the way to 12 leaves 45 to the right
- **THEN** the watch taps the pattern for right, with the wrist up or down

#### Scenario: Reminder before going straight on
- **WHEN** the rider is reminded "45 ahead, then 12", and the way to 12 goes straight on at 45
- **THEN** the watch taps the pattern for straight on

#### Scenario: Turn on the guided way
- **WHEN** the iPhone says "In 100 m, turn left" on a guided way
- **THEN** the watch taps the pattern for left

#### Scenario: Leaving the route
- **WHEN** the iPhone says "Off route" or "Wrong direction, turn around", or tells the rider to turn back
- **THEN** the watch taps the pattern for something wrong

#### Scenario: Passing a knot with the watch
- **WHEN** the rider passes a knot, comes back on route or arrives
- **THEN** the watch taps the pattern for all is well

#### Scenario: Two notices at once
- **WHEN** the rider passes a knot and at the same moment is told that a ferry ahead closes before they get there
- **THEN** the watch taps once, with the pattern for a notice to look at

#### Scenario: Riding on without a notice
- **WHEN** only the distance to the next knot changes
- **THEN** the watch doesn't tap

### Requirement: One tap per notice
A notice SHALL tap the wrist once: from the watch app when it runs, otherwise through the iPhone's notification as without a watch app. When the watch app doesn't confirm a notice within 2 seconds, the iPhone SHALL send the notification. The watch app SHALL NOT tap for a notice older than 10 seconds.

#### Scenario: Watch app takes the notice
- **WHEN** the watch app runs with the wrist down, the iPhone is locked, and a notice is given
- **THEN** the watch taps once with the notice's pattern, and no notification follows

#### Scenario: Watch app not running
- **WHEN** the watch app is installed but not running, and a notice is given
- **THEN** the iPhone sends its notification as before

#### Scenario: No answer from the watch
- **WHEN** the watch app doesn't confirm a notice within 2 seconds
- **THEN** the iPhone sends the notification

#### Scenario: Late notice
- **WHEN** a notice reaches the watch 15 seconds after it was given
- **THEN** the watch app shows the current state and doesn't tap

### Requirement: Notices in words on the watch
A notice that the row can't show, such as a ferry that closes before the rider gets there, SHALL show its text in the watch app until the rider dismisses it, the next notice comes or 30 seconds have passed. The other notices SHALL show no text.

#### Scenario: Ferry warning on the watch
- **WHEN** the iPhone warns that a ferry on the route closes before the rider gets there
- **THEN** the watch app shows the warning's text in the app's language, and after 30 seconds the row again

#### Scenario: Reminder without words
- **WHEN** the rider is reminded of 45
- **THEN** the watch app shows no text, only the row for "close to a knot"

### Requirement: Keeping the view for the whole ride
After the rider opened the watch app once during a navigation, it SHALL keep running until the navigation ends, also with the wrist down. Raising the wrist SHALL show the current state without a tap on the watch. With the display always on, the row SHALL stay readable while dimmed.

#### Scenario: Raising the wrist later
- **WHEN** the rider opened the watch app at the start and raises the wrist 40 minutes later
- **THEN** the watch shows the app with the current knot and distance, without touching the watch

#### Scenario: Always-on display
- **WHEN** the wrist is down on a watch whose display is always on
- **THEN** the dimmed watch app still shows the knot to look for and the distance

#### Scenario: Navigation ends
- **WHEN** the rider arrives or navigation is stopped on the iPhone
- **THEN** the watch app shows that no navigation is running, stops running in the background and stops using the location

### Requirement: Opening the watch app
Tapping the navigation's Live Activity on the watch SHALL open the watch app. While the iPhone isn't navigating, the watch app SHALL say, in the app's language, that navigation is started on the iPhone. It SHALL NOT offer to start one.

#### Scenario: From the Smart Stack
- **WHEN** the rider taps the navigation's Live Activity in the watch's Smart Stack
- **THEN** the watch app opens with the current state

#### Scenario: Opened before navigating
- **WHEN** the rider opens the watch app while the iPhone isn't navigating
- **THEN** it says that navigation is started on the iPhone, and shows the navigation as soon as it starts there while the app is still open

### Requirement: Answering "Skip?" on the watch
While the iPhone asks whether to skip a knot, the watch app SHALL show the question with both choices, as in `knot-navigation` "Question before skipping". An answer on either device SHALL count for both, and the question SHALL go away on the watch when it ends on the iPhone.

#### Scenario: Keeping the knot on the watch
- **WHEN** the iPhone asks "Skip 80?" and the rider taps "Keep 80" on the watch
- **THEN** 80 stays the next knot, and the question goes away on both

#### Scenario: Not answered on the watch
- **WHEN** the iPhone asks "Skip 80?" and 10 seconds pass without an answer
- **THEN** 80 is skipped as without a watch, and the watch shows the next knot

#### Scenario: Answer too late
- **WHEN** the rider taps "Keep 80" on the watch after the question ended on the iPhone
- **THEN** nothing changes

### Requirement: Stopping on the watch
The watch app SHALL let the rider stop the navigation, away from the row and only after confirming, so a stray tap can't end it.

#### Scenario: Stopping after confirming
- **WHEN** the rider taps Stop on the watch and confirms
- **THEN** navigation ends on the iPhone as with its own Stop

#### Scenario: Stray tap on Stop
- **WHEN** the rider taps Stop on the watch and doesn't confirm
- **THEN** navigation goes on

#### Scenario: Stopping without the iPhone
- **WHEN** the rider confirms Stop while the iPhone is out of reach
- **THEN** the watch app says that the iPhone can't be reached, and doesn't show the navigation as ended

### Requirement: iPhone out of reach
When the iPhone has been out of reach for 15 seconds during a navigation, the watch app SHALL mark what it shows as old, with a symbol and dimmed, so the rider doesn't trust an old distance. Once the iPhone is back, it SHALL show the current state, without taps for the notices missed. After 10 minutes out of reach it SHALL stop running in the background.

#### Scenario: Phone left behind
- **WHEN** the rider walks away from the iPhone and it stays out of reach for 15 seconds
- **THEN** the watch app dims the row and shows the symbol for no iPhone

#### Scenario: Standing still
- **WHEN** the rider waits at a ferry for 20 minutes with the iPhone in the pocket
- **THEN** the watch app shows the row as usual, not as old

#### Scenario: Phone back in reach
- **WHEN** the iPhone is back in reach after two minutes, in which two notices were given
- **THEN** the watch app shows the current state as usual and doesn't tap for them

#### Scenario: Phone gone for good
- **WHEN** the iPhone stays out of reach for more than 10 minutes
- **THEN** the watch app stops using the location and running in the background, and shows the current state when it is opened again with the iPhone in reach

### Requirement: Location on the watch
The watch app SHALL use the watch's location only while a navigation runs and only to keep running with the wrist down. It SHALL NOT show, store or send the watch's positions. Without the rider's permission it SHALL still work while it is on the watch's screen.

#### Scenario: Asking for the location
- **WHEN** the watch app first needs the location while a navigation runs
- **THEN** the system's question gives the reason in the app's language: to keep the navigation on the wrist with the wrist down

#### Scenario: Location refused on the watch
- **WHEN** the rider refuses the location for the watch app and navigates
- **THEN** the app shows the navigation while it is on the watch's screen, and the notices come as notifications when it isn't

#### Scenario: No location after the ride
- **WHEN** navigation has ended
- **THEN** the watch shows no location indicator for the app

### Requirement: Language of the watch app
The watch app SHALL show its words and numbers in the language of the iPhone app, also when that differs from the watch's language, and SHALL follow a change without being restarted. Until the iPhone was first reached, it SHALL use the watch's language, or English when the app doesn't have it.

#### Scenario: German app on an English watch
- **WHEN** the iPhone app is set to German, the watch is in English, and the rider is 1.4 km from 29
- **THEN** the watch app shows "1,4 km", and Stop and its confirmation in German

#### Scenario: Language changed while navigating
- **WHEN** the rider changes the iPhone app's language to French while navigating
- **THEN** the watch app shows its words in French without being opened again

### Requirement: Battery use with the watch app
The watch app SHALL use at most 10 % of the watch's battery per hour of navigation with the wrist mostly down, measured on a real ride on the watch named in the design. The iPhone SHALL stay within `knot-navigation` "Battery use while navigating" with the watch app running.

#### Scenario: One hour with the watch app
- **WHEN** the rider navigates for one hour with the watch app running and the iPhone's screen off
- **THEN** the watch's battery level drops by at most 10 percentage points and the iPhone's by at most 5
